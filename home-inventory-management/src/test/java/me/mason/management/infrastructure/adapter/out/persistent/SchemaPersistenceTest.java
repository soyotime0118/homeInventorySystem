package me.mason.management.infrastructure.adapter.out.persistent;

import me.mason.management.HomeInventoryManagementApplication;
import me.mason.management.application.ports.out.LocationOutput;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.boot.WebApplicationType;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.ConfigurableApplicationContext;

import java.nio.file.Path;

import static org.assertj.core.api.Assertions.assertThat;

class SchemaPersistenceTest {

    @TempDir
    Path dbDir;

    @DisplayName("애플리케이션을 재시작해도 저장한 데이터가 남는다")
    @Test
    void dataSurvivesRestart() {
        try (ConfigurableApplicationContext first = start()) {
            first.getBean(LocationOutput.class).registerLocation("냉장고");
        }

        try (ConfigurableApplicationContext second = start()) {
            assertThat(second.getBean(LocationOutput.class).existByLocationName("냉장고")).isTrue();
        }
    }

    private ConfigurableApplicationContext start() {
        return new SpringApplicationBuilder(HomeInventoryManagementApplication.class)
                .web(WebApplicationType.NONE)
                .run(
                        "--spring.datasource.url=jdbc:h2:file:" + dbDir.resolve("db") + ";mode=mysql",
                        "--spring.jpa.hibernate.ddl-auto=none",
                        "--spring.sql.init.mode=always",
                        "--spring.sql.init.schema-locations=classpath:schema-h2.sql");
    }
}
