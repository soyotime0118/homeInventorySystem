package me.mason.management.infrastructure.adapter.in.web;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import me.mason.management.application.ports.out.LocationOutput;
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

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class InventoryExpiryAndQueryApiTest {

    private static final String TOMORROW = LocalDate.now().plusDays(1).toString();
    private static final String NEXT_MONTH = LocalDate.now().plusMonths(1).toString();
    private static final String YESTERDAY = LocalDate.now().minusDays(1).toString();

    @Autowired
    MockMvc mockMvc;

    @Autowired
    ObjectMapper objectMapper;

    @Autowired
    LocationOutput locations;

    long locationId;

    @BeforeEach
    void setUp() {
        locationId = locations.registerLocation("냉장고").getLocationId().value();
    }

    @Test
    @DisplayName("등록할 때 입력한 유통기한과 위치를 응답으로 돌려준다")
    void registerWithExpiryDate() throws Exception {
        JsonNode actual = register(",\"expiryDate\":\"" + NEXT_MONTH + "\"");

        assertThat(actual.get("expiryDate").asText()).isEqualTo(NEXT_MONTH);
        assertThat(actual.get("locationId").asLong()).isEqualTo(locationId);
        assertThat(actual.get("lastUsedDate").isNull()).isTrue();
    }

    @Test
    @DisplayName("등록은 이미 갖고 있던 물건이므로 구매일을 남기지 않는다")
    void registerHasNoPurchaseDate() throws Exception {
        assertThat(register("").get("lastPurchase").isNull()).isTrue();
    }

    @Test
    @DisplayName("신규 구입은 오늘을 구매일로 남긴다")
    void purchaseNewRecordsPurchaseDate() throws Exception {
        JsonNode actual = call(post("/inventory/purchase"), newItem(""), 200);

        assertThat(actual.get("lastPurchase").asText()).isEqualTo(LocalDate.now().toString());
    }

    @Test
    @DisplayName("유통기한을 입력하지 않으면 비워 둔다")
    void registerWithoutExpiryDate() throws Exception {
        assertThat(register("").get("expiryDate").isNull()).isTrue();
    }

    @Test
    @DisplayName("신규 구입할 때 유통기한을 입력할 수 있다")
    void purchaseNewWithExpiryDate() throws Exception {
        JsonNode actual = call(post("/inventory/purchase"), newItem(",\"expiryDate\":\"" + NEXT_MONTH + "\""), 200);

        assertThat(actual.get("expiryDate").asText()).isEqualTo(NEXT_MONTH);
    }

    @Test
    @DisplayName("지난 날짜의 유통기한으로 등록·구입하면 400")
    void pastExpiryDate() throws Exception {
        String expiry = ",\"expiryDate\":\"" + YESTERDAY + "\"";
        long id = register("").get("inventoryId").asLong();

        call(post("/inventory/register"), registration(expiry), 400);
        call(post("/inventory/purchase"), newItem(expiry), 400);
        call(put("/inventory/purchase/" + id + "/1").param("expiryDate", YESTERDAY), "", 400);
    }

    @Test
    @DisplayName("기존 재고를 구입할 때 유통기한을 보내면 바뀌고, 안 보내면 유지된다")
    void purchaseExistingWithExpiryDate() throws Exception {
        long id = register(",\"expiryDate\":\"" + TOMORROW + "\"").get("inventoryId").asLong();

        JsonNode kept = call(put("/inventory/purchase/" + id + "/1"), "", 200);
        JsonNode changed = call(put("/inventory/purchase/" + id + "/1").param("expiryDate", NEXT_MONTH), "", 200);

        assertThat(kept.get("expiryDate").asText()).isEqualTo(TOMORROW);
        assertThat(changed.get("expiryDate").asText()).isEqualTo(NEXT_MONTH);
    }

    @Test
    @DisplayName("유통기한 당일까지는 사용할 수 있다")
    void useOnExpiryDate() throws Exception {
        long id = register(",\"expiryDate\":\"" + LocalDate.now() + "\"").get("inventoryId").asLong();

        call(patch("/inventory/use/" + id + "/1"), "", 200);
    }

    @Test
    @DisplayName("수정할 때 구매일과 유통기한을 날짜로 보낸다")
    void updateDates() throws Exception {
        long id = register("").get("inventoryId").asLong();

        JsonNode actual = call(put("/inventory/update"), "{\"inventoryId\":" + id
                + ",\"purchaseDate\":\"" + YESTERDAY + "\",\"expiryDate\":\"" + NEXT_MONTH + "\"}", 200);

        assertThat(actual.get("lastPurchase").asText()).isEqualTo(YESTERDAY);
        assertThat(actual.get("expiryDate").asText()).isEqualTo(NEXT_MONTH);
    }

    @Test
    @DisplayName("수정은 이미 지난 유통기한도 입력할 수 있다")
    void updateAllowsPastExpiryDate() throws Exception {
        long id = register("").get("inventoryId").asLong();

        JsonNode actual = call(put("/inventory/update"),
                "{\"inventoryId\":" + id + ",\"expiryDate\":\"" + YESTERDAY + "\"}", 200);

        assertThat(actual.get("expiryDate").asText()).isEqualTo(YESTERDAY);
    }

    @Test
    @DisplayName("단건과 전체를 조회할 수 있다")
    void findOneAndAll() throws Exception {
        long id = register("").get("inventoryId").asLong();
        register("");

        assertThat(call(get("/inventory/" + id), "", 200).get("itemName").asText()).isEqualTo("우유");
        assertThat(call(get("/inventory"), "", 200)).hasSize(2);
    }

    @Test
    @DisplayName("없는 재고를 조회하면 404")
    void findUnknown() throws Exception {
        call(get("/inventory/999999"), "", 404);
    }

    private JsonNode register(String extra) throws Exception {
        return call(post("/inventory/register"), registration(extra), 200);
    }

    private String registration(String extra) {
        return "{\"itemName\":\"우유\",\"quantity\":2,\"locationId\":" + locationId + extra + "}";
    }

    private String newItem(String extra) {
        return "{\"name\":\"우유\",\"quantity\":2,\"locationId\":" + locationId + extra + "}";
    }

    private JsonNode call(MockHttpServletRequestBuilder request, String body, int expectedStatus) throws Exception {
        String response = mockMvc.perform(request.contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().is(expectedStatus))
                .andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);
        return objectMapper.readTree(response);
    }
}
