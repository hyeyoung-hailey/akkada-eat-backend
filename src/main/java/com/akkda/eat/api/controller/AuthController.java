package com.akkda.eat.api.controller;

import com.akkda.eat.api.dto.auth.LoginRequest;
import com.akkda.eat.api.dto.auth.LoginResponse;
import com.akkda.eat.api.dto.auth.RegisterRequest;
import com.akkda.eat.api.dto.auth.RegisterResponse;
import com.akkda.eat.application.service.UserService;
import com.akkda.eat.domain.user.model.User;
import com.akkda.eat.domain.user.type.UserRole;
import com.akkda.eat.security.JwtTokenProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider tokenProvider;
    private final UserService userService;

    @PostMapping("/register")
    public ResponseEntity<RegisterResponse> register(@Valid @RequestBody RegisterRequest request) {
        User user = userService.registerUser(
                request.getEmail(),
                request.getPassword(),
                request.getName(),
                request.getPhoneNumber(),
                request.getRole() != null ? request.getRole() : UserRole.CUSTOMER
        );

        RegisterResponse response = RegisterResponse.builder()
                .id(user.getId().getValue())
                .email(user.getEmail())
                .name(user.getUserInfo().getName())
                .phoneNumber(user.getUserInfo().getPhoneNumber())
                .role(user.getRole())
                .build();

        return ResponseEntity.ok(response);
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
        );

        String token = tokenProvider.generateToken(authentication);
        
        LoginResponse response = LoginResponse.builder()
                .token(token)
                .type("Bearer")
                .build();

        return ResponseEntity.ok(response);
    }
}
