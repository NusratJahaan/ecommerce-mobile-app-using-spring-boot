package com.greenleaf.backend.service;

import com.greenleaf.backend.dto.*;
import com.greenleaf.backend.model.*;
import com.greenleaf.backend.repository.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

@Service
@Slf4j
public class OrderService {
    
    @Autowired
    private OrderRepository orderRepository;
    
    @Autowired
    private CartRepository cartRepository;
    
    @Autowired
    private PlantRepository plantRepository;
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private PlantService plantService;
    
    // Convert OrderItem to OrderItemDTO
    private OrderItemDTO convertToOrderItemDTO(OrderItem orderItem) {
        return OrderItemDTO.builder()
                .plantId(orderItem.getPlantId())
                .name(orderItem.getName())
                .price(orderItem.getPrice())
                .quantity(orderItem.getQuantity())
                .imageUrl(orderItem.getImageUrl())
                .itemTotal(orderItem.getItemTotal())
                .build();
    }
    
    // Convert ShippingInfo to ShippingInfoDTO
    private ShippingInfoDTO convertToShippingInfoDTO(ShippingInfo shippingInfo) {
        return ShippingInfoDTO.builder()
                .name(shippingInfo.getName())
                .email(shippingInfo.getEmail())
                .phone(shippingInfo.getPhone())
                .address(shippingInfo.getAddress())
                .city(shippingInfo.getCity())
                .zipCode(shippingInfo.getZipCode())
                .country(shippingInfo.getCountry())
                .build();
    }
    
    // Convert Order to OrderDTO
    private OrderDTO convertToOrderDTO(Order order) {
        List<OrderItemDTO> itemDTOs = order.getItems().stream()
                .map(this::convertToOrderItemDTO)
                .collect(Collectors.toList());
        
        return OrderDTO.builder()
                .id(order.getId())
                .orderNumber(order.getOrderNumber())
                .userId(order.getUserId())
                .items(itemDTOs)
                .shippingInfo(convertToShippingInfoDTO(order.getShippingInfo()))
                .paymentMethod(order.getPaymentMethod())
                .paymentStatus(order.getPaymentStatus())
                .orderStatus(order.getOrderStatus())
                .subtotal(order.getSubtotal())
                .shippingFee(order.getShippingFee())
                .totalAmount(order.getTotalAmount())
                .notes(order.getNotes())
                .orderDate(order.getOrderDate())
                .updatedAt(order.getUpdatedAt())
                .estimatedDeliveryDate(order.getEstimatedDeliveryDate())
                .totalItems(order.getTotalItems())
                .build();
    }
    
    // Create new order
    @Transactional
    public OrderDTO createOrder(CreateOrderRequest request) {
        log.info("Creating order for user: {}", request.getUserId());
        
        // Validate user exists
        userRepository.findById(request.getUserId())
                .orElseThrow(() -> new RuntimeException("User not found with ID: " + request.getUserId()));
        
        // Convert OrderItemDTOs to OrderItems
        List<OrderItem> orderItems = request.getItems().stream()
                .map(itemDTO -> new OrderItem(
                        itemDTO.getPlantId(),
                        itemDTO.getName(),
                        itemDTO.getPrice(),
                        itemDTO.getQuantity(),
                        itemDTO.getImageUrl()
                ))
                .collect(Collectors.toList());
        
        // Validate stock availability and update stock asynchronously
        validateAndUpdateStock(orderItems);
        
        // Create ShippingInfo
        ShippingInfo shippingInfo = new ShippingInfo(
                request.getShippingInfo().getName(),
                request.getShippingInfo().getEmail(),
                request.getShippingInfo().getPhone(),
                request.getShippingInfo().getAddress(),
                request.getShippingInfo().getCity(),
                request.getShippingInfo().getZipCode()
        );
        
        if (request.getShippingInfo().getCountry() != null) {
            shippingInfo.setCountry(request.getShippingInfo().getCountry());
        }
        
        // Create Order
        Order order = new Order(
                request.getUserId(),
                orderItems,
                shippingInfo,
                request.getPaymentMethod(),
                request.getNotes()
        );
        
        // Set payment status based on payment method
        if ("cod".equalsIgnoreCase(request.getPaymentMethod())) {
            order.setPaymentStatus("pending");
        } else {
            order.setPaymentStatus("paid"); // For online payments
        }
        
        // Save order
        Order savedOrder = orderRepository.save(order);
        
        // Clear user's cart after successful order
        clearUserCart(request.getUserId());
        
        // Send order confirmation asynchronously
        sendOrderConfirmationAsync(savedOrder);
        
        // Log order creation
        logOrderCreationAsync(savedOrder);
        
        return convertToOrderDTO(savedOrder);
    }
    
