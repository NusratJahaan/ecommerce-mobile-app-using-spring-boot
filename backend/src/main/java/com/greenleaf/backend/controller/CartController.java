package com.greenleaf.backend.controller;

import com.greenleaf.backend.dto.*;
import com.greenleaf.backend.service.CartService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/cart")
@CrossOrigin(origins = "*", maxAge = 3600)
public class CartController {
    
    @Autowired
    private CartService cartService;
    
    // Get cart by user ID
    @GetMapping("/{userId}")
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    public ResponseEntity<CartDTO> getCart(@PathVariable String userId) {
        CartDTO cart = cartService.getCartByUserId(userId);
        return ResponseEntity.ok(cart);
    }
    
    // Add item to cart
    @PostMapping("/add")
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    public ResponseEntity<CartDTO> addToCart(@Valid @RequestBody AddToCartRequest request) {
        CartDTO cart = cartService.addToCart(request);
        return ResponseEntity.ok(cart);
    }
    
    // Update cart item quantity
    @PutMapping("/update")
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    public ResponseEntity<CartDTO> updateCartItem(@Valid @RequestBody UpdateCartRequest request) {
        CartDTO cart = cartService.updateCartItem(request);
        return ResponseEntity.ok(cart);
    }
    
    // Remove one quantity from cart
    @PostMapping("/remove-one")
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    public ResponseEntity<CartDTO> removeOneFromCart(
            @RequestParam String userId,
            @RequestParam String plantId) {
        CartDTO cart = cartService.removeOneFromCart(userId, plantId);
        return ResponseEntity.ok(cart);
    }
    
    // Remove item completely from cart
    @PostMapping("/remove")
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    public ResponseEntity<CartDTO> removeFromCart(
            @RequestParam String userId,
            @RequestParam String plantId) {
        CartDTO cart = cartService.removeFromCart(userId, plantId);
        return ResponseEntity.ok(cart);
    }
    
    // Clear cart
    @DeleteMapping("/clear/{userId}")
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    public ResponseEntity<CartDTO> clearCart(@PathVariable String userId) {
        CartDTO cart = cartService.clearCart(userId);
        return ResponseEntity.ok(cart);
    }
    
    // Get cart item count
    @GetMapping("/count/{userId}")
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    public ResponseEntity<Integer> getCartItemCount(@PathVariable String userId) {
        Integer count = cartService.getCartItemCount(userId);
        return ResponseEntity.ok(count);
    }
    
    // Validate cart for checkout
    @GetMapping("/validate/{userId}")
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    public ResponseEntity<String> validateCart(@PathVariable String userId) {
        boolean isValid = cartService.validateCartForCheckout(userId);
        if (isValid) {
            return ResponseEntity.ok("Cart is valid for checkout");
        }
        return ResponseEntity.badRequest().body("Cart validation failed");
    }
    
    // Health check
    @GetMapping("/health")
    public ResponseEntity<String> health() {
        return ResponseEntity.ok("Cart service is running");
    }
}