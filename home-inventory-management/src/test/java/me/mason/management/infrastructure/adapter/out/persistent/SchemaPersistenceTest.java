package me.mason.management.infrastructure.adapter.out.persistent;

import me.mason.management.HomeInventoryManagementApplication;
import me.mason.management.application.ports.out.LocationOutput;
import me.mason.management.application.ports.out.ModifyInventoryStateOutput;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.boot.WebApplicationType;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.ConfigurableApplicationContext;

import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;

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

    @DisplayName("이전 버전의 DB 에는 새 컬럼이 추가되고 기존 데이터는 남는다")
    @Test
    void existingDatabaseGetsNewColumns() throws Exception {
        try (Connection connection = DriverManager.getConnection(url(), "sa", "");
             Statement statement = connection.createStatement()) {
            statement.execute("CREATE TABLE items (item_id bigint AUTO_INCREMENT PRIMARY KEY, item_name VARCHAR(100) NOT NULL,"
                    + " category_id INT, brand VARCHAR(50), purchase_location VARCHAR(100), purchase_date DATE,"
                    + " last_used_date DATE, expiry_date DATE, quantity INT DEFAULT 0, location_id INT)");
            statement.execute("INSERT INTO items (item_name, quantity) VALUES ('우유', 1)");
        }

        try (ConfigurableApplicationContext context = start()) {
            assertThat(context.getBean(ModifyInventoryStateOutput.class).findAll())
                    .singleElement()
                    .satisfies(item -> assertThat(item.getMinQuantity()).isEqualTo(1));
        }
    }

    private String url() {
        return "jdbc:h2:file:" + dbDir.resolve("db") + ";mode=mysql";
    }

    private ConfigurableApplicationContext start() {
        return new SpringApplicationBuilder(HomeInventoryManagementApplication.class)
                .web(WebApplicationType.NONE)
                .run(
                        "--spring.datasource.url=" + url(),
                        "--spring.datasource.username=sa",
                        "--spring.jpa.hibernate.ddl-auto=none",
                        "--spring.sql.init.mode=always",
                        "--spring.sql.init.schema-locations=classpath:schema-h2.sql");
    }
}
