package org.firstprfoundation.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "fpr.events")
public record FprEventProperties(
        String exchange,
        String auditQueue,
        String notificationsQueue,
        String revalidateQueue,
        String deadLetterExchange,
        String deadLetterQueue) {
}
