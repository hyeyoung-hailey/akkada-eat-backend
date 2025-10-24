package com.akkda.eat.application.service;

import com.akkda.eat.domain.store.model.Store;
import com.akkda.eat.domain.store.value.StoreId;
import com.akkda.eat.domain.store.value.StoreInfo;
import com.akkda.eat.domain.store.repository.StoreRepository;
import com.akkda.eat.domain.store.type.StoreStatus;
import com.akkda.eat.domain.store.type.StoreCategory;
import com.akkda.eat.domain.user.model.User;
import com.akkda.eat.domain.event.EventRouter;
import com.akkda.eat.exception.BusinessException;
import com.akkda.eat.exception.ErrorCode;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class StoreService {

    private final StoreRepository storeRepository;
    private final UserService userService;
    private final EventRouter eventRouter;

    public Store registerStore(String name, String description, String address, String zipCode,
                              BigDecimal latitude, BigDecimal longitude, String phoneNumber,
                              String imageUrl, StoreCategory category, String ownerId) {
        User owner = userService.getUserById(ownerId);
        
        StoreId storeId = StoreId.generate();
        StoreInfo storeInfo = StoreInfo.of(name, description, address, zipCode, 
                latitude, longitude, phoneNumber, imageUrl);
        
        Store store = new Store(storeId, storeInfo, category, owner);

        Store savedStore = storeRepository.save(store);
        
        // 애그리게이트에서 발행된 이벤트들을 처리
        eventRouter.routeEvents(savedStore.getDomainEvents());
        savedStore.clearDomainEvents();

        return savedStore;
    }

    @Transactional(readOnly = true)
    public Store getStoreById(String id) {
        return storeRepository.findById(StoreId.of(id))
                .orElseThrow(() -> BusinessException.of(ErrorCode.STORE_NOT_FOUND));
    }

    @Transactional(readOnly = true)
    public List<Store> getAllActiveStores() {
        return storeRepository.findByStatus(StoreStatus.ACTIVE);
    }

    @Transactional(readOnly = true)
    public List<Store> getStoresByCategory(StoreCategory category) {
        return storeRepository.findByCategory(category);
    }

    @Transactional(readOnly = true)
    public List<Store> getStoresByOwner(String ownerId) {
        return storeRepository.findByOwnerId(ownerId);
    }

    @Transactional(readOnly = true)
    public List<Store> findNearbyStores(BigDecimal latitude, BigDecimal longitude, double radius) {
        return storeRepository.findNearbyStores(latitude, longitude, radius);
    }

    @Transactional(readOnly = true)
    public List<Store> searchStoresByName(String name) {
        return storeRepository.findByNameContaining(name);
    }

    public Store updateStore(String storeId, String name, String description, String address, String zipCode,
                            BigDecimal latitude, BigDecimal longitude, String phoneNumber, String imageUrl) {
        Store store = getStoreById(storeId);
        store.updateStore(name, description, address, zipCode, latitude, longitude, phoneNumber, imageUrl);
        return storeRepository.save(store);
    }

    public void activateStore(String storeId) {
        Store store = getStoreById(storeId);
        store.activate();
        storeRepository.save(store);
    }

    public void deactivateStore(String storeId) {
        Store store = getStoreById(storeId);
        store.deactivate();
        storeRepository.save(store);
    }

    public void suspendStore(String storeId) {
        Store store = getStoreById(storeId);
        store.suspend();
        storeRepository.save(store);
    }
}
