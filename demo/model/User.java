package com.example.demo.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "users") // "user" is a reserved keyword in PostgreSQL, so we use "users"
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String fullName;

    @Column(unique = true, nullable = false)
    private String email;

    // Password can be null if the user signs up only via Google OAuth2
    private String password;

    private String googleId;

    @Enumerated(EnumType.STRING)
    private Role role; // MERCHANT or CUSTOMER

    // Specific to the Algerian market (Useful for returns/transporters)
    private String phoneNumber;
    private String address;
    private String city;

    // For Merchants: Store details
    private String storeName;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }

    public enum Role {
        MERCHANT,
        CUSTOMER,
        ADMIN
    }
}