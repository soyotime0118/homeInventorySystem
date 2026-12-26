package me.mason.management.infrastructure.backup;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Stream;

/**
 * H2 DB 를 하루 한 번 zip 으로 백업한다. home.backup.dir 을 지정했을 때만 동작한다.
 */
@Slf4j
@Configuration
@EnableScheduling
@ConditionalOnProperty("home.backup.dir")
public class DatabaseBackup {

    private static final int KEEP = 14;
    private static final String NAME_PATTERN = "homedb-\\d{4}-\\d{2}-\\d{2}\\.zip";

    private final JdbcTemplate jdbcTemplate;
    private final Path directory;

    public DatabaseBackup(JdbcTemplate jdbcTemplate, @Value("${home.backup.dir}") Path directory) {
        this.jdbcTemplate = jdbcTemplate;
        this.directory = directory.toAbsolutePath();
    }

    /**
     * 잠자기 상태였던 컴퓨터에서도 놓치지 않도록 매시간 오늘 백업이 있는지 확인한다.
     *
     * @return 오늘의 백업 파일
     */
    @Scheduled(fixedDelay = 60 * 60 * 1000)
    public synchronized Path backupIfMissing() throws IOException {
        Files.createDirectories(directory);
        Path target = directory.resolve("homedb-" + LocalDate.now() + ".zip");
        if (Files.notExists(target)) {
            // 쓰는 도중에 중단돼도 불완전한 파일이 백업으로 남지 않도록 임시 파일을 거친다
            Path temporary = directory.resolve(target.getFileName() + ".tmp");
            jdbcTemplate.execute("BACKUP TO '" + temporary.toString().replace("'", "''") + "'");
            Files.move(temporary, target);
            log.info("DB backup created: {}", target);
        }
        deleteOld();
        return target;
    }

    private void deleteOld() throws IOException {
        List<Path> backups;
        try (Stream<Path> files = Files.list(directory)) {
            backups = files.filter(path -> path.getFileName().toString().matches(NAME_PATTERN))
                    .sorted(Comparator.<Path>naturalOrder().reversed())
                    .toList();
        }
        for (Path old : backups.stream().skip(KEEP).toList()) {
            Files.delete(old);
        }
    }
}
