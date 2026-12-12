package com.example.aibook;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.scheduling.annotation.EnableScheduling;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;

@SpringBootApplication
@ConfigurationPropertiesScan
@EnableScheduling
public class AiBookkeepingApplication {

    public static void main(String[] args) throws IOException {
        ensureDataDir();
        SpringApplication.run(AiBookkeepingApplication.class, args);
    }

    /**
     * SQLite 不会自动创建父目录，启动前确保数据目录存在。
     */
    private static void ensureDataDir() throws IOException {
        String dataDir = System.getenv().getOrDefault("APP_DATA_DIR", "./data");
        Files.createDirectories(Paths.get(dataDir));
    }
}