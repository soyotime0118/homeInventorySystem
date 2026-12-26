package me.mason.management.application.ports.in.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;

import java.time.LocalDate;

@Schema(description = "재고 수정을 위한 필수 정보")
public record UpdateInventoryCommand(
        long inventoryId,
        String itemName,
        Long locationId,
        String brand,
        String purchaseLocation,
        @Schema(description = "구매일 (yyyy-MM-dd)") LocalDate purchaseDate,
        @Schema(description = "유통기한 (yyyy-MM-dd)") LocalDate expiryDate,
        @Schema(description = "최소 수량") Long minQuantity
) {
    @Builder
    public UpdateInventoryCommand {
    }

    public boolean hasItemName() {
        return itemName != null && !itemName.trim().isEmpty();
    }

    public boolean hasLocationId() {
        return locationId != null;
    }

    public boolean hasBrand() {
        return brand != null && !brand.trim().isEmpty();
    }

    public boolean hasPurchaseLocation() {
        return purchaseLocation != null && !purchaseLocation.trim().isEmpty();
    }

    public boolean hasPurchaseDate() {
        return purchaseDate != null;
    }

    public boolean hasExpiryDate() {
        return expiryDate != null;
    }
} 