package com.greenleaf.backend.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.util.List;

@Data
public class CreateOrderRequest {
    
    @NotBlank(message = "User ID is required")
    private String userId;
    
    @NotEmpty(message = "Order items cannot be empty")
    private List<OrderItemDTO> items;
    
    @NotNull(message = "Shipping info is required")
    @Valid
    private ShippingInfoDTO shippingInfo;
    
    @NotBlank(message = "Payment method is required")
    private String paymentMethod;
    
    private String notes;
}