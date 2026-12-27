package me.mason.management.domain.model;

import me.mason.management.domain.model.Inventory.InventoryBuilder;
import me.mason.management.domain.model.Inventory.InventoryId;
import me.mason.management.domain.model.Inventory.Quantity;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Objects;

public class InventoryFactory {

    /**
     * 이미 갖고 있던 물건을 등록합니다. 언제 샀는지 알 수 없으므로 구매 일시는 비워 둡니다.
     *
     * @param itemName         물품명
     * @param quantity         수량
     * @param locationId       위치 ID
     * @param brand            브랜드 이름
     * @param purchaseLocation 구매 위치
     * @param expiryDate       유통기한, 없으면 null
     * @param minQuantity      최소 수량, null 이면 기본값
     * @return 생성된 Inventory 객체
     */
    public static Inventory createRegistered(
            String itemName,
            long quantity,
            long locationId,
            String brand,
            String purchaseLocation,
            LocalDate expiryDate,
            Long minQuantity
    ) {
        return create(itemName, quantity, locationId, brand, purchaseLocation, null, expiryDate, minQuantity);
    }

    /**
     * 새로 구매한 물건을 추가합니다. 구매 일시는 현재 시간입니다.
     * 인자는 {@link #createRegistered} 와 같습니다.
     */
    public static Inventory createPurchased(
            String itemName,
            long quantity,
            long locationId,
            String brand,
            String purchaseLocation,
            LocalDate expiryDate,
            Long minQuantity
    ) {
        return create(itemName, quantity, locationId, brand, purchaseLocation,
                LocalDateTime.now(), expiryDate, minQuantity);
    }

    private static Inventory create(
            String itemName,
            long quantity,
            long locationId,
            String brand,
            String purchaseLocation,
            LocalDateTime lastPurchase,
            LocalDate expiryDate,
            Long minQuantity
    ) {
        Inventory inventory = withoutId(
                itemName,
                quantity,
                locationId,
                brand,
                purchaseLocation,
                lastPurchase,
                Inventory.newExpiryDate(expiryDate)
        ).build();
        inventory.changeMinQuantity(minQuantity);
        return inventory;
    }


    private static InventoryBuilder defaultBuilder(
            InventoryId inventoryId,
            String itemName,
            Quantity quantity,
            me.mason.management.domain.model.Location.LocationId locationId,
            String brand,
            String purchaseLocation,
            LocalDateTime lastPurchase,
            LocalDateTime lastUsedDate,
            LocalDateTime expiryDate

    ) {
        InventoryBuilder builder = Inventory.builder()
                .itemName(itemName)
                .quantity(quantity)
                .locationId(locationId)
                .brand(brand)
                .purchaseLocation(purchaseLocation)
                .lastUsedDate(lastUsedDate)
                .lastPurchase(lastPurchase)
                .expiryDate(expiryDate);
        if (Objects.nonNull(inventoryId)) {
            builder.inventoryId(inventoryId);
        }
        return builder;
    }

    /**
     * {@link InventoryId }가 존재하는 경우 사용하는 Builder, 주로 저장소에서 객체를 로드할 때 호출
     *
     * @param inventoryId      저장된 InventoryId
     * @param itemName         인벤토리 이름
     * @param quantity         수량
     * @param locationId       위치 ID
     * @param brandName        브랜드 이름
     * @param purchaseLocation 구매 위치
     * @param lastPurchase     마지막 구매 일시
     * @return 새로운 Inventory 객체
     */
    public static Inventory withId(
            InventoryId inventoryId,
            String itemName,
            long quantity,
            me.mason.management.domain.model.Location.LocationId locationId,
            String brandName,
            String purchaseLocation,
            LocalDateTime lastPurchase,
            LocalDateTime lastUsedDate,
            LocalDateTime expiryDate
    ) {
        return defaultBuilder(
                inventoryId,
                itemName,
                Quantity.of(quantity),
                locationId,
                brandName,
                purchaseLocation,
                lastPurchase,
                lastUsedDate,
                expiryDate)
                .build();
    }

    /**
     * {@link InventoryId }가 존재하지 않는 경우 사용하는 Builder, 주로 새로운 객체를 생성할 때 호출
     *
     * @param itemName         인벤토리 이름
     * @param quantity         수량
     * @param locationId       위치 ID
     * @param brandName        브랜드 이름
     * @param purchaseLocation 구매 위치
     * @param lastPurchase     마지막 구매 일시
     * @return 새로운 Inventory 객체
     * @throws IllegalArgumentException quantity가 음수일 경우 발생
     */
    static InventoryBuilder withoutId(
            String itemName,
            long quantity,
            long locationId,
            String brandName,
            String purchaseLocation,
            LocalDateTime lastPurchase,
            LocalDateTime expiryDate
    ) {
        return defaultBuilder(
                null,
                itemName,
                Quantity.of(quantity),
                new me.mason.management.domain.model.Location.LocationId(locationId),
                brandName,
                purchaseLocation,
                lastPurchase,
                null,
                expiryDate
        );
    }
}