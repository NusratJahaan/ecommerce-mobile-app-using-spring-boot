package com.greenleaf.backend.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class UpdateOrderStatusRequest {
    
    @NotBlank(message = "Order status is required")
    private String status;
    
    private String notes;
}
