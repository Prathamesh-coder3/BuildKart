package com.buildkart.service;

import com.buildkart.dto.*;
import com.buildkart.entity.*;
import com.buildkart.enums.*;
import com.buildkart.exception.ApiException;
import com.buildkart.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.util.List;

@Service
public class QuoteService {
    private final QuoteRequestRepository requests; private final QuoteRepository quotes; private final UserRepository users;
    private final CategoryRepository categories; private final ProductRepository products; private final SellerProfileRepository sellers;
    public QuoteService(QuoteRequestRepository requests, QuoteRepository quotes, UserRepository users,
                        CategoryRepository categories, ProductRepository products, SellerProfileRepository sellers) {
        this.requests=requests; this.quotes=quotes; this.users=users; this.categories=categories; this.products=products; this.sellers=sellers;
    }

    @Transactional
    public QuoteRequestDto createRequest(String email, QuoteRequestInput input) {
        AppUser buyer=user(email);
        if (buyer.getRole()!=Role.BUYER) throw ApiException.forbidden("Only buyer accounts can create material requests.");
        Category category=categories.findById(input.categoryId()).filter(Category::isActive).orElseThrow(()->ApiException.badRequest("Select an active category."));
        QuoteRequest request=new QuoteRequest(); request.setBuyer(buyer); request.setCategory(category); request.setMaterialName(input.materialName().trim());
        request.setRequestedQuantity(input.requestedQuantity()); request.setUnit(input.unit().trim().toUpperCase()); request.setDeliveryCity(input.deliveryCity().trim());
        request.setDeliveryAddress(input.deliveryAddress()); request.setAdditionalNotes(input.additionalNotes()); request.setStatus(RequestStatus.OPEN);
        return map(requests.save(request));
    }

    @Transactional(readOnly=true)
    public List<QuoteRequestDto> myRequests(String email) {
        return requests.findByBuyerEmailIgnoreCaseOrderByCreatedAtDesc(email).stream().map(this::map).toList();
    }

    @Transactional(readOnly=true)
    public List<QuoteRequestDto> openRequests(String email) {
        AppUser seller=user(email); ensureApprovedSeller(seller);
        return requests.findByStatusInOrderByCreatedAtDesc(List.of(RequestStatus.OPEN, RequestStatus.QUOTED)).stream()
            .filter(request -> !quotes.existsByRequestIdAndSellerId(request.getId(),seller.getId()))
            .map(this::map).toList();
    }

    @Transactional
    public QuoteDto submitQuote(String email, Long requestId, QuoteInput input) {
        AppUser seller=user(email); ensureApprovedSeller(seller);
        QuoteRequest request=requests.findByIdForUpdate(requestId).orElseThrow(()->ApiException.notFound("Material request not found."));
        if (request.getStatus()!=RequestStatus.OPEN && request.getStatus()!=RequestStatus.QUOTED) throw ApiException.conflict("This material request is no longer accepting quotations.");
        if (quotes.existsByRequestIdAndSellerId(requestId,seller.getId())) throw ApiException.conflict("Your business has already submitted a quotation for this request.");
        Product product=products.findByIdAndSellerEmailIgnoreCase(input.productId(),email).orElseThrow(()->ApiException.badRequest("Choose a product from your own store."));
        if (!product.isActive()) throw ApiException.badRequest("The selected product is inactive.");
        if (!product.getCategory().getId().equals(request.getCategory().getId())) throw ApiException.badRequest("Product category must match the material request category.");
        if (product.getQuantity().compareTo(request.getRequestedQuantity())<0) throw ApiException.badRequest("Available stock is lower than the requested quantity.");
        if (request.getRequestedQuantity().compareTo(product.getMinimumOrderQuantity())<0) throw ApiException.badRequest("Requested quantity is below this product's minimum order quantity.");
        if (!product.getUnit().equalsIgnoreCase(request.getUnit())) throw ApiException.badRequest("Product unit must match the requested unit.");
        Quote quote=new Quote(); quote.setRequest(request); quote.setSeller(seller); quote.setProduct(product); quote.setUnitPrice(input.unitPrice());
        quote.setDeliveryCharge(input.deliveryCharge()); quote.setEstimatedDeliveryDays(input.estimatedDeliveryDays()); quote.setDescription(input.description()); quote.setStatus(QuoteStatus.PENDING);
        request.setStatus(RequestStatus.QUOTED);
        return map(quotes.save(quote));
    }

    @Transactional(readOnly=true)
    public List<QuoteDto> buyerQuotes(String email, Long requestId) {
        QuoteRequest request=requests.findById(requestId).orElseThrow(()->ApiException.notFound("Material request not found."));
        if (!request.getBuyer().getEmail().equalsIgnoreCase(email)) throw ApiException.forbidden("You cannot view quotations for another buyer's request.");
        return quotes.findByRequestIdOrderByUnitPriceAsc(requestId).stream().map(this::map).toList();
    }

    @Transactional(readOnly=true)
    public List<QuoteDto> sellerQuotes(String email) {
        return quotes.findBySellerEmailIgnoreCaseOrderByCreatedAtDesc(email).stream().map(this::map).toList();
    }

