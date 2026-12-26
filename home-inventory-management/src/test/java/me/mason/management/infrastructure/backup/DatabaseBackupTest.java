package me.mason.management.infrastructure.backup;

import me.mason.management.HomeInventoryManagementApplication;
import me.mason.management.application.ports.out.LocationOutput;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.boot.WebApplicationType;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.ConfigurableApplicationContext;

import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Stream;
import java.util.zip.ZipInputStream;

import static org.assertj.core.api.Assertions.assertThat;

class DatabaseBackupTest {

    @TempDir
    Path dir;

    @DisplayName("백업 파일을 풀어 실행하면 데이터가 복원된다")
    @Test
    void restoreFromBackup() throws Exception {
        Path backup;
        try (ConfigurableApplicationContext context = start(dir.resolve("db"))) {
            context.getBean(LocationOutput.class).registerLocation("냉장고");
            Files.deleteIfExists(todayBackup());
            backup = context.getBean(DatabaseBackup.class).backupIfMissing();
        }

        Path restored = Files.createDirectory(dir.resolve("restored"));
        try (InputStream in = Files.newInputStream(backup); ZipInputStream zip = new ZipInputStream(in)) {
            for (var entry = zip.getNextEntry(); entry != null; entry = zip.getNextEntry()) {
                Files.copy(zip, restored.resolve(entry.getName()));
            }
        }

        try (ConfigurableApplicationContext context = start(restored.resolve("db"))) {
            assertThat(context.getBean(LocationOutput.class).existByLocationName("냉장고")).isTrue();
        }
    }

    @DisplayName("최근 14개의 백업만 남긴다")
    @Test
    void keepsRecentBackups() throws Exception {
        Path backups = Files.createDirectories(dir.resolve("backups"));
        for (int day = 1; day <= 20; day++) {
            Files.createFile(backups.resolve("homedb-" + LocalDate.now().minusDays(day) + ".zip"));
        }
        Path other = Files.createFile(backups.resolve("메모.txt"));

        try (ConfigurableApplicationContext context = start(dir.resolve("db"))) {
            context.getBean(DatabaseBackup.class).backupIfMissing();
        }

        try (Stream<Path> files = Files.list(backups)) {
            List<String> names = files.map(path -> path.getFileName().toString()).toList();
            assertThat(names).hasSize(15)
                    .contains(todayBackup().getFileName().toString(), other.getFileName().toString())
                    .contains("homedb-" + LocalDate.now().minusDays(13) + ".zip")
                    .doesNotContain("homedb-" + LocalDate.now().minusDays(14) + ".zip");
        }
    }

    private Path todayBackup() {
        return dir.resolve("backups").resolve("homedb-" + LocalDate.now() + ".zip");
    }

    private ConfigurableApplicationContext start(Path database) {
        return new SpringApplicationBuilder(HomeInventoryManagementApplication.class)
                .web(WebApplicationType.NONE)
                .run(
                        "--spring.datasource.url=jdbc:h2:file:" + database + ";mode=mysql",
                        "--spring.datasource.username=sa",
                        "--spring.jpa.hibernate.ddl-auto=none",
                        "--spring.sql.init.mode=always",
                        "--spring.sql.init.schema-locations=classpath:schema-h2.sql",
                        "--home.backup.dir=" + dir.resolve("backups"));
    }
}
