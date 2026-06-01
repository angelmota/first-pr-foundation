package org.firstprfoundation.persistence;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Data access uses parameterized JPQL — no native SQL concatenation in repositories.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class PersistenceQuerySafetyTest {

    private static final Path DOMAIN_PACKAGE =
            Path.of("src/main/java/org/firstprfoundation/domain").normalize();

    @Autowired
    private MockMvc mockMvc;

    @Test
    void domainRepositories_doNotUseNativeQueries() throws IOException {
        try (Stream<Path> files = Files.walk(DOMAIN_PACKAGE)) {
            files.filter(path -> path.getFileName().toString().endsWith("Repository.java"))
                    .forEach(PersistenceQuerySafetyTest::assertNoNativeQuery);
        }
    }

    @Test
    void domainRepositories_useNamedParameters_inCustomQueries() throws IOException {
        try (Stream<Path> files = Files.walk(DOMAIN_PACKAGE)) {
            files.filter(path -> path.getFileName().toString().endsWith("Repository.java"))
                    .forEach(PersistenceQuerySafetyTest::assertNamedParametersWhenQueryPresent);
        }
    }

    @Test
    void publicProgramSlug_sqlInjectionAttempt_returns404Not500() throws Exception {
        mockMvc.perform(get("/api/v1/public/programs/{slug}", "' OR '1'='1"))
                .andExpect(status().isNotFound());
    }

    private static void assertNoNativeQuery(Path repositoryFile) {
        try {
            String source = Files.readString(repositoryFile);
            assertThat(source)
                    .as(repositoryFile.toString())
                    .doesNotContain("nativeQuery = true")
                    .doesNotContain("nativeQuery=true")
                    .doesNotContain("createNativeQuery")
                    .doesNotContain("JdbcTemplate");
        } catch (IOException ex) {
            throw new AssertionError("Failed to read " + repositoryFile, ex);
        }
    }

    private static void assertNamedParametersWhenQueryPresent(Path repositoryFile) {
        try {
            String source = Files.readString(repositoryFile);
            if (!source.contains("@Query") || !hasNamedQueryParameters(source)) {
                return;
            }
            assertThat(source)
                    .as(repositoryFile + " should bind query parameters with @Param")
                    .contains("@Param(");
        } catch (IOException ex) {
            throw new AssertionError("Failed to read " + repositoryFile, ex);
        }
    }

    private static boolean hasNamedQueryParameters(String source) {
        return source.matches("(?s).*:([A-Za-z][A-Za-z0-9]*).*");
    }
}
