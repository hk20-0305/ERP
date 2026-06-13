package com.shivfurniture.erp.service;

import com.shivfurniture.erp.model.*;
import com.shivfurniture.erp.repository.BoMRepository;
import com.shivfurniture.erp.repository.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;

@Service
public class SeedService implements CommandLineRunner {

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private BoMRepository bomRepository;

    @Autowired
    private com.shivfurniture.erp.repository.UserRepository userRepository;

    @Autowired
    private com.shivfurniture.erp.repository.RoleRepository roleRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) throws Exception {
        seedRolesAndUsers();
        seedProducts();
    }

    private void seedRolesAndUsers() {
        if (roleRepository.count() > 0) return;

        // Create Roles
        for (Role.ERole r : Role.ERole.values()) {
            Role role = new Role();
            role.setName(r);
            roleRepository.save(role);
        }

        // Create an admin user
        if (!userRepository.existsByUsername("admin")) {
            User admin = new User();
            admin.setUsername("admin");
            admin.setEmail("admin@shivfurniture.com");
            admin.setPassword(passwordEncoder.encode("admin123"));

            Set<Role> roles = new HashSet<>();
            roleRepository.findByName(Role.ERole.ROLE_ADMIN).ifPresent(roles::add);
            admin.setRoles(roles);
            userRepository.save(admin);
            System.out.println("Admin user created: admin / admin123");
        }
    }

    private void seedProducts() {
        if (productRepository.count() > 0) return;

        // Raw Materials
        Product leg = new Product();
        leg.setName("Wooden Leg");
        leg.setDescription("Oak wood table leg");
        leg.setSalesPrice(BigDecimal.ZERO);
        leg.setCostPrice(new BigDecimal("200"));
        leg.setOnHandQuantity(500);
        leg.setReservedQuantity(0);
        leg.setProcurementStrategy(Product.ProcurementStrategy.MTS);
        leg.setProcurementType(Product.ProcurementType.PURCHASE);

        Product top = new Product();
        top.setName("Wooden Top");
        top.setDescription("Large oak table top");
        top.setSalesPrice(BigDecimal.ZERO);
        top.setCostPrice(new BigDecimal("1200"));
        top.setOnHandQuantity(100);
        top.setReservedQuantity(0);
        top.setProcurementStrategy(Product.ProcurementStrategy.MTS);
        top.setProcurementType(Product.ProcurementType.PURCHASE);

        Product screw = new Product();
        screw.setName("Screw");
        screw.setDescription("Industrial grade screw M6");
        screw.setSalesPrice(BigDecimal.ZERO);
        screw.setCostPrice(new BigDecimal("5"));
        screw.setOnHandQuantity(5000);
        screw.setReservedQuantity(0);
        screw.setProcurementStrategy(Product.ProcurementStrategy.MTS);
        screw.setProcurementType(Product.ProcurementType.PURCHASE);

        productRepository.save(leg);
        productRepository.save(top);
        productRepository.save(screw);

        // Finished Good
        Product table = new Product();
        table.setName("Wooden Table");
        table.setDescription("Premium Oak Dining Table");
        table.setSalesPrice(new BigDecimal("15000"));
        table.setCostPrice(new BigDecimal("8000"));
        table.setOnHandQuantity(10);
        table.setReservedQuantity(0);
        table.setProcurementStrategy(Product.ProcurementStrategy.MTO);
        table.setProcurementType(Product.ProcurementType.MANUFACTURING);
        productRepository.save(table);

        // BoM for Wooden Table
        BoM tableBom = new BoM();
        tableBom.setProduct(table);
        tableBom.setItems(new ArrayList<>());

        BoMItem legItem = new BoMItem();
        legItem.setBom(tableBom);
        legItem.setComponent(leg);
        legItem.setQuantity(4);
        tableBom.getItems().add(legItem);

        BoMItem topItem = new BoMItem();
        topItem.setBom(tableBom);
        topItem.setComponent(top);
        topItem.setQuantity(1);
        tableBom.getItems().add(topItem);

        BoMItem screwItem = new BoMItem();
        screwItem.setBom(tableBom);
        screwItem.setComponent(screw);
        screwItem.setQuantity(24);
        tableBom.getItems().add(screwItem);

        bomRepository.save(tableBom);

        System.out.println("✅ Seed data loaded: Products and BoM for Wooden Table created.");
    }
}