    // Get order by ID
    public OrderDTO getOrderById(String orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found with ID: " + orderId));
        
        return convertToOrderDTO(order);
    }
    
    // Get order by order number
    public OrderDTO getOrderByOrderNumber(String orderNumber) {
        Order order = orderRepository.findByOrderNumber(orderNumber)
                .orElseThrow(() -> new RuntimeException("Order not found with number: " + orderNumber));
        
        return convertToOrderDTO(order);
    }
    
    // Get orders by user ID
    public List<OrderDTO> getOrdersByUserId(String userId) {
        List<Order> orders = orderRepository.findByUserIdOrderByOrderDateDesc(userId);
        return orders.stream()
                .map(this::convertToOrderDTO)
                .collect(Collectors.toList());
    }
    
    // Get all orders (admin only)
    public List<OrderDTO> getAllOrders() {
        List<Order> orders = orderRepository.findAll();
        return orders.stream()
                .map(this::convertToOrderDTO)
                .collect(Collectors.toList());
    }
    
    // Update order status
    @Transactional
    public OrderDTO updateOrderStatus(String orderId, UpdateOrderStatusRequest request) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found with ID: " + orderId));
        
        order.updateStatus(request.getStatus());
        if (request.getNotes() != null) {
            order.setNotes(request.getNotes());
        }
        
        Order updatedOrder = orderRepository.save(order);
        
        // Log status update
        logOrderStatusUpdateAsync(updatedOrder, request.getStatus());
        
