package com.akkda.eat.domain.food.repository;

import com.akkda.eat.domain.food.model.FoodPackage;
import com.akkda.eat.domain.food.value.FoodPackageId;
import com.akkda.eat.domain.food.type.FoodCategory;
import com.akkda.eat.domain.food.type.PackageStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface FoodPackageRepository extends JpaRepository<FoodPackage, FoodPackageId> {

    // 기존 List 반환 메서드들
    List<FoodPackage> findByStoreId(String storeId);

    List<FoodPackage> findByStatus(PackageStatus status);

    List<FoodPackage> findByCategory(FoodCategory category);

    @Query("SELECT fp FROM FoodPackage fp WHERE fp.storeId = :storeId AND fp.status = 'AVAILABLE'")
    List<FoodPackage> findAvailableByStoreId(@Param("storeId") String storeId);

    @Query("SELECT fp FROM FoodPackage fp WHERE fp.status = 'AVAILABLE' AND " +
           "fp.foodPackageInfo.pickupStartTime <= :now AND fp.foodPackageInfo.pickupEndTime >= :now")
    List<FoodPackage> findAvailableForPickup(@Param("now") LocalDateTime now);

    @Query("SELECT fp FROM FoodPackage fp WHERE fp.storeId = :storeId AND fp.status = 'AVAILABLE' AND " +
           "fp.foodPackageInfo.pickupStartTime <= :now AND fp.foodPackageInfo.pickupEndTime >= :now")
    List<FoodPackage> findAvailableForPickupByStore(@Param("storeId") String storeId, @Param("now") LocalDateTime now);

    @Query(value = "SELECT fp.* FROM food_packages fp " +
           "JOIN stores s ON fp.store_id = s.store_id " +
           "WHERE fp.status = 'AVAILABLE' AND " +
           "6371 * acos(cos(radians(:latitude)) * cos(radians(s.latitude)) * " +
           "cos(radians(s.longitude) - radians(:longitude)) + " +
           "sin(radians(:latitude)) * sin(radians(s.latitude))) <= :radius", 
           nativeQuery = true)
    List<FoodPackage> findNearbyAvailablePackages(@Param("latitude") BigDecimal latitude, 
                                                  @Param("longitude") BigDecimal longitude, 
                                                  @Param("radius") double radius);

    @Query("SELECT fp FROM FoodPackage fp WHERE fp.status = 'AVAILABLE' AND fp.foodPackageInfo.discountPrice <= :maxPrice")
    List<FoodPackage> findAvailableByMaxPrice(@Param("maxPrice") BigDecimal maxPrice);

    // 페이징 메서드 추가
    Page<FoodPackage> findByStoreId(String storeId, Pageable pageable);
    
    Page<FoodPackage> findByStatus(PackageStatus status, Pageable pageable);
    
    Page<FoodPackage> findByCategory(FoodCategory category, Pageable pageable);

    @Query("SELECT fp FROM FoodPackage fp WHERE fp.storeId = :storeId AND fp.status = 'AVAILABLE'")
    Page<FoodPackage> findAvailableByStoreId(@Param("storeId") String storeId, Pageable pageable);

    @Query("SELECT fp FROM FoodPackage fp WHERE fp.status = 'AVAILABLE' AND " +
           "fp.foodPackageInfo.pickupStartTime <= :now AND fp.foodPackageInfo.pickupEndTime >= :now")
    Page<FoodPackage> findAvailableForPickup(@Param("now") LocalDateTime now, Pageable pageable);

    @Query("SELECT fp FROM FoodPackage fp WHERE fp.status = 'AVAILABLE' AND fp.foodPackageInfo.discountPrice <= :maxPrice")
    Page<FoodPackage> findAvailableByMaxPrice(@Param("maxPrice") BigDecimal maxPrice, Pageable pageable);

    @Query(value = "SELECT fp.* FROM food_packages fp " +
           "JOIN stores s ON fp.store_id = s.store_id " +
           "WHERE fp.status = 'AVAILABLE' AND fp.category = :category AND " +
           "6371 * acos(cos(radians(:latitude)) * cos(radians(s.latitude)) * " +
           "cos(radians(s.longitude) - radians(:longitude)) + " +
           "sin(radians(:latitude)) * sin(radians(s.latitude))) <= :radius", 
           nativeQuery = true)
    List<FoodPackage> findNearbyAvailablePackagesByCategory(@Param("latitude") BigDecimal latitude, 
                                                            @Param("longitude") BigDecimal longitude, 
                                                            @Param("radius") double radius,
                                                            @Param("category") FoodCategory category);

    Optional<FoodPackage> findByIdAndStatus(FoodPackageId id, PackageStatus status);
}
