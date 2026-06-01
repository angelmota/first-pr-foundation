package org.firstprfoundation.worker.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "fpr")
public record FprWorkerProperties(
        Events events, Notifications notifications, Revalidate revalidate) {

    public record Events(String auditQueue, String notificationsQueue, String revalidateQueue) {
    }

    public record Notifications(String recipient) {
    }

    public record Revalidate(String url, String secret) {
    }
}
