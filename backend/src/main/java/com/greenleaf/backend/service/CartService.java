package com.greenleaf.backend.service;

import com.greenleaf.backend.dto.*;
import com.greenleaf.backend.model.Cart;
import com.greenleaf.backend.model.CartItem;
import com.greenleaf.backend.model.Plant;
import com.greenleaf.backend.model.User;
import com.greenleaf.backend.repository.CartRepository;
import com.greenleaf.backend.repository.PlantRepository;
import com.greenleaf.backend.repository.UserRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

@Service
@Slf4j
public class CartService {
    
    @Autowired
    private CartRepository cartRepository;
    
    @Autowired
    private PlantRepository plantRepository;
    
    @Autowired
    private UserRepository userRepository;
    
    // Convert CartItem to CartItemDTO
    private CartItemDTO convertToCartItemDTO(CartItem cartItem) {
        return CartItemDTO.builder()
                .plantId(cartItem.getPlantId())
                .name(cartItem.getName())
                .price(cartItem.getPrice())
                .quantity(cartItem.getQuantity())
                .imageUrl(cartItem.getImageUrl())
                .itemTotal(cartItem.getItemTotal())
                .build();
    }
    
    // Convert Cart to CartDTO
    private CartDTO convertToCartDTO(Cart cart) {
        List<CartItemDTO> itemDTOs = cart.getItems().stream()
                .map(this::convertToCartItemDTO)
                .collect(Collectors.toList());
        
        return CartDTO.builder()
                .id(cart.getId())
                .userId(cart.getUserId())
                .items(itemDTOs)
                .totalAmount(cart.getTotalAmount())
                .totalItems(cart.getTotalItems())
                .createdAt(cart.getCreatedAt())
                .updatedAt(cart.getUpdatedAt())
                .build();
    }
    
    // Get or create cart for user
    @Transactional
    public Cart getOrCreateCart(String userId) {
        Optional<Cart> existingCart = cartRepository.findByUserId(userId);
        
        if (existingCart.isPresent()) {
            return existingCart.get();
        }
        
        // Create new cart
        Cart newCart = new Cart(userId);
        Cart savedCart = cartRepository.save(newCart);
        
        // Update user's cart reference
        userRepository.findById(userId).ifPresent(user -> {
            user.setCartId(savedCart.getId());
            userRepository.save(user);
        });
        
        log.info("Created new cart for user: {}", userId);
        return savedCart;
    }
    
    // Get cart by user ID
    public CartDTO getCartByUserId(String userId) {
        Cart cart = getOrCreateCart(userId);
        return convertToCartDTO(cart);
    }
    
    // Add item to cart
    @Transactional
    public CartDTO addToCart(AddToCartRequest request) {
        Cart cart = getOrCreateCart(request.getUserId());
        
        // Get plant details
        Plant plant = plantRepository.findById(request.getPlantId())
                .orElseThrow(() -> new RuntimeException("Plant not found with ID: " + request.getPlantId()));
        
        // Check stock availability
        if (plant.getStockQuantity() < request.getQuantity()) {
            throw new RuntimeException("Insufficient stock. Available: " + plant.getStockQuantity());
        }
        
        // Create cart item
        CartItem cartItem = new CartItem(
                plant.getId(),
                plant.getName(),
                plant.getPrice(),
                request.getQuantity(),
                plant.getImageUrl()
        );
        
        // Add to cart
        cart.addItem(cartItem);
        
        // Save cart
        Cart savedCart = cartRepository.save(cart);
        
        // Log cart update asynchronously
        logCartUpdateAsync(savedCart, "ADD", request.getQuantity());
        
        return convertToCartDTO(savedCart);
    }
    
    // Update item quantity in cart
    @Transactional
    public CartDTO updateCartItem(UpdateCartRequest request) {
        Cart cart = getOrCreateCart(request.getUserId());
        
        if (request.getQuantity() == 0) {
            // Remove item if quantity is 0
            cart.removeItem(request.getPlantId());
        } else {
            // Update quantity
            boolean updated = cart.updateQuantity(request.getPlantId(), request.getQuantity());
            if (!updated) {
                throw new RuntimeException("Item not found in cart");
            }
        }
        
        Cart savedCart = cartRepository.save(cart);
        
        // Log cart update asynchronously
        logCartUpdateAsync(savedCart, "UPDATE", request.getQuantity());
        
        return convertToCartDTO(savedCart);
    }
    
    // Remove one quantity of item
    @Transactional
    public CartDTO removeOneFromCart(String userId, String plantId) {
        Cart cart = getOrCreateCart(userId);
        
        boolean removed = cart.removeOneQuantity(plantId);
        if (!removed) {
            throw new RuntimeException("Item not found in cart");
        }
        
        Cart savedCart = cartRepository.save(cart);
        
        // Log cart update asynchronously
        logCartUpdateAsync(savedCart, "REMOVE_ONE", 1);
        
        return convertToCartDTO(savedCart);
    }
    
    // Remove item completely from cart
    @Transactional
    public CartDTO removeFromCart(String userId, String plantId) {
        Cart cart = getOrCreateCart(userId);
        
        boolean removed = cart.removeItem(plantId);
        if (!removed) {
            throw new RuntimeException("Item not found in cart");
        }
        
        Cart savedCart = cartRepository.save(cart);
        
        // Log cart update asynchronously
        logCartUpdateAsync(savedCart, "REMOVE_COMPLETE", 0);
        
        return convertToCartDTO(savedCart);
    }
    
    // Clear cart
    @Transactional
    public CartDTO clearCart(String userId) {
        Cart cart = getOrCreateCart(userId);
        cart.clear();
        
        Cart savedCart = cartRepository.save(cart);
        
        // Log cart update asynchronously
        logCartClearAsync(savedCart);
        
        return convertToCartDTO(savedCart);
    }
    
    // Get cart item count
    public Integer getCartItemCount(String userId) {
        Cart cart = getOrCreateCart(userId);
        return cart.getTotalItems();
    }
    
    // Async method to log cart updates
    @Async
    public CompletableFuture<Void> logCartUpdateAsync(Cart cart, String action, Integer quantity) {
        return CompletableFuture.runAsync(() -> {
            try {
                log.info("🛒 Cart {} for user {}: {} items, Total: ${}", 
                        action, cart.getUserId(), cart.getTotalItems(), cart.getTotalAmount());
            } catch (Exception e) {
                log.error("Error logging cart update", e);
            }
        });
    }
    
    // Async method to log cart clearance
    @Async
    public CompletableFuture<Void> logCartClearAsync(Cart cart) {
        return CompletableFuture.runAsync(() -> {
            try {
                log.info("🛒 Cart cleared for user {}", cart.getUserId());
            } catch (Exception e) {
                log.error("Error logging cart clearance", e);
            }
        });
    }
    
    // Validate cart before checkout
    public boolean validateCartForCheckout(String userId) {
        Cart cart = getOrCreateCart(userId);
        
        if (cart.getItems().isEmpty()) {
            throw new RuntimeException("Cart is empty");
        }
        
        // Check stock for all items
        for (CartItem item : cart.getItems()) {
            Plant plant = plantRepository.findById(item.getPlantId())
                    .orElseThrow(() -> new RuntimeException("Plant not found: " + item.getPlantId()));
            
            if (plant.getStockQuantity() < item.getQuantity()) {
                throw new RuntimeException("Insufficient stock for: " + plant.getName() + 
                        ". Available: " + plant.getStockQuantity() + ", Requested: " + item.getQuantity());
            }
        }
        
        return true;
    }
}