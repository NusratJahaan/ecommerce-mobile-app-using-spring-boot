package com.greenleaf.backend.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderDTO {
    private String id;
    private String orderNumber;
    private String userId;
    private List<OrderItemDTO> items;
    private ShippingInfoDTO shippingInfo;
    private String paymentMethod;
    private String paymentStatus;
    private String orderStatus;
    private BigDecimal subtotal;
    private BigDecimal shippingFee;
    private BigDecimal totalAmount;
    private String notes;
    private LocalDateTime orderDate;
    private LocalDateTime updatedAt;
    private LocalDateTime estimatedDeliveryDate;
    private Integer totalItems;
}
