package com.example.aibook.task;

import com.example.aibook.config.BackupProperties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * 使用 SQLite 的 VACUUM INTO 生成一致性快照，避免直接拷贝运行中的数据库文件。
 */
@Service
public class DatabaseBackupService {

    private static final Logger log = LoggerFactory.getLogger(DatabaseBackupService.class);
    private static final DateTimeFormatter STAMP = DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss-SSS");

    private final JdbcTemplate jdbcTemplate;
    private final BackupProperties properties;

    public DatabaseBackupService(JdbcTemplate jdbcTemplate, BackupProperties properties) {
        this.jdbcTemplate = jdbcTemplate;
        this.properties = properties;
    }

    @Scheduled(cron = "${app.backup.cron:0 30 3 * * *}")
    public void scheduledBackup() {
        if (!properties.isEnabled()) {
            return;
        }
        try {
            Path backup = backupNow();
            log.info("数据库自动备份完成: {}", backup);
        } catch (Exception e) {
            log.error("数据库自动备份失败", e);
        }
    }

    /**
     * 立即生成一份备份，返回备份文件路径。
     */
    public Path backupNow() throws IOException {
        Path dir = Paths.get(properties.getDir()).toAbsolutePath().normalize();
        Files.createDirectories(dir);

        Path target = dir.resolve("app-" + LocalDateTime.now().format(STAMP) + ".db");
        String sqlPath = target.toString().replace('\\', '/').replace("'", "''");
        jdbcTemplate.execute("VACUUM INTO '" + sqlPath + "'");

        prune(dir);
        return target;
    }

    private void prune(Path dir) throws IOException {
        List<Path> backups;
        try (Stream<Path> stream = Files.list(dir)) {
            backups = stream
                    .filter(path -> path.getFileName().toString().startsWith("app-")
                            && path.getFileName().toString().endsWith(".db"))
                    .sorted(Comparator.comparing((Path path) -> path.getFileName().toString()))
                    .collect(Collectors.toList());
        }

        int keep = Math.max(1, properties.getKeep());
        for (int i = 0; i < backups.size() - keep; i++) {
            Files.deleteIfExists(backups.get(i));
        }
    }
}