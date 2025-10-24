package com.akkda.eat.application.service;

import com.akkda.eat.application.command.FoodPackageCreateCommand;
import com.akkda.eat.application.command.FoodPackageUpdateCommand;
import com.akkda.eat.domain.food.model.FoodPackage;
import com.akkda.eat.domain.food.value.FoodPackageId;
import com.akkda.eat.domain.food.value.FoodPackageInfo;
import com.akkda.eat.domain.food.repository.FoodPackageRepository;
import com.akkda.eat.domain.food.type.FoodCategory;
import com.akkda.eat.domain.store.model.Store;
import com.akkda.eat.domain.event.EventRouter;
import com.akkda.eat.exception.BusinessException;
import com.akkda.eat.exception.ErrorCode;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class FoodPackageService {

    private final FoodPackageRepository foodPackageRepository;
    private final StoreService storeService;
    private final EventRouter eventRouter;

    @CacheEvict(value = {"foodPackages", "availableFoodPackages"}, allEntries = true)
    public FoodPackage createFoodPackage(FoodPackageCreateCommand command) {
        // Command는 이미 Controller에서 검증됨
        Store store = storeService.getStoreById(command.getStoreId());
        
        FoodPackageId foodPackageId = FoodPackageId.generate();
        FoodPackageInfo foodPackageInfo = FoodPackageInfo.of(
                command.getName(), 
                command.getDescription(), 
                command.getOriginalPrice(), 
                command.getDiscountPrice(), 
                command.getImageUrl(), 
                command.getPickupStartTime(), 
                command.getPickupEndTime()
        );
        
        FoodPackage foodPackage = new FoodPackage(
                foodPackageId, 
                foodPackageInfo, 
                store.getId().getValue(), 
                command.getQuantity(), 
                command.getCategory()
        );

        store.addFoodPackage(foodPackage);
        
        FoodPackage savedPackage = foodPackageRepository.save(foodPackage);
        
        // 애그리게이트에서 발행된 이벤트들을 처리
        eventRouter.routeEvents(savedPackage.getDomainEvents());
        savedPackage.clearDomainEvents();
        
        return savedPackage;
    }

    @CacheEvict(value = {"foodPackages", "availableFoodPackages"}, key = "#command.packageId")
    public FoodPackage updateFoodPackage(FoodPackageUpdateCommand command) {
        // 비즈니스 규칙 검증
        command.validate();
        
        FoodPackage foodPackage = getFoodPackageById(command.getPackageId());
        foodPackage.updatePackage(
                command.getName(), 
                command.getDescription(), 
                command.getOriginalPrice(), 
                command.getDiscountPrice(), 
                command.getQuantity(), 
                command.getImageUrl(), 
                command.getCategory(), 
                command.getPickupStartTime(), 
                command.getPickupEndTime()
        );
        
        return foodPackageRepository.save(foodPackage);
    }


    @Transactional(readOnly = true)
    @Cacheable(value = "foodPackages", key = "#id")
    public FoodPackage getFoodPackageById(String id) {
        return foodPackageRepository.findById(FoodPackageId.of(id))
                .orElseThrow(() -> BusinessException.of(ErrorCode.FOOD_PACKAGE_NOT_FOUND));
    }

    @Transactional(readOnly = true)
    @Cacheable(value = "foodPackages", key = "'store_' + #storeId")
    public List<FoodPackage> getFoodPackagesByStore(String storeId) {
        return foodPackageRepository.findByStoreId(storeId);
    }

    @Transactional(readOnly = true)
    @Cacheable(value = "availableFoodPackages", key = "'store_' + #storeId")
    public List<FoodPackage> getAvailableFoodPackagesByStore(String storeId) {
        return foodPackageRepository.findAvailableByStoreId(storeId);
    }

    @Transactional(readOnly = true)
    @Cacheable(value = "availableFoodPackages", key = "'pickup_' + T(java.time.LocalDateTime).now().toLocalDate()")
    public List<FoodPackage> getAvailableFoodPackagesForPickup() {
        return foodPackageRepository.findAvailableForPickup(LocalDateTime.now());
    }

    @Transactional(readOnly = true)
    @Cacheable(value = "availableFoodPackages", key = "'nearby_' + #latitude + '_' + #longitude + '_' + #radius")
    public List<FoodPackage> findNearbyAvailablePackages(BigDecimal latitude, BigDecimal longitude, double radius) {
        return foodPackageRepository.findNearbyAvailablePackages(latitude, longitude, radius);
    }

    @Transactional(readOnly = true)
    @Cacheable(value = "availableFoodPackages", key = "'nearby_category_' + #latitude + '_' + #longitude + '_' + #radius + '_' + #category")
    public List<FoodPackage> findNearbyAvailablePackagesByCategory(BigDecimal latitude, BigDecimal longitude, 
                                                                   double radius, FoodCategory category) {
        return foodPackageRepository.findNearbyAvailablePackagesByCategory(latitude, longitude, radius, category);
    }

    @Transactional(readOnly = true)
    @Cacheable(value = "availableFoodPackages", key = "'maxPrice_' + #maxPrice")
    public List<FoodPackage> getAvailableFoodPackagesByMaxPrice(BigDecimal maxPrice) {
        return foodPackageRepository.findAvailableByMaxPrice(maxPrice);
    }

    // 페이징 메서드 추가
    @Transactional(readOnly = true)
    @Cacheable(value = "foodPackages", key = "'store_' + #storeId + '_page_' + #pageable.pageNumber + '_' + #pageable.pageSize")
    public Page<FoodPackage> getFoodPackagesByStore(String storeId, Pageable pageable) {
        return foodPackageRepository.findByStoreId(storeId, pageable);
    }

    @Transactional(readOnly = true)
    @Cacheable(value = "availableFoodPackages", key = "'store_' + #storeId + '_page_' + #pageable.pageNumber + '_' + #pageable.pageSize")
    public Page<FoodPackage> getAvailableFoodPackagesByStore(String storeId, Pageable pageable) {
        return foodPackageRepository.findAvailableByStoreId(storeId, pageable);
    }

    @Transactional(readOnly = true)
    @Cacheable(value = "availableFoodPackages", key = "'pickup_page_' + T(java.time.LocalDateTime).now().toLocalDate() + '_' + #pageable.pageNumber + '_' + #pageable.pageSize")
    public Page<FoodPackage> getAvailableFoodPackagesForPickup(Pageable pageable) {
        return foodPackageRepository.findAvailableForPickup(LocalDateTime.now(), pageable);
    }

    @Transactional(readOnly = true)
    @Cacheable(value = "availableFoodPackages", key = "'maxPrice_page_' + #maxPrice + '_' + #pageable.pageNumber + '_' + #pageable.pageSize")
    public Page<FoodPackage> getAvailableFoodPackagesByMaxPrice(BigDecimal maxPrice, Pageable pageable) {
        return foodPackageRepository.findAvailableByMaxPrice(maxPrice, pageable);
    }


    @CacheEvict(value = {"foodPackages", "availableFoodPackages"}, key = "#packageId")
    public void reserveFoodPackage(String packageId, Integer quantity) {
        FoodPackage foodPackage = getFoodPackageById(packageId);
        
        if (!foodPackage.isAvailable()) {
            throw new IllegalArgumentException("Food package is not available");
        }
        
        if (!foodPackage.isPickupTimeValid()) {
            throw new IllegalArgumentException("Pickup time is not valid");
        }
        
        foodPackage.reserve(quantity);
        foodPackageRepository.save(foodPackage);
        
        // 애그리게이트에서 발행된 이벤트들을 처리
        eventRouter.routeEvents(foodPackage.getDomainEvents());
        foodPackage.clearDomainEvents();
    }

    @CacheEvict(value = {"foodPackages", "availableFoodPackages"}, key = "#packageId")
    public void cancelFoodPackageReservation(String packageId, Integer quantity) {
        FoodPackage foodPackage = getFoodPackageById(packageId);
        foodPackage.cancelReservation(quantity);
        foodPackageRepository.save(foodPackage);
    }

    @CacheEvict(value = {"foodPackages", "availableFoodPackages"}, key = "#packageId")
    public void markFoodPackageAsSoldOut(String packageId) {
        FoodPackage foodPackage = getFoodPackageById(packageId);
        foodPackage.markAsSoldOut();
        foodPackageRepository.save(foodPackage);
    }

    @CacheEvict(value = {"foodPackages", "availableFoodPackages"}, key = "#packageId")
    public void markFoodPackageAsExpired(String packageId) {
        FoodPackage foodPackage = getFoodPackageById(packageId);
        foodPackage.markAsExpired();
        foodPackageRepository.save(foodPackage);
        
        // 애그리게이트에서 발행된 이벤트들을 처리
        eventRouter.routeEvents(foodPackage.getDomainEvents());
        foodPackage.clearDomainEvents();
    }
}
