package com.moorthys.kitchen.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.util.List;

public record OrderRequest(
        @NotNull Long customerId,
        @NotBlank @Size(min = 3, max = 150) String customerName,
        @Pattern(regexp = "[0-9]{10}") String phone,
        @Size(max = 500) String address,
        @NotBlank String orderType,
        @NotBlank String paymentMethod,
        @NotEmpty List<@Valid OrderItemRequest> items
) {
    public record OrderItemRequest(
            @NotNull Long foodId,
            @Min(1) @Max(20) int quantity
    ) {}
}
