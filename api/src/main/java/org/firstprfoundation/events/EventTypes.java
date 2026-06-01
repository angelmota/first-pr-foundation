package org.firstprfoundation.events;

public final class EventTypes {

    private EventTypes() {
    }

    public static final int VERSION = 1;

    public static final String PROGRAM_CREATED = "content.program.created";
    public static final String PROGRAM_UPDATED = "content.program.updated";
    public static final String PROGRAM_PUBLISHED = "content.program.published";
    public static final String PROGRAM_ARCHIVED = "content.program.archived";

    public static final String ANNOUNCEMENT_CREATED = "content.announcement.created";
    public static final String ANNOUNCEMENT_UPDATED = "content.announcement.updated";
    public static final String ANNOUNCEMENT_PUBLISHED = "content.announcement.published";
    public static final String ANNOUNCEMENT_ARCHIVED = "content.announcement.archived";

    public static final String FAQ_CREATED = "content.faq.created";
    public static final String FAQ_UPDATED = "content.faq.updated";
    public static final String FAQ_DELETED = "content.faq.deleted";

    public static final String BANNER_CREATED = "content.banner.created";
    public static final String BANNER_UPDATED = "content.banner.updated";
    public static final String BANNER_ACTIVATED = "content.banner.activated";
    public static final String BANNER_DEACTIVATED = "content.banner.deactivated";

    public static final String ASSET_UPLOAD_CONFIRMED = "asset.upload.confirmed";
}
