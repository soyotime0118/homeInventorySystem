package me.mason.management.application.service;

import java.time.LocalDate;
import lombok.extern.slf4j.Slf4j;
import me.mason.management.application.ports.in.dto.PurchaseNewInventoryCommand;
import me.mason.management.domain.exception.NotFindStockException;
import me.mason.management.domain.model.Inventory;
import me.mason.management.domain.model.Inventory.InventoryId;
import me.mason.management.application.ports.in.PurchaseInventoryInput;
import me.mason.management.application.ports.out.LocationOutput;
import me.mason.management.application.ports.out.ModifyInventoryStateOutput;
import me.mason.management.domain.exception.LocationDoesNotExistException;
import me.mason.management.domain.model.Inventory.Quantity;
import me.mason.management.domain.model.Location.LocationId;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


@Slf4j
@Service
public class InventoryPurchaser implements PurchaseInventoryInput {

    private final ModifyInventoryStateOutput inventoryPersistentRepository;

    private final LocationOutput locationOutput;

    @Autowired
    public InventoryPurchaser(ModifyInventoryStateOutput inventoryPersistentRepository, LocationOutput locationOutput) {
        this.inventoryPersistentRepository = inventoryPersistentRepository;
        this.locationOutput = locationOutput;
    }

    @Override
    @Transactional
    public Inventory purchaseInventory(InventoryId inventoryId, Quantity quantity) {
        return purchaseInventory(inventoryId, quantity, null);
    }

    @Override
    @Transactional
    public Inventory purchaseInventory(InventoryId inventoryId, Quantity quantity, LocalDate expiryDate) {
        Inventory inventory = inventoryPersistentRepository.loadByInventoryId(inventoryId)
                .orElseThrow(() -> new NotFindStockException(inventoryId));
        log.info("InventoryId {} is purchase, quantity : {}", inventoryId, quantity);
        inventory.plusStock(quantity);
        inventory.changeExpiryDate(expiryDate);
        return inventoryPersistentRepository.updateInventory(inventory);
    }

    @Override
    @Transactional
    public Inventory purchaseNewInventory(PurchaseNewInventoryCommand command) {
        LocationId locationId = new LocationId((long) command.getLocationId());
        if (!locationOutput.existsById(locationId)) {
            throw new LocationDoesNotExistException();
        }
        Inventory newInventory = Inventory.builder()
                .itemName(command.getName())
                .quantity(Inventory.Quantity.of(command.getQuantity()))
                .locationId(locationId)
                .brand(command.getBrandName())
                .purchaseLocation(command.getPurchaseLocation())
                .lastPurchase(java.time.LocalDateTime.now())
                .expiryDate(Inventory.newExpiryDate(command.getExpiryDate()))
                .minQuantity(command.getMinQuantity())
                .build();
        return inventoryPersistentRepository.addInventory(newInventory);
    }

}
