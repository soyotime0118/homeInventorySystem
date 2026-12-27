package me.mason.management.application.ports.out;

import me.mason.management.domain.model.Inventory;
import me.mason.management.domain.model.Inventory.InventoryId;
import me.mason.management.domain.model.Location.LocationId;

import java.util.List;
import java.util.Optional;

public interface InventoryOutput {

    Optional<Inventory> loadByInventoryId(InventoryId inventoryId);

    /**
     * 재고를 저장합니다. ID 가 없으면 추가하고, 있으면 갱신합니다.
     *
     * @param inventory 저장할 재고
     * @return 저장된 재고
     */
    Inventory save(Inventory inventory);

    /**
     * 주어진 인벤토리 ID를 사용하여 해당 인벤토리를 삭제합니다.
     *
     * @param inventoryId 삭제할 인벤토리의 고유 ID
     */
    void deleteInventory(InventoryId inventoryId);

    /**
     * 주어진 인벤토리 ID를 사용하여 해당 인벤토리가 존재하는지 확인합니다.
     *
     * @param inventoryId 확인할 인벤토리의 고유 ID
     * @return 인벤토리가 존재하면 true, 그렇지 않으면 false
     */
    boolean existsById(InventoryId inventoryId);

    // Query and specific operations
    List<Inventory> loadByContainingInventoryName(String inventoryName);

    List<Inventory> loadByLocationId(LocationId locationId);

    List<Inventory> findAll();
}
