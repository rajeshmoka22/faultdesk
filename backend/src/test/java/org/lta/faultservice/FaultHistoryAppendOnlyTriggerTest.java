package org.lta.faultservice;

import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;
import org.testcontainers.utility.DockerImageName;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@Testcontainers(disabledWithoutDocker = true)
class FaultHistoryAppendOnlyTriggerTest {
    private static final String REPORTER_ID = "TRIGGER-TEST-REPORTER";
    private static final String ASSET_ID = "TRIGGER-TEST-ASSET";

    @Container
    private static final PostgreSQLContainer POSTGRES = new PostgreSQLContainer(
            DockerImageName.parse("postgres:16-alpine")
    );

    private static long historyId;

    @BeforeAll
    static void setUpDatabaseAndHistoryRow() throws SQLException {
        Flyway.configure()
                .dataSource(POSTGRES.getJdbcUrl(), POSTGRES.getUsername(), POSTGRES.getPassword())
                .locations("classpath:db/migration")
                .target("1")
                .load()
                .migrate();

        try (Connection connection = openConnection(); Statement statement = connection.createStatement()) {
            statement.executeUpdate("insert into users (id, name, role) values ('" + REPORTER_ID + "', 'Trigger Test Reporter', 'REPORTER')");
            statement.executeUpdate("insert into stations (name, code, line_code, line_name) values ('Trigger Test Station', 'TRG', 'TRG', 'Trigger Test Line')");
            statement.executeUpdate("insert into assets (id, station_id, asset_type, description) " +
                    "select '" + ASSET_ID + "', id, 'SIGNAL', 'Trigger test asset' from stations where code = 'TRG'");
            statement.executeUpdate("insert into faults (severity, status, description, asset_id, reporter_id) " +
                    "values ('HIGH', 'OPEN', 'Trigger test fault', '" + ASSET_ID + "', '" + REPORTER_ID + "')");
            statement.executeUpdate("insert into fault_history (fault_id, from_status, to_status, changed_by, note) " +
                    "select id, null, 'OPEN', '" + REPORTER_ID + "', 'Initial report' from faults " +
                    "where description = 'Trigger test fault'");
            try (ResultSet resultSet = statement.executeQuery("select id from fault_history")) {
                if (!resultSet.next()) {
                    throw new SQLException("Expected test fault history row to be created");
                }
                historyId = resultSet.getLong("id");
            }
        }
    }

    @Test
    void updateAndDeleteAreRejectedByAppendOnlyTrigger() throws SQLException {
        SQLException updateException = assertThrows(SQLException.class, () -> {
            try (Connection connection = openConnection();
                 PreparedStatement statement = connection.prepareStatement(
                         "update fault_history set note = 'Modified history' where id = ?")) {
                statement.setLong(1, historyId);
                statement.executeUpdate();
            }
        });
        assertTrue(updateException.getMessage().contains("fault_history is append-only"));

        SQLException deleteException = assertThrows(SQLException.class, () -> {
            try (Connection connection = openConnection();
                 PreparedStatement statement = connection.prepareStatement(
                         "delete from fault_history where id = ?")) {
                statement.setLong(1, historyId);
                statement.executeUpdate();
            }
        });
        assertTrue(deleteException.getMessage().contains("fault_history is append-only"));

        try (Connection connection = openConnection();
             PreparedStatement statement = connection.prepareStatement(
                     "select count(*) from fault_history where id = ?")) {
            statement.setLong(1, historyId);
            try (ResultSet resultSet = statement.executeQuery()) {
                resultSet.next();
                assertEquals(1, resultSet.getInt(1), "The history row must remain unchanged after rejected mutations");
            }
        }
    }

    private static Connection openConnection() throws SQLException {
        return DriverManager.getConnection(POSTGRES.getJdbcUrl(), POSTGRES.getUsername(), POSTGRES.getPassword());
    }
}
