package me.mason.management;

import me.mason.fake.FakeInventoryRepository;
import me.mason.management.application.ports.out.InventoryOutput;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.context.annotation.Bean;

@AutoConfiguration
public class MyTestConfiguration {

    @Bean
    public InventoryOutput fakeInventoryRepository() {
        return new FakeInventoryRepository();
    }
}
