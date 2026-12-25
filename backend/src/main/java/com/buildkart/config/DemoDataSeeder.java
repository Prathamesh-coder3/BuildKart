package com.buildkart.config;

import com.buildkart.entity.*;
import com.buildkart.enums.*;
import com.buildkart.repository.*;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.util.*;

@Component
@Profile("dev")
public class DemoDataSeeder implements ApplicationRunner {
    private final UserRepository users; private final SellerProfileRepository sellers; private final CategoryRepository categories;
    private final ProductRepository products; private final QuoteRequestRepository requests; private final QuoteRepository quotes; private final PasswordEncoder encoder;
    public DemoDataSeeder(UserRepository users, SellerProfileRepository sellers, CategoryRepository categories,
                          ProductRepository products, QuoteRequestRepository requests, QuoteRepository quotes, PasswordEncoder encoder) {
        this.users=users; this.sellers=sellers; this.categories=categories; this.products=products; this.requests=requests; this.quotes=quotes; this.encoder=encoder;
    }
    @Override @Transactional public void run(ApplicationArguments args) {
        if (users.existsByEmailIgnoreCase("admin@buildkart.local")) return;
        Map<String,Category> cats=new LinkedHashMap<>();
        String[][] categoryData={
            {"Cement","cement","Cement for residential and commercial construction."},
            {"Steel","steel","TMT bars, structural steel and reinforcement."},
            {"Sand","sand","Construction sand and manufactured sand."},
            {"Bricks","bricks","Clay, fly-ash and concrete bricks."},
            {"Tiles","tiles","Floor, wall and outdoor tiles."},
            {"Aggregate","aggregate","Stone aggregates and construction metal."},
            {"Paints","paints","Interior, exterior and protective coatings."},
            {"Electrical Materials","electrical-materials","Wires, switches and electrical fittings."},
            {"Plumbing Materials","plumbing-materials","Pipes, valves and plumbing fixtures."},
            {"Roofing Materials","roofing-materials","Roof sheets, waterproofing and accessories."}
        };
        for (String[] item: categoryData) { Category c=new Category(); c.setName(item[0]); c.setSlug(item[1]); c.setDescription(item[2]); c.setActive(true); cats.put(item[0],categories.save(c)); }
        AppUser admin=createUser("BuildKart Administrator","admin@buildkart.local","9000000001",Role.ADMIN);
        AppUser buyer1=createUser("Aarav Sharma","buyer@buildkart.local","9000000002",Role.BUYER);
        AppUser buyer2=createUser("Isha Patil","buyer2@buildkart.local","9000000003",Role.BUYER);
        AppUser seller1=createSeller("Omkar Build Supply","seller@buildkart.local","9000000004","Pune","Maharashtra",ApprovalStatus.APPROVED);
        AppUser seller2=createSeller("Deccan Materials Co.","deccan@buildkart.local","9000000005","Pimpri-Chinchwad","Maharashtra",ApprovalStatus.APPROVED);
        AppUser seller3=createSeller("Western Stone & Steel","western@buildkart.local","9000000006","Chhatrapati Sambhajinagar","Maharashtra",ApprovalStatus.APPROVED);
        createSeller("Shree Sai Traders","pending@buildkart.local","9000000007","Nashik","Maharashtra",ApprovalStatus.PENDING);

        Product p1=product(seller1,cats.get("Cement"),"OPC 53 Grade Cement","Premium-grade cement for RCC and structural work.","BuildPro",390,"BAG",500,"Pune");
        Product p2=product(seller2,cats.get("Cement"),"PPC Cement 50kg","Fly-ash blended cement for durable masonry.","DeccanBuild",355,"BAG",800,"Pimpri-Chinchwad");
        Product p3=product(seller3,cats.get("Steel"),"TMT Steel Bar 12mm","Ribbed reinforcement bar for concrete structures.","Apex Steel",68,"KG",2500,"Chhatrapati Sambhajinagar");
        Product p4=product(seller1,cats.get("Steel"),"TMT Steel Bar 10mm","High-strength reinforcement steel.","BuildPro",66,"KG",1800,"Pune");
        Product p5=product(seller2,cats.get("Sand"),"Washed River Sand","Washed sand suitable for concrete and plaster.","Natural",5200,"BRASS",25,"Pimpri-Chinchwad");
        Product p6=product(seller3,cats.get("Bricks"),"Fly Ash Bricks","Uniform fly-ash bricks with consistent dimensions.","EcoBlock",9,"PIECE",15000,"Chhatrapati Sambhajinagar");
        Product p7=product(seller1,cats.get("Tiles"),"Porcelain Floor Tile 600x600","Durable matte-finish floor tile.","Terra",72,"SQFT",900,"Pune");
        Product p8=product(seller2,cats.get("Aggregate"),"20mm Crushed Aggregate","Clean graded aggregate for concrete work.","QuarryOne",1450,"TON",75,"Pimpri-Chinchwad");
        Product p9=product(seller3,cats.get("Paints"),"Exterior Weather Coat","Weather-resistant exterior wall coating.","ColorNest",2450,"BUCKET",110,"Chhatrapati Sambhajinagar");
        Product p10=product(seller1,cats.get("Electrical Materials"),"FR House Wire 2.5 sq mm","Flame-retardant copper wire for house wiring.","VoltSafe",1850,"COIL",50,"Pune");
        product(seller2,cats.get("Plumbing Materials"),"PVC Pipe 4 inch","Pressure-rated PVC pipe for drainage systems.","FlowLine",490,"LENGTH",240,"Pimpri-Chinchwad");
        product(seller3,cats.get("Roofing Materials"),"Pre-coated Roofing Sheet","Corrosion-resistant roofing sheet for sheds.","RoofMax",118,"SQFT",1000,"Chhatrapati Sambhajinagar");

        QuoteRequest r1=request(buyer1,cats.get("Cement"),"Cement",100,"BAG","Pune","Baner, Pune","Required for house construction.");
        QuoteRequest r2=request(buyer1,cats.get("Steel"),"TMT Steel Bar 12mm",750,"KG","Pune","Wakad, Pune","Please quote delivery and unloading separately.");
        QuoteRequest r3=request(buyer2,cats.get("Sand"),"Washed River Sand",10,"BRASS","Pimpri-Chinchwad","Ravet","Washed sand required for slab work.");
        addQuote(r1,seller1,p1,382,650,2,"Price valid for seven days."); addQuote(r1,seller2,p2,360,900,3,"Bulk supply available.");
        addQuote(r2,seller3,p3,67,1200,4,"Delivery can be scheduled after confirmation.");
        addQuote(r3,seller2,p5,5100,500,2,"Washed material with dispatch slip.");
        r1.setStatus(RequestStatus.QUOTED); r2.setStatus(RequestStatus.QUOTED); r3.setStatus(RequestStatus.QUOTED);
    }
    private AppUser createUser(String name,String email,String phone,Role role) {
        AppUser u=new AppUser(); u.setFullName(name); u.setEmail(email); u.setPhone(phone); u.setRole(role); u.setPasswordHash(encoder.encode("BuildKart@123")); u.setEnabled(true); return users.save(u);
    }
    private AppUser createSeller(String business,String email,String phone,String city,String state,ApprovalStatus status) {
        AppUser u=createUser(business+" Owner",email,phone,Role.SELLER); SellerProfile p=new SellerProfile(); p.setUser(u); p.setBusinessName(business);
        p.setDescription("Construction material supplier serving local contractors and homeowners."); p.setBusinessAddress("Main business district, "+city);
        p.setCity(city); p.setState(state); p.setApprovalStatus(status); sellers.save(p); return u;
    }
    private Product product(AppUser seller,Category category,String name,String description,String brand,double price,String unit,double qty,String city) {
        Product p=new Product(); p.setSeller(seller); p.setCategory(category); p.setProductName(name); p.setDescription(description); p.setBrand(brand);
        p.setPrice(BigDecimal.valueOf(price)); p.setUnit(unit); p.setQuantity(BigDecimal.valueOf(qty)); p.setMinimumOrderQuantity(BigDecimal.ONE); p.setCity(city); p.setActive(true); return products.save(p);
    }
    private QuoteRequest request(AppUser buyer,Category cat,String name,double qty,String unit,String city,String address,String notes) {
        QuoteRequest r=new QuoteRequest(); r.setBuyer(buyer); r.setCategory(cat); r.setMaterialName(name); r.setRequestedQuantity(BigDecimal.valueOf(qty));
        r.setUnit(unit); r.setDeliveryCity(city); r.setDeliveryAddress(address); r.setAdditionalNotes(notes); r.setStatus(RequestStatus.OPEN); return requests.save(r);
    }
    private void addQuote(QuoteRequest request,AppUser seller,Product product,double price,double delivery,int days,String message) {
        Quote q=new Quote(); q.setRequest(request); q.setSeller(seller); q.setProduct(product); q.setUnitPrice(BigDecimal.valueOf(price));
        q.setDeliveryCharge(BigDecimal.valueOf(delivery)); q.setEstimatedDeliveryDays(days); q.setDescription(message); q.setStatus(QuoteStatus.PENDING); quotes.save(q);
    }
}
