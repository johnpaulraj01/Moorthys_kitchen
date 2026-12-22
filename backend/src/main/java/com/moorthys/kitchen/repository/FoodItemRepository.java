
package com.moorthys.kitchen.repository;

import com.moorthys.kitchen.entity.FoodItem;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface FoodItemRepository extends JpaRepository<FoodItem, Long> {
    List<FoodItem> findAllByOrderByIdAsc();
}
