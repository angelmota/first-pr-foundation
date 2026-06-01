package org.firstprfoundation.worker.service;

import java.util.Locale;

public final class EventActionMapper {

    private EventActionMapper() {
    }

    public static String toAction(String eventType) {
        String normalized = eventType;
        if (normalized.startsWith("content.")) {
            normalized = normalized.substring("content.".length());
        }
        return normalized.replace('.', '_').toUpperCase(Locale.ROOT);
    }
}
