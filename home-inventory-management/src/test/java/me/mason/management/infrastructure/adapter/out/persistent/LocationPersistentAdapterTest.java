package me.mason.management.infrastructure.adapter.out.persistent;

import me.mason.management.application.ports.out.LocationOutput;
import me.mason.management.domain.exception.DuplicateLocationNameException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@Transactional
class LocationPersistentAdapterTest {

    @Autowired
    LocationOutput locations;

    @Test
    @DisplayName("UNIQUE 제약을 어기면 DuplicateLocationNameException 으로 바꿔 던진다")
    void duplicateNameViolatesUniqueConstraint() {
        locations.registerLocation("베란다");

        assertThatThrownBy(() -> locations.registerLocation("베란다"))
                .isInstanceOf(DuplicateLocationNameException.class);
    }
}
