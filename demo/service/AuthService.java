package com.example.demo.service;

import com.example.demo.dto.AuthRequest;
import com.example.demo.dto.AuthResponse;
import com.example.demo.dto.LoginRequest;
import com.example.demo.model.User;
import com.example.demo.security.CustomUserDetails;
import com.example.demo.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserService userService;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    // 🔹 SIGNUP
    public AuthResponse register(AuthRequest request) {

        User user = User.builder()
                .email(request.getEmail())
                .password(request.getPassword())
                .fullName(request.getFullName())
                .storeName(request.getStoreName())
                .role(User.Role.valueOf(request.getRole().toUpperCase()))
                .build();

        User savedUser = userService.registerNewUser(user);

        String token = jwtService.generateToken(
                savedUser.getId(),   // ✅ FIX HERE
                savedUser.getRole().name()
        );

        return new AuthResponse(
                token,
                savedUser.getRole().name()
        );
    }

    // 🔹 LOGIN
    public AuthResponse login(LoginRequest request) {

        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getEmail(),
                        request.getPassword()
                )
        );

        CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();
        User user = userDetails.getUser();

        String token = jwtService.generateToken(
                user.getId(),   // ✅ FIX HERE
                user.getRole().name()
        );

        return new AuthResponse(
                token,
                user.getRole().name()
        );
    }
}