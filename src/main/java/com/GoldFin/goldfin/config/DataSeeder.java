package com.GoldFin.goldfin.config;

import com.GoldFin.goldfin.entity.Category;
import com.GoldFin.goldfin.entity.Customer;
import com.GoldFin.goldfin.entity.JewelleryItem;
import com.GoldFin.goldfin.entity.User;
import com.GoldFin.goldfin.enums.Purity;
import com.GoldFin.goldfin.enums.Role;
import com.GoldFin.goldfin.repository.CategoryRepository;
import com.GoldFin.goldfin.repository.CustomerRepository;
import com.GoldFin.goldfin.repository.JewelleryItemRepository;
import com.GoldFin.goldfin.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

/**
 * Seeds a default admin user and a small amount of demo data on first startup.
 */
@Component
@Profile("!test")
public class DataSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);

    private final UserRepository userRepository;
    private final CategoryRepository categoryRepository;
    private final JewelleryItemRepository itemRepository;
    private final CustomerRepository customerRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${goldfin.seed.enabled:true}")
    private boolean seedEnabled;
    @Value("${goldfin.seed.admin.username}")
    private String adminUsername;
    @Value("${goldfin.seed.admin.password}")
    private String adminPassword;
    @Value("${goldfin.seed.admin.email}")
    private String adminEmail;

    public DataSeeder(UserRepository userRepository, CategoryRepository categoryRepository,
                      JewelleryItemRepository itemRepository, CustomerRepository customerRepository,
                      PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.categoryRepository = categoryRepository;
        this.itemRepository = itemRepository;
        this.customerRepository = customerRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        if (!seedEnabled) {
            return;
        }
        seedAdmin();
        seedDemoData();
    }

    private void seedAdmin() {
        if (userRepository.existsByUsername(adminUsername)) {
            return;
        }
        User admin = new User();
        admin.setUsername(adminUsername);
        admin.setPassword(passwordEncoder.encode(adminPassword));
        admin.setFullName("System Administrator");
        admin.setEmail(adminEmail);
        admin.setRole(Role.ADMIN);
        admin.setEnabled(true);
        userRepository.save(admin);
        log.info("==> Seeded default admin user: {} / {}", adminUsername, adminPassword);
    }

    private void seedDemoData() {
        if (categoryRepository.count() > 0) {
            return;
        }
        Category rings = newCategory("Rings", "Finger rings");
        Category chains = newCategory("Chains", "Gold chains");
        Category bangles = newCategory("Bangles", "Bangles & bracelets");
        categoryRepository.save(rings);
        categoryRepository.save(chains);
        categoryRepository.save(bangles);

        itemRepository.save(newItem("Gold Ring 22K", rings, "GR-001", new BigDecimal("5.500"), new BigDecimal("32000"), 10));
        itemRepository.save(newItem("Gold Chain 22K", chains, "GC-001", new BigDecimal("12.250"), new BigDecimal("71000"), 5));
        itemRepository.save(newItem("Gold Bangle 22K", bangles, "GB-001", new BigDecimal("18.000"), new BigDecimal("104000"), 1));

        customerRepository.save(newCustomer("Ravi Kumar", "9876543210", "ravi@example.com"));
        customerRepository.save(newCustomer("Priya Sharma", "9876501234", "priya@example.com"));

        log.info("==> Seeded demo categories, items and customers");
    }

    private Category newCategory(String name, String desc) {
        Category c = new Category();
        c.setName(name);
        c.setDescription(desc);
        return c;
    }

    private JewelleryItem newItem(String name, Category cat, String sku, BigDecimal netWeight, BigDecimal price, int qty) {
        JewelleryItem i = new JewelleryItem();
        i.setName(name);
        i.setCategory(cat);
        i.setSku(sku);
        i.setBarcode(sku);
        i.setPurity(Purity.K22);
        i.setNetWeight(netWeight);
        i.setGrossWeight(netWeight);
        i.setSellingPrice(price);
        i.setPurchaseCost(price.multiply(new BigDecimal("0.92")));
        i.setStockQuantity(qty);
        i.setLowStockThreshold(2);
        i.setLocation("Showcase A");
        return i;
    }

    private Customer newCustomer(String name, String mobile, String email) {
        Customer c = new Customer();
        c.setName(name);
        c.setMobile(mobile);
        c.setEmail(email);
        return c;
    }
}
