package com.akkda.eat.domain.user.repository;

import com.akkda.eat.domain.user.value.UserAddress;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserAddressRepository extends JpaRepository<UserAddress, Long> {

    List<UserAddress> findByUserId(String userId);

    @Query("SELECT ua FROM UserAddress ua WHERE ua.userId = :userId AND ua.isDefault = true")
    Optional<UserAddress> findDefaultAddressByUserId(@Param("userId") String userId);

    @Query("SELECT ua FROM UserAddress ua WHERE ua.userId = :userId ORDER BY ua.isDefault DESC, ua.createdAt DESC")
    List<UserAddress> findByUserIdOrderByDefaultAndCreatedAt(@Param("userId") String userId);
}
