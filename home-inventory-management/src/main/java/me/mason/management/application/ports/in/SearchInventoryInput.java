package me.mason.management.application.ports.in;

import me.mason.management.domain.model.Inventory.InventoryId;
import me.mason.management.domain.model.Inventory;
import me.mason.management.domain.model.Location.LocationId;

import java.util.List;

public interface SearchInventoryInput {
    List<Inventory> loadByContainingInventoryName(String keyword);

    List<Inventory> loadByLocationId(LocationId locationId);

    List<Inventory> findAll();

    /** 최소 수량보다 적은 재고 */
    List<Inventory> findLowStock();

    /** days 일 안에 만료되거나 이미 만료된 재고, 유통기한이 빠른 순 */
    List<Inventory> findExpiring(int days);

    Inventory findById(InventoryId inventoryId);
}
