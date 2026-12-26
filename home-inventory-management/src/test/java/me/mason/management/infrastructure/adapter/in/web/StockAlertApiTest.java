package me.mason.management.infrastructure.adapter.in.web;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import me.mason.management.application.ports.out.LocationOutput;
import me.mason.management.application.ports.out.ModifyInventoryStateOutput;
import me.mason.management.domain.model.Inventory;
import me.mason.management.domain.model.Location.LocationId;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class StockAlertApiTest {

    @Autowired
    MockMvc mockMvc;

    @Autowired
    ObjectMapper objectMapper;

    @Autowired
    LocationOutput locations;

    @Autowired
    ModifyInventoryStateOutput inventories;

    long locationId;

    @BeforeEach
    void setUp() {
        locationId = locations.registerLocation("냉장고").getLocationId().value();
    }

    @Test
    @DisplayName("재고가 최소 수량보다 적은 물품만 부족 목록에 나온다")
    void lowStock() throws Exception {
        register("부족", 1, ",\"minQuantity\":2");
        register("딱맞음", 2, ",\"minQuantity\":2");
        register("다씀", 0, "");
        register("하나남음", 1, "");
        register("알림끔", 0, ",\"minQuantity\":0");

        assertThat(names("/inventory/low-stock")).containsExactlyInAnyOrder("부족", "다씀");
    }

    @Test
    @DisplayName("기한 안에 만료되거나 이미 만료된 재고를 빠른 순서로 보여준다")
    void expiring() throws Exception {
        register("일주일", 1, expiry(7));
        register("내일", 1, expiry(1));
        register("다음달", 1, expiry(30));
        register("기한없음", 1, "");
        register("다씀", 0, expiry(1));
        inventories.addInventory(Inventory.builder()
                .itemName("지남")
                .quantity(Inventory.Quantity.of(1))
                .locationId(new LocationId(locationId))
                .expiryDate(LocalDate.now().minusDays(1).atStartOfDay())
                .build());

        assertThat(names("/inventory/expiring")).containsExactly("지남", "내일", "일주일");
        assertThat(names("/inventory/expiring?days=1")).containsExactly("지남", "내일");
    }

    @Test
    @DisplayName("최소 수량은 신규 구입과 수정에서도 지정할 수 있다")
    void minQuantityInput() throws Exception {
        long id = call(post("/inventory/purchase"),
                "{\"name\":\"우유\",\"quantity\":1,\"locationId\":" + locationId + ",\"minQuantity\":3}", 200)
                .get("inventoryId").asLong();
        assertThat(call(get("/inventory/" + id), "", 200).get("minQuantity").asLong()).isEqualTo(3);

        call(put("/inventory/update"), "{\"inventoryId\":" + id + ",\"minQuantity\":5}", 200);
        call(put("/inventory/update"), "{\"inventoryId\":" + id + ",\"itemName\":\"두유\"}", 200);

        assertThat(call(get("/inventory/" + id), "", 200).get("minQuantity").asLong()).isEqualTo(5);
    }

    @Test
    @DisplayName("음수 최소 수량과 음수 기간은 400")
    void negativeValues() throws Exception {
        call(post("/inventory/register"), body("우유", 1, ",\"minQuantity\":-1"), 400);
        call(post("/inventory/purchase"),
                "{\"name\":\"우유\",\"quantity\":1,\"locationId\":" + locationId + ",\"minQuantity\":-1}", 400);
        call(get("/inventory/expiring?days=-1"), "", 400);
    }

    private String expiry(int days) {
        return ",\"expiryDate\":\"" + LocalDate.now().plusDays(days) + "\"";
    }

    private String body(String name, int quantity, String extra) {
        return "{\"itemName\":\"" + name + "\",\"quantity\":" + quantity + ",\"locationId\":" + locationId + extra + "}";
    }

    private void register(String name, int quantity, String extra) throws Exception {
        call(post("/inventory/register"), body(name, quantity, extra), 200);
    }

    private List<String> names(String url) throws Exception {
        return call(get(url), "", 200).findValuesAsText("itemName");
    }

    private JsonNode call(MockHttpServletRequestBuilder request, String body, int expectedStatus) throws Exception {
        String response = mockMvc.perform(request.contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().is(expectedStatus))
                .andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);
        return objectMapper.readTree(response);
    }
}
