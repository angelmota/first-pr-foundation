package org.firstprfoundation.config;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.dataformat.yaml.YAMLFactory;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Guards the committed {@code docs/openapi.yaml} snapshot against accidental API drift.
 * Regenerate: {@code cd api && mvn -Dopenapi.update=true -Dtest=OpenApiSnapshotTest test}
 */
@SpringBootTest
@AutoConfigureMockMvc(addFilters = false)
@ActiveProfiles("test")
class OpenApiSnapshotTest {

    private static final Path SNAPSHOT_YAML =
            Path.of("..", "docs", "openapi.yaml").normalize();

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void openApiYaml_matchesCommittedSnapshot() throws Exception {
        String liveYaml = mockMvc.perform(get("/v3/api-docs.yaml"))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();

        if (Boolean.getBoolean("openapi.update")) {
            Files.createDirectories(SNAPSHOT_YAML.getParent());
            Files.writeString(SNAPSHOT_YAML, liveYaml);
            String liveJson = mockMvc.perform(get("/v3/api-docs"))
                    .andExpect(status().isOk())
                    .andReturn()
                    .getResponse()
                    .getContentAsString();
            Files.writeString(SNAPSHOT_YAML.getParent().resolve("openapi.json"), liveJson);
            return;
        }

        assertThat(SNAPSHOT_YAML).exists();
        ObjectMapper yamlMapper = new ObjectMapper(new YAMLFactory());
        JsonNode live = yamlMapper.readTree(liveYaml);
        JsonNode expected = yamlMapper.readTree(Files.readString(SNAPSHOT_YAML));

        assertThat(live.path("info").path("title").asText()).isEqualTo("First PR Foundation API");
        assertThat(live.path("paths").has("/api/v1/public/programs")).isTrue();
        assertThat(live.path("paths").has("/api/v1/admin/programs")).isTrue();
        assertThat(live).isEqualTo(expected);
    }
}
