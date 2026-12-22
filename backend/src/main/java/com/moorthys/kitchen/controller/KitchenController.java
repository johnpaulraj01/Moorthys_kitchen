
package com.moorthys.kitchen.controller;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import com.moorthys.kitchen.entity.FoodItem;
import com.moorthys.kitchen.service.FoodItemService;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.RequestMapping;
import java.util.List;

import java.util.ArrayList;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;
import jakarta.validation.Valid;

@RestController
@CrossOrigin(origins = "http://localhost:4200")
public class KitchenController {

    private final FoodItemService foodItemService;

    public KitchenController(FoodItemService foodItemService) {
        this.foodItemService = foodItemService;
    }


    @DeleteMapping("/api/menu/{id}")
    public String deleteFoodItem(@PathVariable Long id) {

        foodItemService.deleteFoodItem(id);

        return "Food item deleted successfully!";
    }




    @PutMapping("/api/menu/{id}")
    public FoodItem updateFoodItem(
            @PathVariable Long id,
            @RequestBody @Valid FoodItem foodItem) {

        return foodItemService.updateFoodItem(id, foodItem);
    }



    @PostMapping("/api/menu")
    public FoodItem addFoodItem(@RequestBody @Valid FoodItem foodItem) {
        return foodItemService.saveFoodItem(foodItem);
    }



    @GetMapping("/api/menu/database")
    public List<FoodItem> getDatabaseMenu() {
        return foodItemService.getAllFoodItems();
    }


    @GetMapping("/api/test")
    public String test() {
        return "Moorthys Cloud Kitchen Backend is Running!";
    }



    @GetMapping("/api/restaurant")
    public String restaurant() {
        return "Welcome to Moorthys Cloud Kitchen! We provide takeaway and home delivery.";
    }


    @GetMapping("/api/restaurant/info")
    public Map<String, String> restaurantInfo() {

        Map<String, String> restaurant = new HashMap<>();

        restaurant.put("restaurantName", "Moorthys Cloud Kitchen");
        restaurant.put("location", "Puducherry");
        restaurant.put("service", "Takeaway and Home Delivery");
        restaurant.put("status", "Open");

        return restaurant;
    }


    @GetMapping("/api/menu")
    public List<Map<String, Object>> getMenu() {

        List<Map<String, Object>> menu = new ArrayList<>();

        Map<String, Object> item1 = new HashMap<>();
        item1.put("id", 1);
        item1.put("name", "Idli");
        item1.put("price", 30);
        item1.put("category", "Breakfast");

        Map<String, Object> item2 = new HashMap<>();
        item2.put("id", 2);
        item2.put("name", "Dosa");
        item2.put("price", 50);
        item2.put("category", "Breakfast");

        Map<String, Object> item3 = new HashMap<>();
        item3.put("id", 3);
        item3.put("name", "Fried Rice");
        item3.put("price", 100);
        item3.put("category", "Lunch");

        menu.add(item1);
        menu.add(item2);
        menu.add(item3);

        return menu;
    }
}
