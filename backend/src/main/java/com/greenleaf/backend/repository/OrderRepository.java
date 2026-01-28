package com.greenleaf.backend.repository;

import com.greenleaf.backend.model.Order;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface OrderRepository extends MongoRepository<Order, String> {
    
    List<Order> findByUserId(String userId);
    
    List<Order> findByUserIdOrderByOrderDateDesc(String userId);
    
    Optional<Order> findByOrderNumber(String orderNumber);
    
    List<Order> findByOrderStatus(String orderStatus);
    
    List<Order> findByPaymentStatus(String paymentStatus);
    
    List<Order> findByOrderDateBetween(LocalDateTime start, LocalDateTime end);
    
    @Query("{'orderStatus': {$in: ['pending', 'processing']}}")
    List<Order> findActiveOrders();
    
    Long countByUserId(String userId);
    
    @Query("{'userId': ?0, 'orderStatus': 'delivered'}")
    List<Order> findDeliveredOrdersByUserId(String userId);
}