package me.mason.management.application.ports.in.dto;

import java.time.LocalDate;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import me.mason.management.domain.model.Inventory.Quantity;

@Schema(description = "신규 재고 등록을 위한 필수 정보")
public record RegisterInventoryCommand(
        String itemName,
        int quantity,
        int locationId,
        String brand,
        String purchaseLocation,
        @Schema(description = "유통기한 (yyyy-MM-dd)") LocalDate expiryDate,
        @Schema(description = "최소 수량, 기본 1") Long minQuantity
) {
    @Builder
    public RegisterInventoryCommand {
        validateQuantity(quantity);
        validateItemName(itemName);
        if (minQuantity != null) {
            Quantity.of(minQuantity);
        }

    }

    private void validateQuantity(int quantity) {
        Quantity.of(quantity);
    }

    private void validateItemName(String itemName) {
        if (itemName == null || itemName.trim().isEmpty()) {
            throw new IllegalArgumentException("물품명은 필수입니다");
        }
    }
} 