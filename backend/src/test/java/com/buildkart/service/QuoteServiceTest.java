package com.buildkart.service;

import com.buildkart.entity.*;
import com.buildkart.enums.*;
import com.buildkart.exception.ApiException;
import com.buildkart.repository.*;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class QuoteServiceTest {
    @Test void acceptingQuoteMarksAllOtherOffersRejected() {
        QuoteRequestRepository requests=mock(QuoteRequestRepository.class);
        QuoteRepository quotes=mock(QuoteRepository.class);
        UserRepository users=mock(UserRepository.class);
        CategoryRepository categories=mock(CategoryRepository.class);
        ProductRepository products=mock(ProductRepository.class);
        SellerProfileRepository sellers=mock(SellerProfileRepository.class);
        QuoteService service=new QuoteService(requests,quotes,users,categories,products,sellers);

        AppUser buyer=new AppUser(); buyer.setId(1L); buyer.setEmail("buyer@example.com"); buyer.setFullName("Buyer"); buyer.setRole(Role.BUYER);
        AppUser seller=new AppUser(); seller.setId(2L); seller.setEmail("seller@example.com"); seller.setFullName("Seller"); seller.setRole(Role.SELLER);
        Category category=new Category(); category.setId(3L); category.setName("Cement");
        QuoteRequest request=new QuoteRequest(); request.setId(15L); request.setBuyer(buyer); request.setCategory(category);
        request.setRequestedQuantity(new BigDecimal("10")); request.setStatus(RequestStatus.QUOTED);
        Product product=new Product(); product.setId(7L); product.setSeller(seller); product.setProductName("Cement bag"); product.setCity("Pune");
        Quote accepted=new Quote(); accepted.setId(100L); accepted.setRequest(request); accepted.setSeller(seller); accepted.setProduct(product);
        accepted.setUnitPrice(new BigDecimal("400")); accepted.setDeliveryCharge(new BigDecimal("100")); accepted.setEstimatedDeliveryDays(2); accepted.setStatus(QuoteStatus.PENDING);
        Quote other=new Quote(); other.setId(101L); other.setRequest(request); other.setSeller(seller); other.setProduct(product);
        other.setUnitPrice(new BigDecimal("410")); other.setDeliveryCharge(new BigDecimal("90")); other.setEstimatedDeliveryDays(3); other.setStatus(QuoteStatus.PENDING);
        when(quotes.findById(100L)).thenReturn(Optional.of(accepted));
        when(requests.findByIdForUpdate(15L)).thenReturn(Optional.of(request));
        when(quotes.findByRequestIdOrderByUnitPriceAsc(15L)).thenReturn(List.of(accepted,other));
        when(sellers.findByUserId(2L)).thenReturn(Optional.empty());

        var result=service.accept("buyer@example.com",100L);

        assertEquals(QuoteStatus.ACCEPTED,result.status());
        assertEquals(QuoteStatus.ACCEPTED,accepted.getStatus());
        assertEquals(QuoteStatus.REJECTED,other.getStatus());
        assertEquals(RequestStatus.ACCEPTED,request.getStatus());
    }

    @Test void secondQuoteFromSameSellerIsRejected() {
        QuoteRequestRepository requests=mock(QuoteRequestRepository.class);
        QuoteRepository quotes=mock(QuoteRepository.class);
        UserRepository users=mock(UserRepository.class);
        CategoryRepository categories=mock(CategoryRepository.class);
        ProductRepository products=mock(ProductRepository.class);
        SellerProfileRepository sellers=mock(SellerProfileRepository.class);
        QuoteService service=new QuoteService(requests,quotes,users,categories,products,sellers);
        AppUser seller=new AppUser(); seller.setId(4L); seller.setEmail("seller@example.com"); seller.setRole(Role.SELLER);
        SellerProfile profile=new SellerProfile(); profile.setUser(seller); profile.setApprovalStatus(ApprovalStatus.APPROVED);
        QuoteRequest request=new QuoteRequest(); request.setId(9L); request.setStatus(RequestStatus.OPEN);
        when(users.findByEmailIgnoreCase("seller@example.com")).thenReturn(Optional.of(seller));
        when(sellers.findByUserId(4L)).thenReturn(Optional.of(profile));
        when(requests.findById(9L)).thenReturn(Optional.of(request));
        when(quotes.existsByRequestIdAndSellerId(9L,4L)).thenReturn(true);

        assertThrows(ApiException.class,()->service.submitQuote("seller@example.com",9L,
            new com.buildkart.dto.QuoteInput(2L,new BigDecimal("350"),BigDecimal.ZERO,2,"Offer")));
        verify(products,never()).findByIdAndSellerEmailIgnoreCase(anyLong(),anyString());
    }
}
