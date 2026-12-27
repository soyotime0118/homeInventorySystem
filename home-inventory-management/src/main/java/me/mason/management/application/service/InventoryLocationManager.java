package me.mason.management.application.service;

import me.mason.management.application.ports.in.UpdateInventoryLocationInput;
import me.mason.management.application.ports.out.LocationOutput;
import me.mason.management.application.ports.out.InventoryOutput;
import me.mason.management.domain.exception.LocationDoesNotExistException;
import me.mason.management.domain.exception.NotFindStockException;
import me.mason.management.domain.model.Inventory;
import me.mason.management.domain.model.Inventory.InventoryId;
import me.mason.management.domain.model.Location.LocationId;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class InventoryLocationManager implements UpdateInventoryLocationInput {

    private final InventoryOutput repository;

    private final LocationOutput locationOutput;

    @Autowired
    public InventoryLocationManager(InventoryOutput repository, LocationOutput locationOutput) {
        this.repository = repository;
        this.locationOutput = locationOutput;
    }

    @Override
    @Transactional
    public Inventory updateInventoryLocation(InventoryId inventoryId, LocationId locationId) {
        if (!locationOutput.existsById(locationId)) {
            throw new LocationDoesNotExistException();
        }
        Inventory inventory = repository.loadByInventoryId(inventoryId)
                .orElseThrow(() -> new NotFindStockException(inventoryId));
        inventory.changeLocation(locationId);
        return repository.save(inventory);
    }
}
