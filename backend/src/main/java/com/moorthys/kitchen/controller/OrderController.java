package com.moorthys.kitchen.controller;

import com.moorthys.kitchen.dto.OrderRequest;
import com.moorthys.kitchen.dto.OrderResponse;
import com.moorthys.kitchen.entity.CustomerOrder;
import com.moorthys.kitchen.repository.CustomerOrderRepository;
import com.moorthys.kitchen.service.OrderService;
import com.moorthys.kitchen.service.StripePaymentService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@CrossOrigin(origins = "http://localhost:4200")
public class OrderController {

    private final OrderService orderService;
    private final StripePaymentService stripePaymentService;
    private final CustomerOrderRepository orderRepository;

    public OrderController(OrderService orderService,
                           StripePaymentService stripePaymentService,
                           CustomerOrderRepository orderRepository) {
        this.orderService = orderService;
        this.stripePaymentService = stripePaymentService;
        this.orderRepository = orderRepository;
    }

    @PostMapping("/api/orders")
    public OrderResponse placeOrder(@Valid @RequestBody OrderRequest request) {
        CustomerOrder order = orderService.placeOrder(request);

        String checkoutUrl = null;
        if ("STRIPE".equalsIgnoreCase(order.getPaymentMethod())) {
            checkoutUrl = stripePaymentService.createCheckoutSession(order);
            orderRepository.save(order);
        }

        OrderResponse response = OrderResponse.from(order);
        return new OrderResponse(
                response.id(), response.customerId(), response.customerName(), response.phone(), response.address(),
                response.orderType(), response.paymentMethod(), response.status(),
                response.paymentStatus(), response.totalAmount(), checkoutUrl,
                response.createdAt(), response.items());
    }

    @GetMapping("/api/orders/{id}")
    public OrderResponse getOrder(@PathVariable Long id) {
        return OrderResponse.from(orderService.getOrder(id));
    }

    @GetMapping("/api/orders/{id}/payment-status")
    public Map<String, Object> getPaymentStatus(@PathVariable Long id) {
        CustomerOrder order = orderService.getOrder(id);
        if ("STRIPE".equalsIgnoreCase(order.getPaymentMethod())
                && "PENDING".equalsIgnoreCase(order.getPaymentStatus())
                && stripePaymentService.isCheckoutPaid(order)) {
            order = orderService.markStripePaymentPaid(
                    id, order.getStripePaymentIntentId());
        }
        return Map.of(
                "orderId", order.getId(),
                "paymentStatus", order.getPaymentStatus()
        );
    }

    @GetMapping("/api/admin/orders")
    public List<OrderResponse> getAllOrders() {
        return orderService.getAllOrders().stream()
                .map(OrderResponse::from)
                .toList();
    }

    @PatchMapping("/api/admin/orders/{id}/status")
    public OrderResponse updateStatus(@PathVariable Long id,
                                      @RequestBody Map<String, String> body) {
        CustomerOrder order = orderService.updateStatus(id, body.get("status"));
        return OrderResponse.from(order);
    }
}
