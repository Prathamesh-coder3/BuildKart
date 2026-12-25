package com.buildkart.service;

import com.buildkart.dto.RegisterRequest;
import com.buildkart.entity.AppUser;
import com.buildkart.enums.Role;
import com.buildkart.repository.SellerProfileRepository;
import com.buildkart.repository.UserRepository;
import com.buildkart.security.JwtService;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class AuthServiceTest {
    @Test void registrationStoresBCryptHashAndReturnsJwt() {
        UserRepository users=mock(UserRepository.class);
        SellerProfileRepository sellers=mock(SellerProfileRepository.class);
        AuthenticationManager manager=mock(AuthenticationManager.class);
        JwtService jwt=mock(JwtService.class);
        BCryptPasswordEncoder encoder=new BCryptPasswordEncoder();
        when(users.existsByEmailIgnoreCase("buyer@example.com")).thenReturn(false);
        when(users.save(any(AppUser.class))).thenAnswer(invocation->invocation.getArgument(0));
        when(jwt.generateToken("buyer@example.com")).thenReturn("signed-token");
        AuthService service=new AuthService(users,sellers,encoder,manager,jwt);
        RegisterRequest request=new RegisterRequest("Test Buyer","buyer@example.com","9876543210","StrongPass123",Role.BUYER,null,null,null,null,null);

        var result=service.register(request);

        assertEquals("signed-token",result.token());
        assertEquals(Role.BUYER,result.user().role());
        verify(users).save(argThat(user->encoder.matches("StrongPass123",user.getPasswordHash()) && !user.getPasswordHash().equals("StrongPass123")));
        verifyNoInteractions(manager);
    }
}
