package org.firstprfoundation.persistence;

import com.zaxxer.hikari.HikariDataSource;
import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class FlywayMigrationTest {

    @Test
    void migrations_applyOnEmptyDatabase() throws Exception {
        try (HikariDataSource dataSource = emptyDatabase()) {
            Flyway flyway = Flyway.configure()
                    .dataSource(dataSource)
                    .locations("classpath:db/migration")
                    .load();

            var result = flyway.migrate();

            assertThat(result.success).isTrue();
            assertThat(flyway.info().current().getVersion().getVersion()).isEqualTo("7");
            assertThat(flyway.info().applied()).hasSize(7);
            assertThat(tableRowCount(dataSource, "programs")).isEqualTo(5);
            assertThat(tableRowCount(dataSource, "announcements")).isEqualTo(4);
            assertThat(tableRowCount(dataSource, "faqs")).isEqualTo(5);
            assertThat(tableRowCount(dataSource, "banners")).isEqualTo(2);
            assertThat(tableExists(dataSource, "outbox_events")).isTrue();
            assertThat(tableExists(dataSource, "audit_events")).isTrue();
            assertThat(tableExists(dataSource, "processed_events")).isTrue();
        }
    }

    private static HikariDataSource emptyDatabase() {
        HikariDataSource dataSource = new HikariDataSource();
        dataSource.setJdbcUrl("jdbc:h2:mem:flyway-empty-"
                + UUID.randomUUID()
                + ";MODE=PostgreSQL;DB_CLOSE_DELAY=-1");
        dataSource.setUsername("sa");
        dataSource.setPassword("");
        return dataSource;
    }

    private static int tableRowCount(HikariDataSource dataSource, String table) throws Exception {
        try (Connection connection = dataSource.getConnection();
                Statement statement = connection.createStatement();
                ResultSet resultSet = statement.executeQuery("SELECT COUNT(*) FROM " + table)) {
            assertThat(resultSet.next()).isTrue();
            return resultSet.getInt(1);
        }
    }

    private static boolean tableExists(HikariDataSource dataSource, String table) throws Exception {
        try (Connection connection = dataSource.getConnection();
                ResultSet resultSet = connection.getMetaData().getTables(null, null, table.toUpperCase(), null)) {
            if (resultSet.next()) {
                return true;
            }
        }
        try (Connection connection = dataSource.getConnection();
                ResultSet resultSet = connection.getMetaData().getTables(null, null, table.toLowerCase(), null)) {
            return resultSet.next();
        }
    }
}
