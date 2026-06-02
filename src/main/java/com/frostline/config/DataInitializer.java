package com.frostline.config;

import com.frostline.entity.*;
import com.frostline.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements CommandLineRunner {

    private final UserRepository     userRepository;
    private final ProductRepository  productRepository;
    private final CustomerRepository customerRepository;
    private final PasswordEncoder    passwordEncoder;

    @Override
    public void run(String... args) {
        System.out.println("========================================");
        System.out.println("   FROSTLINE — SEEDING INITIAL DATA");
        System.out.println("========================================");
        seedAdmin();
        seedProducts();
        seedSampleCustomer();
        System.out.println("========================================");
    }

    private void seedAdmin() {
        if (userRepository.existsByEmail("admin@frostline.com")) {
            System.out.println("ℹ Admin already exists — skipping");
            return;
        }
        User admin = User.builder()
                .email("admin@frostline.com")
                .password(passwordEncoder.encode("admin123"))
                .role(User.Role.ADMIN)
                .active(true)
                .build();
        userRepository.save(admin);
        System.out.println("✅ Admin created");
        System.out.println("   Email   : admin@frostline.com");
        System.out.println("   Password: admin123");
    }

    private void seedProducts() {
        if (productRepository.count() > 0) {
            System.out.println("ℹ Products already exist — skipping");
            return;
        }
        List<Product> products = List.of(
            Product.builder().name("Tiger Prawns").category(Product.Category.SEAFOOD)
                .pricePerKg(new BigDecimal("250")).stockQty(new BigDecimal("450"))
                .reorderLevel(new BigDecimal("100")).description("Fresh frozen tiger prawns").build(),

            Product.builder().name("Chicken Legs").category(Product.Category.POULTRY)
                .pricePerKg(new BigDecimal("245")).stockQty(new BigDecimal("620"))
                .reorderLevel(new BigDecimal("150")).description("Grade A frozen chicken legs").build(),

            Product.builder().name("Mixed Vegetables").category(Product.Category.VEGETABLES)
                .pricePerKg(new BigDecimal("82")).stockQty(new BigDecimal("800"))
                .reorderLevel(new BigDecimal("200")).description("Carrot, beans, peas, corn mix").build(),

            Product.builder().name("Basa Fillets").category(Product.Category.SEAFOOD)
                .pricePerKg(new BigDecimal("180")).stockQty(new BigDecimal("48"))
                .reorderLevel(new BigDecimal("80")).description("Boneless basa fish fillets").build(),

            Product.builder().name("Mutton Pieces").category(Product.Category.MEAT)
                .pricePerKg(new BigDecimal("580")).stockQty(new BigDecimal("210"))
                .reorderLevel(new BigDecimal("60")).description("Fresh frozen mutton curry cut").build(),

            Product.builder().name("Spinach Blanched").category(Product.Category.VEGETABLES)
                .pricePerKg(new BigDecimal("65")).stockQty(new BigDecimal("22"))
                .reorderLevel(new BigDecimal("50")).description("Pre-blanched frozen spinach").build()
        );
        productRepository.saveAll(products);
        System.out.println("✅ " + products.size() + " sample products created");
    }

    private void seedSampleCustomer() {
        if (customerRepository.count() > 0) {
            System.out.println("ℹ Customers already exist — skipping");
            return;
        }
        Customer customer = Customer.builder()
                .businessName("Spice Garden Restaurant")
                .type(Customer.CustomerType.RESTAURANT)
                .contactPerson("Ravi Kumar")
                .phone("9876543210")
                .email("ravi@spicegarden.com")
                .city("Chennai")
                .address("12 Anna Nagar, Chennai - 600040")
                .active(true)
                .build();
        Customer saved = customerRepository.save(customer);

        if (!userRepository.existsByEmail("ravi@spicegarden.com")) {
            User customerUser = User.builder()
                    .email("ravi@spicegarden.com")
                    .password(passwordEncoder.encode("customer123"))
                    .role(User.Role.CUSTOMER)
                    .customer(saved)
                    .active(true)
                    .build();
            userRepository.save(customerUser);
        }
        System.out.println("✅ Sample customer created");
        System.out.println("   Email   : ravi@spicegarden.com");
        System.out.println("   Password: customer123");
    }
}
