package com.ecompilot.util;

import com.ecompilot.entity.Merchant;
import com.ecompilot.entity.User;
import com.ecompilot.repository.MerchantRepository;
import com.ecompilot.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final MerchantRepository merchantRepository;
    private final UserRepository userRepository;
    private final com.ecompilot.repository.WarehouseRepository warehouseRepository;
    private final com.ecompilot.repository.SupplierRepository supplierRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) throws Exception {
        if (merchantRepository.count() == 0) {
            Merchant merchant = Merchant.builder()
                    .storeName("Demo Store")
                    .ownerName("John Doe")
                    .email("demo@ecompilot.com")
                    .build();
            merchant = merchantRepository.save(merchant);
            final Merchant finalMerchant = merchant;

            // Seed Default Warehouse
            com.ecompilot.entity.Warehouse warehouse = com.ecompilot.entity.Warehouse.builder()
                    .merchant(merchant)
                    .name("Main Warehouse (Algiers)")
                    .address("Industrial Zone, Algiers")
                    .isDefault(true)
                    .build();
            warehouseRepository.save(warehouse);

            // Seed Supplier
            com.ecompilot.entity.Supplier supplier = com.ecompilot.entity.Supplier.builder()
                    .merchant(merchant)
                    .name("Global Sourcing Inc.")
                    .email("contact@globalsourcing.com")
                    .phone("+213 555 123 456")
                    .build();
            supplierRepository.save(supplier);

            User admin = User.builder()
                    .email("admin@ecompilot.com")
                    .passwordHash(passwordEncoder.encode("password"))
                    .fullName("App Admin")
                    .role("ADMIN")
                    .merchant(merchant)
                    .isActive(true)
                    .build();
            userRepository.save(admin);
            
            System.out.println(">>> SEEDED DEMO DATA: admin@ecompilot.com / password, Warehouse, Supplier");
        }
    }
}
