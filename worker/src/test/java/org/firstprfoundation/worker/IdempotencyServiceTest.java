package org.firstprfoundation.worker;

import org.firstprfoundation.worker.config.AppConfig;
import org.firstprfoundation.worker.repository.ProcessedEventRepository;
import org.firstprfoundation.worker.service.IdempotencyService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;

import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DataJpaTest
@Import({IdempotencyService.class, AppConfig.class})
@ActiveProfiles("test")
class IdempotencyServiceTest {

    @Autowired
    private IdempotencyService idempotencyService;

    @Autowired
    private ProcessedEventRepository processedEventRepository;

    @Test
    void processOnceSkipsDuplicateEventId() {
        UUID eventId = UUID.randomUUID();
        AtomicInteger handlerRuns = new AtomicInteger();

        idempotencyService.processOnce(
                eventId, IdempotencyService.CONSUMER_AUDIT, ignored -> handlerRuns.incrementAndGet());
        idempotencyService.processOnce(
                eventId, IdempotencyService.CONSUMER_AUDIT, ignored -> handlerRuns.incrementAndGet());

        assertThat(handlerRuns.get()).isEqualTo(1);
        assertThat(processedEventRepository.count()).isEqualTo(1);
    }

    @Test
    void differentConsumersProcessSameEventIdIndependently() {
        UUID eventId = UUID.randomUUID();
        AtomicInteger auditRuns = new AtomicInteger();
        AtomicInteger notifyRuns = new AtomicInteger();

        idempotencyService.processOnce(
                eventId, IdempotencyService.CONSUMER_AUDIT, ignored -> auditRuns.incrementAndGet());
        idempotencyService.processOnce(
                eventId,
                IdempotencyService.CONSUMER_NOTIFICATIONS,
                ignored -> notifyRuns.incrementAndGet());

        assertThat(auditRuns.get()).isEqualTo(1);
        assertThat(notifyRuns.get()).isEqualTo(1);
        assertThat(processedEventRepository.count()).isEqualTo(2);
    }

    @Test
    void processOnce_nullEventId_throwsNullPointerException() {
        assertThatThrownBy(() -> idempotencyService.processOnce(
                        null, IdempotencyService.CONSUMER_AUDIT, ignored -> {}))
                .isInstanceOf(NullPointerException.class)
                .hasMessageContaining("eventId");
    }

    @Test
    void processOnce_concurrentDuplicateEventId_persistsSingleProcessedRow() throws Exception {
        UUID eventId = UUID.randomUUID();
        AtomicInteger handlerRuns = new AtomicInteger();
        ExecutorService executor = Executors.newFixedThreadPool(4);
        CountDownLatch start = new CountDownLatch(1);
        CountDownLatch done = new CountDownLatch(4);

        for (int i = 0; i < 4; i++) {
            executor.submit(() -> {
                try {
                    start.await();
                    idempotencyService.processOnce(
                            eventId, IdempotencyService.CONSUMER_AUDIT, ignored -> handlerRuns.incrementAndGet());
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                } finally {
                    done.countDown();
                }
            });
        }

        start.countDown();
        assertThat(done.await(5, TimeUnit.SECONDS)).isTrue();
        executor.shutdownNow();

        assertThat(processedEventRepository.count()).isEqualTo(1);
    }
}
