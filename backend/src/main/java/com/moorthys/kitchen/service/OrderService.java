package com.moorthys.kitchen.service;

import com.moorthys.kitchen.dto.OrderRequest;
import com.moorthys.kitchen.entity.CustomerOrder;
import com.moorthys.kitchen.entity.FoodItem;
import com.moorthys.kitchen.entity.OrderItem;
import com.moorthys.kitchen.repository.CustomerOrderRepository;
import com.moorthys.kitchen.repository.FoodItemRepository;
import com.moorthys.kitchen.repository.CustomerRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class OrderService {

    private final CustomerOrderRepository orderRepository;
    private final FoodItemRepository foodItemRepository;
    private final CustomerRepository customerRepository;

    public OrderService(CustomerOrderRepository orderRepository,
                        FoodItemRepository foodItemRepository,
                        CustomerRepository customerRepository) {
        this.orderRepository = orderRepository;
        this.foodItemRepository = foodItemRepository;
        this.customerRepository = customerRepository;
    }

    @Transactional
    public CustomerOrder placeOrder(OrderRequest request) {
        if (request.customerId() == null) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED, "Customer login is required");
        }
        var customer = customerRepository.findById(request.customerId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED, "Customer login is required"));
        if (!Boolean.TRUE.equals(customer.getActive())) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED, "Customer account is inactive");
        }

        if (!request.orderType().equalsIgnoreCase("Delivery")
                && !request.orderType().equalsIgnoreCase("Takeaway")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid order type");
        }
        if (request.orderType().equalsIgnoreCase("Delivery")
                && (request.address() == null || request.address().trim().length() < 10)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "A valid delivery address is required");
        }
        if (!request.paymentMethod().equalsIgnoreCase("COD")
                && !request.paymentMethod().equalsIgnoreCase("Stripe")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid payment method");
        }

        CustomerOrder order = new CustomerOrder();
        order.setCustomerId(request.customerId());
        order.setCustomerName(request.customerName().trim());
        order.setPhone(request.phone());
        order.setAddress(request.address() == null ? "" : request.address().trim());
        order.setOrderType(request.orderType());
        order.setPaymentMethod(request.paymentMethod().toUpperCase());
        order.setStatus("NEW");

        double total = 0;
        for (OrderRequest.OrderItemRequest itemRequest : request.items()) {
            FoodItem food = foodItemRepository.findById(itemRequest.foodId())
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.BAD_REQUEST, "Food item not found: " + itemRequest.foodId()));
            if (!Boolean.TRUE.equals(food.getAvailable())) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST, food.getName() + " is currently unavailable");
            }

            OrderItem item = new OrderItem();
            item.setOrder(order);
            item.setFoodId(food.getId());
            item.setFoodName(food.getName());
            item.setUnitPrice(food.getPrice());
            item.setQuantity(itemRequest.quantity());
            item.setLineTotal(food.getPrice() * itemRequest.quantity());
            order.getItems().add(item);
            total += item.getLineTotal();
        }

        if (total < 99) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Minimum order amount is ₹99");
        }

        order.setTotalAmount(Math.round(total * 100.0) / 100.0);
        order.setPaymentStatus(request.paymentMethod().equalsIgnoreCase("COD")
                ? "CASH_ON_DELIVERY" : "PENDING");
        return orderRepository.save(order);
    }

    @Transactional(readOnly = true)
    public List<CustomerOrder> getAllOrders() {
        return orderRepository.findAllByOrderByCreatedAtDesc();
    }

    @Transactional
    public CustomerOrder updateStatus(Long id, String status) {
        CustomerOrder order = orderRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Order not found"));

        String normalized = status == null ? "" : status.trim().toUpperCase();
        if (!List.of("NEW", "CONFIRMED", "PREPARING", "OUT_FOR_DELIVERY",
                "COMPLETED", "CANCELLED").contains(normalized)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Invalid order status");
        }
        order.setStatus(normalized);
        if ("COMPLETED".equals(normalized)
                && "STRIPE".equalsIgnoreCase(order.getPaymentMethod())) {
            order.setPaymentStatus("PAID");
        }
        return orderRepository.save(order);
    }

    @Transactional(readOnly = true)
    public CustomerOrder getOrder(Long id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Order not found"));
    }

    @Transactional
    public CustomerOrder markStripePaymentPaid(Long id, String paymentIntentId) {
        CustomerOrder order = getOrder(id);
        if (!"STRIPE".equalsIgnoreCase(order.getPaymentMethod())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Order is not a Stripe payment");
        }
        order.setPaymentStatus("PAID");
        if (paymentIntentId != null && !paymentIntentId.isBlank()) {
            order.setStripePaymentIntentId(paymentIntentId);
        }
        return orderRepository.save(order);
    }
}
