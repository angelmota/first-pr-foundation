package org.firstprfoundation.worker.support;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.firstprfoundation.worker.events.EventEnvelope;

public final class ConsumerTestSupport {

    public static final ObjectMapper OBJECT_MAPPER = new ObjectMapper()
            .registerModule(new JavaTimeModule())
            .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

    private ConsumerTestSupport() {
    }

    public static String toJson(EventEnvelope envelope) throws Exception {
        return OBJECT_MAPPER.writeValueAsString(envelope);
    }
}
