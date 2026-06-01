package org.firstprfoundation.security;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Ensures local secret files stay out of version control.
 */
class SecretsHygieneTest {

    private static final Path REPO_ROOT = Path.of("..").normalize().toAbsolutePath();

    @Test
    void dotEnv_isListedInGitignore() throws IOException {
        String gitignore = Files.readString(REPO_ROOT.resolve(".gitignore"));
        assertThat(gitignore.lines().map(String::trim).anyMatch(".env"::equals)).isTrue();
    }

    @Test
    void dotEnv_isNotTrackedByGit() throws Exception {
        assertThat(gitLsFiles(".env")).isEmpty();
    }

    @Test
    void envExample_exists() {
        assertThat(REPO_ROOT.resolve(".env.example")).exists();
    }

    @Test
    void noTrackedDotEnvFiles_inRepository() throws Exception {
        String tracked = gitLsFilesAll();
        assertThat(tracked.lines().filter(line -> line.matches("(?i).*(/|^)\\.env$")).toList()).isEmpty();
    }

    private static String gitLsFiles(String path) throws Exception {
        Process process = new ProcessBuilder("git", "ls-files", path)
                .directory(REPO_ROOT.toFile())
                .redirectErrorStream(true)
                .start();
        assertThat(process.waitFor(10, TimeUnit.SECONDS)).isTrue();
        assertThat(process.exitValue()).isZero();
        return new String(process.getInputStream().readAllBytes());
    }

    private static String gitLsFilesAll() throws Exception {
        Process process = new ProcessBuilder("git", "ls-files")
                .directory(REPO_ROOT.toFile())
                .redirectErrorStream(true)
                .start();
        assertThat(process.waitFor(30, TimeUnit.SECONDS)).isTrue();
        assertThat(process.exitValue()).isZero();
        return new String(process.getInputStream().readAllBytes());
    }
}
