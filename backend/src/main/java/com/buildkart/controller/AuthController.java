package com.buildkart.controller;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import com.buildkart.dto.*;
import com.buildkart.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final AuthService auth;
    public AuthController(AuthService auth) { this.auth = auth; }
    @PostMapping("/register") public AuthResponse register(@Valid @RequestBody RegisterRequest input) { return auth.register(input); }
    @PostMapping("/login") public AuthResponse login(@Valid @RequestBody LoginRequest input) { return auth.login(input); }
    @GetMapping("/me") @SecurityRequirement(name = "bearerAuth") public UserDto me(@AuthenticationPrincipal UserDetails user) { return auth.me(user.getUsername()); }
    @PutMapping("/me") @SecurityRequirement(name = "bearerAuth") public UserDto updateMe(@AuthenticationPrincipal UserDetails user, @Valid @RequestBody ProfileUpdateInput input) { return auth.updateMe(user.getUsername(),input); }
}
