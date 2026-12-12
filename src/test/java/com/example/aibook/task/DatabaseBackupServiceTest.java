package com.example.aibook.task;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE)
class DatabaseBackupServiceTest {

    private static final Path DB_PATH =
            Paths.get("target", "test-backup-src-" + UUID.randomUUID() + ".db").toAbsolutePath();
    private static final Path BACKUP_DIR =
            Paths.get("target", "test-backups-" + UUID.randomUUID()).toAbsolutePath();

    @DynamicPropertySource
    static void datasource(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url",
                () -> "jdbc:sqlite:" + DB_PATH.toString().replace('\\', '/'));
        registry.add("mybatis-plus.configuration.log-impl",
                () -> "org.apache.ibatis.logging.nologging.NoLoggingImpl");
        registry.add("app.backup.dir",
                () -> BACKUP_DIR.toString().replace('\\', '/'));
    }

    @Autowired
    private DatabaseBackupService backupService;

    @Test
    void createsReadableSnapshotOfDatabase() throws Exception {
        Path backup = backupService.backupNow();

        assertThat(backup).exists();
        assertThat(Files.size(backup)).isGreaterThan(0);

        try (Connection connection = DriverManager.getConnection(
                "jdbc:sqlite:" + backup.toString().replace('\\', '/'));
             Statement statement = connection.createStatement();
             ResultSet resultSet = statement.executeQuery("SELECT COUNT(*) FROM app_user")) {
            assertThat(resultSet.next()).isTrue();
            assertThat(resultSet.getInt(1)).isGreaterThanOrEqualTo(1);
        }
    }
}