    @Transactional
    public QuoteDto accept(String email, Long quoteId) {
        Quote initial=quotes.findById(quoteId).orElseThrow(()->ApiException.notFound("Quotation not found."));
        QuoteRequest request=requests.findByIdForUpdate(initial.getRequest().getId()).orElseThrow(()->ApiException.notFound("Material request not found."));
        if (!request.getBuyer().getEmail().equalsIgnoreCase(email)) throw ApiException.forbidden("You can only accept quotations for your own requests.");
        if (request.getStatus()==RequestStatus.ACCEPTED) throw ApiException.conflict("A quotation has already been accepted for this request.");
        if (request.getStatus()==RequestStatus.CANCELLED) throw ApiException.conflict("This request has been cancelled.");
        Quote chosen=quotes.findById(quoteId).filter(q->q.getRequest().getId().equals(request.getId())).orElseThrow(()->ApiException.notFound("Quotation not found for this request."));
        if (chosen.getStatus()!=QuoteStatus.PENDING) throw ApiException.conflict("Only pending quotations can be accepted.");
        chosen.setStatus(QuoteStatus.ACCEPTED);
        quotes.findByRequestIdOrderByUnitPriceAsc(request.getId()).stream().filter(q->!q.getId().equals(chosen.getId())).forEach(q->q.setStatus(QuoteStatus.REJECTED));
        request.setStatus(RequestStatus.ACCEPTED);
        return map(chosen);
    }

    @Transactional
    public QuoteDto reject(String email, Long quoteId) {
        Quote initial=quotes.findById(quoteId).orElseThrow(()->ApiException.notFound("Quotation not found."));
        QuoteRequest request=requests.findByIdForUpdate(initial.getRequest().getId()).orElseThrow(()->ApiException.notFound("Material request not found."));
        if (!request.getBuyer().getEmail().equalsIgnoreCase(email)) throw ApiException.forbidden("You can only reject quotations for your own requests.");
        if (request.getStatus()==RequestStatus.ACCEPTED || request.getStatus()==RequestStatus.CANCELLED) throw ApiException.conflict("This material request is already closed.");
        Quote quote=quotes.findById(quoteId).filter(q->q.getRequest().getId().equals(request.getId())).orElseThrow(()->ApiException.notFound("Quotation not found for this request."));
        if (quote.getStatus()!=QuoteStatus.PENDING) throw ApiException.conflict("Only pending quotations can be rejected.");
        quote.setStatus(QuoteStatus.REJECTED); return map(quote);
    }

    @Transactional
    public QuoteRequestDto cancel(String email, Long id) {
        QuoteRequest request=requests.findByIdForUpdate(id).orElseThrow(()->ApiException.notFound("Material request not found."));
        if (!request.getBuyer().getEmail().equalsIgnoreCase(email)) throw ApiException.forbidden("You can only cancel your own requests.");
        if (request.getStatus()==RequestStatus.ACCEPTED || request.getStatus()==RequestStatus.CANCELLED) throw ApiException.conflict("This request cannot be cancelled.");
        request.setStatus(RequestStatus.CANCELLED);
        quotes.findByRequestIdOrderByUnitPriceAsc(id).stream().filter(q->q.getStatus()==QuoteStatus.PENDING).forEach(q->q.setStatus(QuoteStatus.REJECTED));
        return map(request);
    }

    private AppUser user(String email) { return users.findByEmailIgnoreCase(email).orElseThrow(()->ApiException.notFound("Account not found.")); }
    private void ensureApprovedSeller(AppUser user) {
        if (user.getRole()!=Role.SELLER) throw ApiException.forbidden("A seller account is required.");
        SellerProfile profile=sellers.findByUserId(user.getId()).orElseThrow(()->ApiException.forbidden("Seller profile is missing."));
        if (profile.getApprovalStatus()!=ApprovalStatus.APPROVED) throw ApiException.forbidden("Your seller account is awaiting admin approval.");
    }
    private QuoteRequestDto map(QuoteRequest r) {
        return new QuoteRequestDto(r.getId(),r.getBuyer().getId(),r.getBuyer().getFullName(),r.getCategory().getId(),r.getCategory().getName(),
            r.getMaterialName(),r.getRequestedQuantity(),r.getUnit(),r.getDeliveryCity(),r.getDeliveryAddress(),r.getAdditionalNotes(),r.getStatus(),
            quotes.countByRequestId(r.getId()),r.getCreatedAt());
    }
    private QuoteDto map(Quote q) {
        BigDecimal material=q.getUnitPrice().multiply(q.getRequest().getRequestedQuantity());
        String business=sellers.findByUserId(q.getSeller().getId()).map(SellerProfile::getBusinessName).orElse(q.getSeller().getFullName());
        String city=sellers.findByUserId(q.getSeller().getId()).map(SellerProfile::getCity).orElse(q.getProduct().getCity());
        return new QuoteDto(q.getId(),q.getRequest().getId(),q.getSeller().getId(),q.getSeller().getFullName(),business,city,q.getProduct().getId(),
            q.getProduct().getProductName(),q.getUnitPrice(),q.getRequest().getRequestedQuantity(),material,q.getDeliveryCharge(),material.add(q.getDeliveryCharge()),
            q.getEstimatedDeliveryDays(),q.getDescription(),q.getStatus(),q.getCreatedAt());
    }
}
