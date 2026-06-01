package org.firstprfoundation.web.dto;

public final class ValidationLimits {

    public static final int TITLE_MAX = 255;
    public static final int SLUG_MAX = 120;
    public static final int SUMMARY_MAX = 500;
    public static final int BODY_MD_MAX = 50_000;
    public static final int FAQ_QUESTION_MAX = 500;
    public static final int FAQ_CATEGORY_MAX = 64;
    public static final int BANNER_MESSAGE_MAX = 500;
    public static final int ASSET_FILENAME_MAX = 255;
    public static final int CONTENT_TYPE_MAX = 100;
    public static final int ASSET_KEY_MAX = 512;
    public static final int SORT_ORDER_MAX = 9_999;

    private ValidationLimits() {
    }
}
