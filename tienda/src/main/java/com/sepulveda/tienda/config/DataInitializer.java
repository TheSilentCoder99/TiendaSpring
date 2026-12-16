package com.sepulveda.tienda.config;

import com.sepulveda.tienda.model.*;
import com.sepulveda.tienda.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class DataInitializer implements CommandLineRunner {

    private final RoleRepository roleRepository;
    private final AppUserRepository appUserRepository;
    private final CategoryRepository categoryRepository;
    private final BrandRepository brandRepository;
    private final TagRepository tagRepository;
    private final ProductRepository productRepository;
    private final OrderRepository orderRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(RoleRepository roleRepository,
                           AppUserRepository appUserRepository,
                           CategoryRepository categoryRepository,
                           BrandRepository brandRepository,
                           TagRepository tagRepository,
                           ProductRepository productRepository,
                           OrderRepository orderRepository,
                           PasswordEncoder passwordEncoder) {
        this.roleRepository = roleRepository;
        this.appUserRepository = appUserRepository;
        this.categoryRepository = categoryRepository;
        this.brandRepository = brandRepository;
        this.tagRepository = tagRepository;
        this.productRepository = productRepository;
        this.orderRepository = orderRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (roleRepository.count() > 0 || appUserRepository.count() > 0) {
            return;
        }
        // 1. Crear roles (ADMIN, GESTOR, CLIENTE) y guardarlos
        // 2. Crear usuarios admin, gestor, cliente con passwordEncoder.encode("...")
        // 3. Crear >= 4 categorías, >= 4 marcas, >= 6 etiquetas
        // 4. Crear >= 12 productos con categoría, marca y etiquetas
        // 5. Crear >= 2 pedidos para cliente usando order.addItem(...) y orderRepository.save(...)
    }
}