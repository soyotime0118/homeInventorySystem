package me.mason.management.infrastructure.adapter.in.web.response;

import java.time.LocalDateTime;
import io.swagger.v3.oas.annotations.media.Schema;
import me.mason.management.domain.model.Inventory;

@Schema
public record InventoryResponse(
        String inventoryId,
        String itemName,
        long quantity,
        Long locationId,
        String brand,
        String purchaseLocation,
        String lastPurchase,
        String lastUsedDate,
        String expiryDate,
        long minQuantity
) {
    public static InventoryResponse from(Inventory inventory) {
        return new InventoryResponse(
                inventory.getInventoryId().getValue().toString(),
                inventory.getItemName(),
                inventory.getQuantity().asLong(),
                inventory.getLocationId() != null ? inventory.getLocationId().value() : null,
                inventory.getBrand(),
                inventory.getPurchaseLocation(),
                date(inventory.getLastPurchase()),
                date(inventory.getLastUsedDate()),
                date(inventory.getExpiryDate()),
                inventory.getMinQuantity()
        );
    }

    private static String date(LocalDateTime value) {
        return value != null ? value.toLocalDate().toString() : null;
    }
}
