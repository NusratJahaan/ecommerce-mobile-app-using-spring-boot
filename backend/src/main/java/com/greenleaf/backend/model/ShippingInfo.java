package com.greenleaf.backend.model;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ShippingInfo {
    
    private String name;
    private String email;
    private String phone;
    private String address;
    private String city;
    private String zipCode;
    private String country = "Bangladesh"; // Default
    
    // Constructor for required fields
    public ShippingInfo(String name, String email, String phone, 
                       String address, String city, String zipCode) {
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.address = address;
        this.city = city;
        this.zipCode = zipCode;
    }
}