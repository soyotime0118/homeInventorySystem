package me.mason.fake;

import me.mason.management.application.ports.out.InventoryOutput;
import me.mason.management.domain.model.Inventory;
import me.mason.management.domain.model.Inventory.InventoryId;
import me.mason.management.domain.model.Location.LocationId;

import java.util.*;
import java.util.stream.Collectors;

public class FakeInventoryRepository implements InventoryOutput {

    private Map<InventoryId, Inventory> idInventoryMap = new HashMap<>();

    public FakeInventoryRepository() {
    }

    public FakeInventoryRepository(Map<InventoryId, Inventory> idInventoryMap) {
        this.idInventoryMap = idInventoryMap;
    }

    @Override
    public Optional<Inventory> loadByInventoryId(InventoryId inventoryId) {
        return Optional.ofNullable(idInventoryMap.get(inventoryId));
    }

    @Override
    public Inventory save(Inventory inventory) {
        Inventory saved = inventory.getInventoryId() != null
                ? inventory
                : inventory.toBuilder().inventoryId(nextId()).build();
        idInventoryMap.put(saved.getInventoryId(), saved);
        return saved;
    }

    private InventoryId nextId() {
        long max = idInventoryMap.keySet().stream()
                .mapToLong(InventoryId::getValue)
                .max()
                .orElse(0L);
        return InventoryId.of(max + 1);
    }

    @Override
    public void deleteInventory(InventoryId inventoryId) {
        idInventoryMap.remove(inventoryId);
    }

    @Override
    public boolean existsById(InventoryId inventoryId) {
        return idInventoryMap.containsKey(inventoryId);
    }

    @Override
    public List<Inventory> loadByContainingInventoryName(String inventoryName) {
        return idInventoryMap.values().stream()
                .filter(inv -> inv.getItemName() != null && inv.getItemName().contains(inventoryName))
                .collect(Collectors.toList());
    }

    @Override
    public List<Inventory> loadByLocationId(LocationId locationId) {
        return idInventoryMap.values().stream()
                .filter(inv -> Objects.equals(inv.getLocationId(), locationId))
                .collect(Collectors.toList());
    }

    @Override
    public List<Inventory> findAll() {
        return new ArrayList<>(idInventoryMap.values());
    }
}
