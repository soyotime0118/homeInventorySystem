package me.mason.management.infrastructure.adapter.out.persistent.repository;

import me.mason.management.infrastructure.adapter.out.persistent.entity.InventoryEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface InventoryJpaRepository extends JpaRepository<InventoryEntity, Long> {
    // 이름으로 아이템을 검색하기 (부분 일치 검색)
    List<InventoryEntity> findByItemNameContaining(String name);

    // 보관 위치로 검색
    List<InventoryEntity> findByLocationId(Long locationId);

    Optional<InventoryEntity> findById(Long id);

//    List<InventoryEntity> findByCategory(Category category);
//
//    List<InventoryEntity> findByStorageLocation(StorageLocation location);

//    void delete(Long id);
}
