package com.moorthys.kitchen.dto;

import com.moorthys.kitchen.entity.CustomerOrder;
import java.time.LocalDateTime;
import java.util.List;

public record OrderResponse(
        Long id,
        Long customerId,
        String customerName,
        String phone,
        String address,
        String orderType,
        String paymentMethod,
        String status,
        String paymentStatus,
        double totalAmount,
        String checkoutUrl,
        LocalDateTime createdAt,
        List<OrderItemResponse> items
) {
    public static OrderResponse from(CustomerOrder order) {
        List<OrderItemResponse> items = order.getItems().stream()
                .map(item -> new OrderItemResponse(
                        item.getId(), item.getFoodId(), item.getFoodName(),
                        item.getUnitPrice(), item.getQuantity(), item.getLineTotal()))
                .toList();
        return new OrderResponse(
                order.getId(), order.getCustomerId(), order.getCustomerName(), order.getPhone(),
                order.getAddress(), order.getOrderType(), order.getPaymentMethod(),
                order.getStatus(), order.getPaymentStatus(), order.getTotalAmount(),
                null, order.getCreatedAt(), items);
    }

    public record OrderItemResponse(
            Long id,
            Long foodId,
            String foodName,
            double unitPrice,
            int quantity,
            double lineTotal
    ) {}
}
