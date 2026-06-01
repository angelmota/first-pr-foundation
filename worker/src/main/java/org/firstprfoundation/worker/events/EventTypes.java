package org.firstprfoundation.worker.events;

public final class EventTypes {

    private EventTypes() {
    }

    public static final String PROGRAM_PUBLISHED = "content.program.published";
    public static final String ANNOUNCEMENT_PUBLISHED = "content.announcement.published";
    public static final String FAQ_CREATED = "content.faq.created";
    public static final String FAQ_UPDATED = "content.faq.updated";
    public static final String FAQ_DELETED = "content.faq.deleted";
    public static final String BANNER_ACTIVATED = "content.banner.activated";
    public static final String BANNER_DEACTIVATED = "content.banner.deactivated";
}
