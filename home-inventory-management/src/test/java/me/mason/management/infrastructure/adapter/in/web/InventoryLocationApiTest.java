package me.mason.management.infrastructure.adapter.in.web;

import me.mason.management.application.ports.in.ManageInventoryInput;
import me.mason.management.application.ports.in.SearchInventoryInput;
import me.mason.management.application.ports.in.dto.RegisterInventoryCommand;
import me.mason.management.application.ports.out.LocationOutput;
import me.mason.management.domain.model.Inventory;
import me.mason.management.domain.model.Location.LocationId;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class InventoryLocationApiTest {

    @Autowired
    MockMvc mockMvc;

    @Autowired
    ManageInventoryInput manageInventory;

    @Autowired
    SearchInventoryInput searchInventory;

    @Autowired
    LocationOutput locations;

    @Test
    @DisplayName("보관 위치를 바꾸면 위치만 바뀌고 나머지 값은 유지된다")
    void changeLocationKeepsOtherValues() throws Exception {
        long from = locations.registerLocation("신발장").getLocationId().value();
        long to = locations.registerLocation("세탁실").getLocationId().value();
        LocalDate expiryDate = LocalDate.now().plusDays(10);
        Inventory saved = manageInventory.registerInventory(
                new RegisterInventoryCommand("세제", 3, (int) from, "브랜드", "마트", expiryDate, 2L));

        mockMvc.perform(put("/inventory/" + saved.getInventoryId().getValue() + "/location/" + to))
                .andExpect(status().isOk());

        Inventory actual = searchInventory.findById(saved.getInventoryId());
        assertThat(actual.getLocationId()).isEqualTo(new LocationId(to));
        assertThat(actual.getItemName()).isEqualTo("세제");
        assertThat(actual.getQuantity().value()).isEqualTo(3);
        assertThat(actual.getBrand()).isEqualTo("브랜드");
        assertThat(actual.getPurchaseLocation()).isEqualTo("마트");
        assertThat(actual.getExpiryDate().toLocalDate()).isEqualTo(expiryDate);
        assertThat(actual.getMinQuantity()).isEqualTo(2);
    }
}
