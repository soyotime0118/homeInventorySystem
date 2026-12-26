package me.mason.management.infrastructure.adapter.in.web.controller;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.RequestParam;
import java.time.LocalDate;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import me.mason.management.application.ports.in.PurchaseInventoryInput;
import me.mason.management.application.ports.in.SearchInventoryInput;
import me.mason.management.application.ports.in.UpdateInventoryLocationInput;
import me.mason.management.application.ports.in.UseInventoryInput;
import me.mason.management.application.ports.in.dto.RegisterInventoryCommand;
import me.mason.management.application.ports.in.dto.UpdateInventoryCommand;
import me.mason.management.domain.model.Inventory;
import me.mason.management.domain.model.Inventory.InventoryId;
import me.mason.management.domain.model.Inventory.Quantity;
import me.mason.management.domain.model.Location.LocationId;
import me.mason.management.domain.service.InventoryManager;
import me.mason.management.application.ports.in.dto.PurchaseNewInventoryCommand;
import me.mason.management.infrastructure.adapter.in.web.response.InventoryResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import javax.validation.constraints.Min;


@Validated
@RequestMapping("inventory")
@RestController
public class InventoryRestController {

    private final UseInventoryInput useInventoryInput;

    private final PurchaseInventoryInput purchaseInventoryInput;

    private final UpdateInventoryLocationInput updateInventoryLocationInput;

    private final InventoryManager inventoryManager;

    @Autowired
    public InventoryRestController(
            UseInventoryInput useInventoryInput,
            PurchaseInventoryInput purchaseInventoryInput,
            UpdateInventoryLocationInput updateInventoryLocationInput,
            InventoryManager inventoryManager) {
        this.useInventoryInput = useInventoryInput;
        this.purchaseInventoryInput = purchaseInventoryInput;
        this.updateInventoryLocationInput = updateInventoryLocationInput;
        this.inventoryManager = inventoryManager;
    }


    @Operation(summary = "재고사용", description = "존재하는 재고를 사용처리 한다")
    @PatchMapping("/use/{inventoryId}/{quantity}")
    public long useInventory(
            @Parameter(description = "사용하려는 재고ID") @PathVariable Long inventoryId,
            @Parameter(description = "사용수량") @PathVariable @Min(1) Integer quantity) {
        return useInventoryInput.usingInventory(InventoryId.of(inventoryId), Quantity.of(quantity));
    }

    @Operation(summary = "기존 재고구입", description = "존재하는 재고를 구입")
    @PutMapping("/purchase/{inventoryId}/{quantity}")
    public ResponseEntity<InventoryResponse> purchaseInventory(
            @Parameter(description = "구입할 재고 ID", required = true)
            @PathVariable("inventoryId") Long inventoryId,
            @Parameter(description = "구입할 수량", required = true)
            @PathVariable @Min(1) Integer quantity,
            @Parameter(description = "새 유통기한 (yyyy-MM-dd)")
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate expiryDate) {
        Inventory inventory = purchaseInventoryInput.purchaseInventory(InventoryId.of(inventoryId), Quantity.of(quantity), expiryDate);
        return ResponseEntity.ok(InventoryResponse.from(inventory));
    }

    @Operation(summary = "신규 재고구입")
    @PostMapping("/purchase")
    public ResponseEntity<InventoryResponse> purchaseInventory(@Valid @RequestBody PurchaseNewInventoryCommand command) {
        Inventory inventory = purchaseInventoryInput.purchaseNewInventory(command);
        return ResponseEntity.ok(InventoryResponse.from(inventory));
    }

    @Operation(
            summary = "신규 재고 등록",
            description = "새로운 재고 정보를 등록합니다.",
            responses = {
                    @ApiResponse(
                            responseCode = "200",
                            description = "등록된 재고 정보 반환",
                            content = @Content(
                                    mediaType = "application/json",
                                    schema = @Schema(implementation = InventoryResponse.class)
                            )
                    ),
                    @ApiResponse(
                            responseCode = "400",
                            description = "잘못된 요청 파라미터"
                    ),
                    @ApiResponse(
                            responseCode = "500",
                            description = "서버 에러"
                    )
            }
    )
    @PostMapping("/register")
    public InventoryResponse registerInventory(@Parameter @RequestBody RegisterInventoryCommand command) {
        return InventoryResponse.from(inventoryManager.registerInventory(command));
    }

    @PutMapping("/update")
    public InventoryResponse updateInventory(@Parameter @RequestBody UpdateInventoryCommand command) {
        return InventoryResponse.from(inventoryManager.updateInventory(command));
    }

    @Operation(summary = "재고 보관 위치 변경")
    @PutMapping("/{inventoryId}/location/{locationId}")
    public InventoryResponse updateInventoryLocation(
            @PathVariable Long inventoryId,
            @PathVariable Long locationId) {
        return InventoryResponse.from(updateInventoryLocationInput.updateInventoryLocation(InventoryId.of(inventoryId), new LocationId(locationId)));
    }

    @DeleteMapping("/{inventoryId}")
    public ResponseEntity<String> deleteInventory(@PathVariable Long inventoryId) {
        inventoryManager.deleteInventory(InventoryId.of(inventoryId));
        return ResponseEntity.ok().build();
    }
}
