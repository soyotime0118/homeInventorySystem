package me.mason.management.infrastructure.adapter.in.web;

import me.mason.management.application.ports.out.LocationOutput;
import me.mason.management.application.ports.out.ModifyInventoryStateOutput;
import me.mason.management.domain.model.Inventory;
import me.mason.management.domain.model.Inventory.Quantity;
import me.mason.management.domain.model.Location.LocationId;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class InventoryApiTest {

    private static final long UNKNOWN_ID = 999_999L;

    @Autowired
    MockMvc mockMvc;

    @Autowired
    ModifyInventoryStateOutput inventories;

    @Autowired
    LocationOutput locations;

    long locationId;
    long inventoryId;

    @BeforeEach
    void setUp() {
        locationId = locations.registerLocation("창고").getLocationId().value();
        inventoryId = save(LocalDateTime.now().plusDays(30));
    }

    @Test
    @DisplayName("일부 항목만 수정하면 나머지 값은 유지된다")
    void partialUpdateKeepsOtherValues() throws Exception {
        perform(put("/inventory/update"), "{\"inventoryId\":" + inventoryId + ",\"itemName\":\"새 이름\"}", 200);

        Inventory actual = load();
        assertThat(actual.getItemName()).isEqualTo("새 이름");
        assertThat(actual.getBrand()).isEqualTo("브랜드");
        assertThat(actual.getPurchaseLocation()).isEqualTo("마트");
        assertThat(actual.getLocationId()).isEqualTo(new LocationId(locationId));
    }

    @Test
    @DisplayName("없는 재고를 수정하면 404")
    void updateUnknownInventory() throws Exception {
        perform(put("/inventory/update"), "{\"inventoryId\":" + UNKNOWN_ID + "}", 404);
    }

    @Test
    @DisplayName("없는 위치로 수정하면 400")
    void updateToUnknownLocation() throws Exception {
        perform(put("/inventory/update"),
                "{\"inventoryId\":" + inventoryId + ",\"locationId\":" + UNKNOWN_ID + "}", 400);
        assertThat(load().getLocationId()).isEqualTo(new LocationId(locationId));
    }

    @Test
    @DisplayName("없는 위치로 이동하면 400")
    void moveToUnknownLocation() throws Exception {
        perform(put("/inventory/" + inventoryId + "/location/" + UNKNOWN_ID), "", 400);
        assertThat(load().getLocationId()).isEqualTo(new LocationId(locationId));
    }

    @Test
    @DisplayName("없는 재고를 이동하면 404")
    void moveUnknownInventory() throws Exception {
        perform(put("/inventory/" + UNKNOWN_ID + "/location/" + locationId), "", 404);
    }

    @Test
    @DisplayName("없는 위치에 신규 구입하면 400")
    void purchaseNewAtUnknownLocation() throws Exception {
        perform(post("/inventory/purchase"),
                "{\"name\":\"우유\",\"quantity\":1,\"locationId\":" + UNKNOWN_ID + "}", 400);
    }

    @ParameterizedTest(name = "name=\"{0}\", quantity={1}")
    @CsvSource({"우유,0", "우유,-1", "'',1"})
    @DisplayName("신규 구입의 이름이 비었거나 수량이 1 미만이면 400")
    void invalidNewPurchase(String name, int quantity) throws Exception {
        perform(post("/inventory/purchase"),
                "{\"name\":\"" + name + "\",\"quantity\":" + quantity + ",\"locationId\":" + locationId + "}", 400);
    }

    @ParameterizedTest
    @ValueSource(ints = {0, -1})
    @DisplayName("사용·구입 수량이 1 미만이면 400")
    void quantityBelowOne(int quantity) throws Exception {
        perform(patch("/inventory/use/" + inventoryId + "/" + quantity), "", 400);
        perform(put("/inventory/purchase/" + inventoryId + "/" + quantity), "", 400);
    }

    @Test
    @DisplayName("없는 재고를 사용·구입·삭제하면 404")
    void unknownInventory() throws Exception {
        perform(patch("/inventory/use/" + UNKNOWN_ID + "/1"), "", 404);
        perform(put("/inventory/purchase/" + UNKNOWN_ID + "/1"), "", 404);
        perform(delete("/inventory/" + UNKNOWN_ID), "", 404);
    }

    @Test
    @DisplayName("재고보다 많이 사용하면 400")
    void useMoreThanStock() throws Exception {
        perform(patch("/inventory/use/" + inventoryId + "/100"), "", 400);
    }

    @Test
    @DisplayName("유통기한이 지난 재고를 사용하면 400")
    void useExpired() throws Exception {
        long expired = save(LocalDateTime.now().minusDays(1));

        perform(patch("/inventory/use/" + expired + "/1"), "", 400);
    }

    private long save(LocalDateTime expiryDate) {
        return inventories.addInventory(Inventory.builder()
                        .itemName("우유")
                        .quantity(Quantity.of(5))
                        .locationId(new LocationId(locationId))
                        .brand("브랜드")
                        .purchaseLocation("마트")
                        .expiryDate(expiryDate)
                        .build())
                .getInventoryId().getValue();
    }

    private Inventory load() {
        return inventories.loadByInventoryId(Inventory.InventoryId.of(inventoryId)).orElseThrow();
    }

    private void perform(MockHttpServletRequestBuilder request, String body, int expectedStatus) throws Exception {
        mockMvc.perform(request.contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().is(expectedStatus));
    }
}
