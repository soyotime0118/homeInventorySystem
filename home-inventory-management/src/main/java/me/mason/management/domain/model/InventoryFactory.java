package me.mason.management.domain.model;

import me.mason.management.domain.model.Inventory.InventoryId;
import me.mason.management.domain.model.Inventory.Quantity;
import me.mason.management.domain.model.Location.LocationId;

import java.time.LocalDate;
import java.time.LocalDateTime;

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

    /**
     * 저장된 재고를 복원합니다. 이미 저장된 값이므로 유통기한이 지났는지 검사하지 않습니다.
     *
     * @param inventoryId      저장된 InventoryId
     * @param itemName         물품명
     * @param quantity         수량
     * @param locationId       위치 ID
     * @param brand            브랜드 이름
     * @param purchaseLocation 구매 위치
     * @param lastPurchase     마지막 구매 일시
     * @param lastUsedDate     마지막 사용 일시
     * @param expiryDate       유통기한
     * @param minQuantity      최소 수량, null 이면 기본값
     * @return 복원한 Inventory 객체
     */
    public static Inventory restore(
            InventoryId inventoryId,
            String itemName,
            long quantity,
            LocationId locationId,
            String brand,
            String purchaseLocation,
            LocalDateTime lastPurchase,
            LocalDateTime lastUsedDate,
            LocalDateTime expiryDate,
            Long minQuantity
    ) {
        return Inventory.builder()
                .inventoryId(inventoryId)
                .itemName(itemName)
                .quantity(Quantity.of(quantity))
                .locationId(locationId)
                .brand(brand)
                .purchaseLocation(purchaseLocation)
                .lastPurchase(lastPurchase)
                .lastUsedDate(lastUsedDate)
                .expiryDate(expiryDate)
                .minQuantity(minQuantity)
                .build();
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
        return Inventory.builder()
                .itemName(itemName)
                .quantity(Quantity.of(quantity))
                .locationId(new LocationId(locationId))
                .brand(brand)
                .purchaseLocation(purchaseLocation)
                .lastPurchase(lastPurchase)
                .expiryDate(Inventory.newExpiryDate(expiryDate))
                .minQuantity(minQuantity)
                .build();
    }
}
