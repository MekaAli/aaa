package com.example.demo.dto;

import lombok.Data;

@Data
public class AuthRequest {
    private String email;
    private String password;
    private String fullName;
    private String storeName; // For merchants
    private String role; // "MERCHANT" or "CUSTOMER"
}