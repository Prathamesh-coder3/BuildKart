package com.buildkart.controller;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import com.buildkart.dto.*;
import com.buildkart.service.QuoteService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@SecurityRequirement(name = "bearerAuth")
@RestController
public class QuoteController {
    private final QuoteService service;
    public QuoteController(QuoteService service) { this.service=service; }

    @PostMapping("/api/quote-requests") @PreAuthorize("hasRole('BUYER')")
    public QuoteRequestDto createRequest(@AuthenticationPrincipal UserDetails user,@Valid @RequestBody QuoteRequestInput input) { return service.createRequest(user.getUsername(),input); }
    @GetMapping("/api/quote-requests/my") @PreAuthorize("hasRole('BUYER')")
    public List<QuoteRequestDto> myRequests(@AuthenticationPrincipal UserDetails user) { return service.myRequests(user.getUsername()); }
    @PutMapping("/api/quote-requests/{id}/cancel") @PreAuthorize("hasRole('BUYER')")
    public QuoteRequestDto cancel(@AuthenticationPrincipal UserDetails user,@PathVariable Long id) { return service.cancel(user.getUsername(),id); }
    @GetMapping("/api/seller/quote-requests/open") @PreAuthorize("hasRole('SELLER')")
    public List<QuoteRequestDto> openRequests(@AuthenticationPrincipal UserDetails user) { return service.openRequests(user.getUsername()); }
    @PostMapping("/api/quote-requests/{id}/quotes") @PreAuthorize("hasRole('SELLER')")
    public QuoteDto submit(@AuthenticationPrincipal UserDetails user,@PathVariable Long id,@Valid @RequestBody QuoteInput input) { return service.submitQuote(user.getUsername(),id,input); }
    @GetMapping("/api/seller/quotes/my") @PreAuthorize("hasRole('SELLER')")
    public List<QuoteDto> sellerQuotes(@AuthenticationPrincipal UserDetails user) { return service.sellerQuotes(user.getUsername()); }
    @GetMapping("/api/buyer/quote-requests/{id}/quotes") @PreAuthorize("hasRole('BUYER')")
    public List<QuoteDto> buyerQuotes(@AuthenticationPrincipal UserDetails user,@PathVariable Long id) { return service.buyerQuotes(user.getUsername(),id); }
    @PutMapping("/api/quotes/{id}/accept") @PreAuthorize("hasRole('BUYER')")
    public QuoteDto accept(@AuthenticationPrincipal UserDetails user,@PathVariable Long id) { return service.accept(user.getUsername(),id); }
    @PutMapping("/api/quotes/{id}/reject") @PreAuthorize("hasRole('BUYER')")
    public QuoteDto reject(@AuthenticationPrincipal UserDetails user,@PathVariable Long id) { return service.reject(user.getUsername(),id); }
}
