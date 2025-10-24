package com.akkda.eat.domain.store.repository;

import com.akkda.eat.domain.store.value.StoreOperatingHours;
import com.akkda.eat.domain.store.type.DayOfWeek;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface StoreOperatingHoursRepository extends JpaRepository<StoreOperatingHours, Long> {

    List<StoreOperatingHours> findByStoreId(String storeId);

    @Query("SELECT soh FROM StoreOperatingHours soh WHERE soh.storeId = :storeId AND soh.dayOfWeek = :dayOfWeek")
    Optional<StoreOperatingHours> findByStoreIdAndDayOfWeek(@Param("storeId") String storeId, 
                                                           @Param("dayOfWeek") DayOfWeek dayOfWeek);

    @Query("SELECT soh FROM StoreOperatingHours soh WHERE soh.storeId = :storeId ORDER BY soh.dayOfWeek")
    List<StoreOperatingHours> findByStoreIdOrderByDayOfWeek(@Param("storeId") String storeId);
}
