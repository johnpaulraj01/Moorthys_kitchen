
package com.moorthys.kitchen.service;

import com.moorthys.kitchen.entity.FoodItem;
import com.moorthys.kitchen.repository.FoodItemRepository;
import org.springframework.stereotype.Service;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class FoodItemService {

    private final FoodItemRepository foodItemRepository;

    public FoodItem saveFoodItem(FoodItem foodItem) {
        validateFoodItem(foodItem);

        if (foodItem.getAvailable() == null) {
            foodItem.setAvailable(true);
        }
        if (foodItem.getHealthy() == null) {
            foodItem.setHealthy(false);
        }

        return foodItemRepository.save(foodItem);
    }

    public void deleteFoodItem(Long id) {

        FoodItem foodItem = foodItemRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Food item not found"));

        foodItemRepository.delete(foodItem);
    }




    public FoodItem updateFoodItem(Long id, FoodItem updatedFoodItem) {

        FoodItem existingFoodItem = foodItemRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Food item not found"));

        validateFoodItem(updatedFoodItem);

        existingFoodItem.setName(updatedFoodItem.getName());
        existingFoodItem.setPrice(updatedFoodItem.getPrice());
        existingFoodItem.setCategory(updatedFoodItem.getCategory());
        existingFoodItem.setType(updatedFoodItem.getType());
        existingFoodItem.setDescription(updatedFoodItem.getDescription());
        existingFoodItem.setImage(updatedFoodItem.getImage());
        existingFoodItem.setHealthy(updatedFoodItem.getHealthy());
        existingFoodItem.setAvailable(updatedFoodItem.getAvailable());

        return foodItemRepository.save(existingFoodItem);
    }



    public FoodItemService(FoodItemRepository foodItemRepository) {
        this.foodItemRepository = foodItemRepository;
    }

    public List<FoodItem> getAllFoodItems() {
        return foodItemRepository.findAllByOrderByIdAsc();
    }

    private void validateFoodItem(FoodItem foodItem) {
        if (foodItem.getName() == null || foodItem.getName().trim().isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Food name is required");
        }
        if (foodItem.getPrice() <= 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Food price must be greater than zero");
        }
        if (foodItem.getCategory() == null || foodItem.getCategory().trim().isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Food category is required");
        }
        if (foodItem.getType() == null || foodItem.getType().trim().isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Food type is required");
        }

        foodItem.setName(foodItem.getName().trim());
        foodItem.setCategory(foodItem.getCategory().trim());
        foodItem.setType(foodItem.getType().trim());
        foodItem.setDescription(
                foodItem.getDescription() == null ? "" : foodItem.getDescription().trim());
        foodItem.setImage(
                foodItem.getImage() == null ? "" : foodItem.getImage().trim());
    }
}
