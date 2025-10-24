package com.akkda.eat.domain.store.repository;

import com.akkda.eat.domain.store.model.Store;
import com.akkda.eat.domain.store.value.StoreId;
import com.akkda.eat.domain.store.type.StoreStatus;
import com.akkda.eat.domain.store.type.StoreCategory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Repository
public interface StoreRepository extends JpaRepository<Store, StoreId> {

    List<Store> findByStatus(StoreStatus status);

    List<Store> findByCategory(StoreCategory category);

    List<Store> findByOwnerId(String ownerId);

    @Query("SELECT s FROM Store s WHERE s.status = 'ACTIVE' AND " +
           "6371 * acos(cos(radians(:latitude)) * cos(radians(s.storeInfo.latitude)) * " +
           "cos(radians(s.storeInfo.longitude) - radians(:longitude)) + " +
           "sin(radians(:latitude)) * sin(radians(s.storeInfo.latitude))) <= :radius")
    List<Store> findNearbyStores(@Param("latitude") BigDecimal latitude, 
                                @Param("longitude") BigDecimal longitude, 
                                @Param("radius") double radius);

    @Query("SELECT s FROM Store s WHERE s.status = 'ACTIVE' AND s.storeInfo.name LIKE %:name%")
    List<Store> findByNameContaining(@Param("name") String name);

    @Query("SELECT s FROM Store s WHERE s.status = 'ACTIVE' AND s.category = :category AND " +
           "6371 * acos(cos(radians(:latitude)) * cos(radians(s.storeInfo.latitude)) * " +
           "cos(radians(s.storeInfo.longitude) - radians(:longitude)) + " +
           "sin(radians(:latitude)) * sin(radians(s.storeInfo.latitude))) <= :radius")
    List<Store> findNearbyStoresByCategory(@Param("latitude") BigDecimal latitude, 
                                          @Param("longitude") BigDecimal longitude, 
                                          @Param("radius") double radius,
                                          @Param("category") StoreCategory category);

    Optional<Store> findByIdAndStatus(StoreId id, StoreStatus status);
}
