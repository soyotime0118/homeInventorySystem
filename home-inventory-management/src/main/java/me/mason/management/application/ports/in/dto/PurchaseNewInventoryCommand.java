package me.mason.management.application.ports.in.dto;

import java.time.LocalDate;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

@Schema(description = "신규재고구입 요청")
@Getter
@NoArgsConstructor
public class PurchaseNewInventoryCommand {
    @Schema(description = "상품명", example = "드라이버")
    @NotBlank(message = "상품명은 필수입니다")
    private String name;
    @Schema(description = "상품수량", example = "1")
    @Min(value = 1, message = "상품수량은 1 이상이어야 합니다")
    private int quantity;
    @Schema(description = "상품장소Id", example = "창고")
    private int locationId;

    private String purchaseLocation;

    private String brandName;

    @Schema(description = "유통기한 (yyyy-MM-dd)")
    private LocalDate expiryDate;

    @Schema(description = "최소 수량, 기본 1")
    @Min(value = 0, message = "최소 수량은 0 이상이어야 합니다")
    private Long minQuantity;

    public PurchaseNewInventoryCommand(
            String name,
            int quantity,
            int locationId) {
        this.name = name;
        this.quantity = quantity;
        this.locationId = locationId;
    }

}
