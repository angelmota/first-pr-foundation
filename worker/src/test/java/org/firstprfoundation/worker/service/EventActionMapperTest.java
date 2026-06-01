package org.firstprfoundation.worker.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.assertj.core.api.Assertions.assertThat;

class EventActionMapperTest {

    @ParameterizedTest
    @CsvSource({
            "content.program.published, PROGRAM_PUBLISHED",
            "content.announcement.created, ANNOUNCEMENT_CREATED",
            "content.faq.deleted, FAQ_DELETED",
            "content.banner.activated, BANNER_ACTIVATED",
            "asset.upload.confirmed, ASSET_UPLOAD_CONFIRMED"
    })
    void toAction_mapsCatalogTypes(String eventType, String expectedAction) {
        assertThat(EventActionMapper.toAction(eventType)).isEqualTo(expectedAction);
    }
}
