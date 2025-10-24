package com.akkda.eat.domain.food.repository;

import com.akkda.eat.domain.food.model.FoodItem;
import com.akkda.eat.domain.food.value.FoodItemId;
import com.akkda.eat.domain.food.type.FoodType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface FoodItemRepository extends JpaRepository<FoodItem, FoodItemId> {

    List<FoodItem> findByFoodPackageId(String foodPackageId);

    List<FoodItem> findByType(FoodType type);
}