        return convertToOrderDTO(updatedOrder);
    }
    
    // Update payment status
    @Transactional
    public OrderDTO updatePaymentStatus(String orderId, String paymentStatus) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found with ID: " + orderId));
        
        order.updatePaymentStatus(paymentStatus);
        Order updatedOrder = orderRepository.save(order);
        
        // Log payment status update
        logPaymentStatusUpdateAsync(updatedOrder, paymentStatus);
        
        return convertToOrderDTO(updatedOrder);
    }
    
    // Cancel order
    @Transactional
    public OrderDTO cancelOrder(String orderId, String reason) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found with ID: " + orderId));
        
        // Only pending or processing orders can be cancelled
        if (!"pending".equals(order.getOrderStatus()) && !"processing".equals(order.getOrderStatus())) {
            throw new RuntimeException("Order cannot be cancelled. Current status: " + order.getOrderStatus());
        }
        
        order.updateStatus("cancelled");
        if (reason != null) {
            order.setNotes((order.getNotes() != null ? order.getNotes() + "\n" : "") + 
                          "Cancellation reason: " + reason);
        }
        
        // Restore stock asynchronously
        restoreStockAsync(order.getItems());
        
        Order updatedOrder = orderRepository.save(order);
        
        // Log cancellation
        logOrderCancellationAsync(updatedOrder, reason);
        
        return convertToOrderDTO(updatedOrder);
    }
    
    // Get order statistics for user
    public OrderStatisticsDTO getOrderStatistics(String userId) {
        List<Order> userOrders = orderRepository.findByUserId(userId);
        
        long totalOrders = userOrders.size();
        long deliveredOrders = orderRepository.findDeliveredOrdersByUserId(userId).size();
        
        BigDecimal totalSpent = userOrders.stream()
                .filter(order -> "delivered".equals(order.getOrderStatus()))
                .map(Order::getTotalAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        return OrderStatisticsDTO.builder()
                .totalOrders(totalOrders)
                .deliveredOrders(deliveredOrders)
                .totalSpent(totalSpent)
                .build();
    }
    
    // Validate stock and update asynchronously
    private void validateAndUpdateStock(List<OrderItem> orderItems) {
        for (OrderItem item : orderItems) {
            Plant plant = plantRepository.findById(item.getPlantId())
                    .orElseThrow(() -> new RuntimeException("Plant not found: " + item.getPlantId()));
            
            if (plant.getStockQuantity() < item.getQuantity()) {
                throw new RuntimeException("Insufficient stock for: " + plant.getName() + 
                        ". Available: " + plant.getStockQuantity() + ", Requested: " + item.getQuantity());
            }
            
            // Update stock asynchronously
            plantService.updateStockAsync(item.getPlantId(), item.getQuantity());
        }
    }
    
    // Restore stock when order is cancelled
    @Async
    private CompletableFuture<Void> restoreStockAsync(List<OrderItem> orderItems) {
        return CompletableFuture.runAsync(() -> {
            try {
                for (OrderItem item : orderItems) {
                    // Restore stock (negative quantity change)
                    plantService.updateStockAsync(item.getPlantId(), -item.getQuantity());
                }
                log.info("Stock restored for cancelled order items");
            } catch (Exception e) {
                log.error("Error restoring stock", e);
            }
        });
    }
    
    // Clear user's cart
    private void clearUserCart(String userId) {
        try {
            cartRepository.deleteByUserId(userId);
            log.info("Cart cleared for user: {}", userId);
        } catch (Exception e) {
            log.error("Error clearing cart for user: {}", userId, e);
        }
    }
    
    // Async methods for logging and notifications
    @Async
    public CompletableFuture<Void> sendOrderConfirmationAsync(Order order) {
        return CompletableFuture.runAsync(() -> {
            try {
                // Simulate sending email
                log.info("📧 Order confirmation sent for order {} to {}", 
                        order.getOrderNumber(), order.getShippingInfo().getEmail());
                Thread.sleep(1000); // Simulate email sending delay
                log.info("✅ Order confirmation email sent successfully");
            } catch (Exception e) {
                log.error("Error sending order confirmation", e);
            }
        });
    }
    
    @Async
    public CompletableFuture<Void> logOrderCreationAsync(Order order) {
        return CompletableFuture.runAsync(() -> {
            try {
                log.info("✅ Order created: Number={}, User={}, Items={}, Total=${}", 
                        order.getOrderNumber(), order.getUserId(), 
                        order.getTotalItems(), order.getTotalAmount());
            } catch (Exception e) {
                log.error("Error logging order creation", e);
            }
        });
    }
    
    @Async
    public CompletableFuture<Void> logOrderStatusUpdateAsync(Order order, String newStatus) {
        return CompletableFuture.runAsync(() -> {
            try {
                log.info("📝 Order {} status updated: {} → {}", 
                        order.getOrderNumber(), order.getOrderStatus(), newStatus);
            } catch (Exception e) {
                log.error("Error logging order status update", e);
            }
        });
    }
    
    @Async
    public CompletableFuture<Void> logPaymentStatusUpdateAsync(Order order, String newPaymentStatus) {
        return CompletableFuture.runAsync(() -> {
            try {
                log.info("💰 Order {} payment status updated: {} → {}", 
                        order.getOrderNumber(), order.getPaymentStatus(), newPaymentStatus);
            } catch (Exception e) {
                log.error("Error logging payment status update", e);
            }
        });
    }
    
    @Async
    public CompletableFuture<Void> logOrderCancellationAsync(Order order, String reason) {
        return CompletableFuture.runAsync(() -> {
            try {
                log.info("❌ Order {} cancelled. Reason: {}", order.getOrderNumber(), reason);
            } catch (Exception e) {
                log.error("Error logging order cancellation", e);
            }
        });
    }
}