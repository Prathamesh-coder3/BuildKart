package com.buildkart.service;

import com.buildkart.dto.*;
import com.buildkart.entity.AppUser;
import com.buildkart.entity.SellerProfile;
import com.buildkart.enums.ApprovalStatus;
import com.buildkart.enums.Role;
import com.buildkart.exception.ApiException;
import com.buildkart.repository.SellerProfileRepository;
import com.buildkart.repository.UserRepository;
import com.buildkart.security.JwtService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.Locale;

@Service
public class AuthService {
    private final UserRepository users; private final SellerProfileRepository sellers;
    private final PasswordEncoder encoder; private final AuthenticationManager authenticationManager; private final JwtService jwt;
    public AuthService(UserRepository users, SellerProfileRepository sellers, PasswordEncoder encoder,
                       AuthenticationManager authenticationManager, JwtService jwt) {
        this.users=users; this.sellers=sellers; this.encoder=encoder; this.authenticationManager=authenticationManager; this.jwt=jwt;
    }

    @Transactional
    public AuthResponse register(RegisterRequest input) {
        if (input.accountType() == Role.ADMIN) throw ApiException.badRequest("Admin accounts cannot be created through public registration.");
        if (users.existsByEmailIgnoreCase(input.email())) throw ApiException.conflict("An account with this email already exists.");
        if (input.accountType() == Role.SELLER && (blank(input.businessName()) || blank(input.businessAddress()) || blank(input.city()) || blank(input.state())))
            throw ApiException.badRequest("Business name, address, city and state are required for seller accounts.");
        AppUser user = new AppUser();
        user.setFullName(input.fullName().trim()); user.setEmail(input.email().trim().toLowerCase(Locale.ROOT));
        user.setPhone(input.phone().trim()); user.setPasswordHash(encoder.encode(input.password())); user.setRole(input.accountType()); user.setEnabled(true);
        users.save(user);
        if (user.getRole() == Role.SELLER) {
            SellerProfile profile = new SellerProfile(); profile.setUser(user); profile.setBusinessName(input.businessName().trim());
            profile.setDescription(input.description()); profile.setBusinessAddress(input.businessAddress().trim());
            profile.setCity(input.city().trim()); profile.setState(input.state().trim()); profile.setApprovalStatus(ApprovalStatus.PENDING); sellers.save(profile);
        }
        return new AuthResponse(jwt.generateToken(user.getEmail()), toDto(user));
    }

    public AuthResponse login(LoginRequest input) {
        authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(input.email().trim().toLowerCase(Locale.ROOT), input.password()));
        AppUser user = users.findByEmailIgnoreCase(input.email()).orElseThrow(() -> ApiException.notFound("Account not found."));
        if (!user.isEnabled()) throw ApiException.forbidden("This account has been disabled. Contact support.");
        return new AuthResponse(jwt.generateToken(user.getEmail()), toDto(user));
    }

    @Transactional(readOnly = true)
    public UserDto me(String email) { return toDto(users.findByEmailIgnoreCase(email).orElseThrow(() -> ApiException.notFound("Account not found."))); }

    @Transactional
    public UserDto updateMe(String email, ProfileUpdateInput input) {
        AppUser user=users.findByEmailIgnoreCase(email).orElseThrow(() -> ApiException.notFound("Account not found."));
        user.setFullName(input.fullName().trim()); user.setPhone(input.phone().trim());
        return toDto(user);
    }

    public static UserDto toDto(AppUser user) { return new UserDto(user.getId(), user.getFullName(), user.getEmail(), user.getPhone(), user.getRole(), user.isEnabled()); }
    private boolean blank(String value) { return value == null || value.isBlank(); }
}
