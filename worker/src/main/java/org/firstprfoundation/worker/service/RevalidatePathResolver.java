package org.firstprfoundation.worker.service;

import org.firstprfoundation.worker.events.EventEnvelope;
import org.firstprfoundation.worker.events.EventTypes;

import java.util.ArrayList;
import java.util.List;

public final class RevalidatePathResolver {

    private RevalidatePathResolver() {
    }

    public static List<String> resolvePaths(EventEnvelope envelope) {
        String slug = textField(envelope, "slug");
        List<String> paths = new ArrayList<>();

        switch (envelope.type()) {
            case EventTypes.PROGRAM_PUBLISHED -> {
                paths.add("/programs");
                if (slug != null) {
                    paths.add("/programs/" + slug);
                }
            }
            case EventTypes.ANNOUNCEMENT_PUBLISHED -> {
                paths.add("/");
                paths.add("/news");
            }
            case EventTypes.FAQ_UPDATED, EventTypes.FAQ_CREATED, EventTypes.FAQ_DELETED -> paths.add("/faq");
            case EventTypes.BANNER_ACTIVATED, EventTypes.BANNER_DEACTIVATED -> paths.add("/");
            default -> paths.add("/");
        }

        return paths;
    }

    private static String textField(EventEnvelope envelope, String field) {
        if (envelope.payload() == null || !envelope.payload().hasNonNull(field)) {
            return null;
        }
        return envelope.payload().get(field).asText();
    }
}
