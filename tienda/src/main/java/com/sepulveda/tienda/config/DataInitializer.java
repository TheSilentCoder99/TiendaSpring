package com.sepulveda.tienda.config;

import com.sepulveda.tienda.dto.ItemPedidoRequest;
import com.sepulveda.tienda.model.*;
import com.sepulveda.tienda.repository.*;
import com.sepulveda.tienda.service.OrderService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.beans.factory.annotation.Value;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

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
    private final OrderService orderService;

    @Value("${app.seed.admin-password:}")
    private String adminPassword;

    @Value("${app.seed.manager-password:}")
    private String managerPassword;

    @Value("${app.seed.customer-password:}")
    private String customerPassword;

//    En esta clase puedo crear datos antes de que empiece la app
    public DataInitializer(RoleRepository roleRepository,
                           AppUserRepository appUserRepository,
                           CategoryRepository categoryRepository,
                           BrandRepository brandRepository,
                           TagRepository tagRepository,
                           ProductRepository productRepository,
                           OrderRepository orderRepository,
                           PasswordEncoder passwordEncoder, OrderService orderService) {
        this.roleRepository = roleRepository;
        this.appUserRepository = appUserRepository;
        this.categoryRepository = categoryRepository;
        this.brandRepository = brandRepository;
        this.tagRepository = tagRepository;
        this.productRepository = productRepository;
        this.orderRepository = orderRepository;
        this.passwordEncoder = passwordEncoder;
        this.orderService = orderService;
    }

    @Override
    @Transactional
    public void run(String... args) {
//        En run declaro todos los métodos que mas tarde creo debajo. Se van a iniciar y van a crear datos antes de que empiece la app.

        // 1. Roles y cuentas opcionales con contraseñas externas cifradas mediante BCrypt
        List<Role> roles = roleRepository.count() == 0
                ? crearRoles()
                : List.of(obtenerRol(Role.RolNombre.ADMIN), obtenerRol(Role.RolNombre.GESTOR), obtenerRol(Role.RolNombre.CLIENTE));
        AppUser cliente = crearUsuarios(roles);

        // No volver a insertar el catálogo si ya hay datos.
        if (categoryRepository.count() > 0 || brandRepository.count() > 0
                || tagRepository.count() > 0 || productRepository.count() > 0) {
            return;
        }

        if (!appUserRepository.existsByEmail("admin@test.com")) {

            AppUser adminUser = new AppUser();

            Role adminRol = roleRepository.findByName(Role.RolNombre.ADMIN)
                    .orElseThrow();

            adminUser.setUsername("Administrador");
            adminUser.setEmail("admin@test.com");
            adminUser.setPassword(passwordEncoder.encode("Admin123!"));
            adminUser.getRoles().add(adminRol);

            appUserRepository.save(adminUser);
        }

        // 2. Categorías, marcas y etiquetas
        List<Category> categorias = crearCategorias();
        List<Brand> marcas = crearMarcas();
        List<Tag> etiquetas = crearEtiquetas();

        // 3. Productos vinculados a categoría, marca y etiquetas
        List<Product> productos = crearProductos(categorias, marcas, etiquetas);

        // 4. Pedidos de ejemplo para el usuario "cliente"
        if (cliente != null) {
            crearPedidosEjemplo(cliente, productos);
        }
    }


    private List<Role> crearRoles() {
        Role rolAdmin = new Role();
        rolAdmin.setName(Role.RolNombre.ADMIN);


        Role rolGestor = new Role();
        rolGestor.setName(Role.RolNombre.GESTOR);

        Role rolCliente = new Role();
        rolCliente.setName(Role.RolNombre.CLIENTE);

        return roleRepository.saveAll(List.of(rolAdmin, rolGestor, rolCliente));
    }

    private Role obtenerRol(Role.RolNombre nombre) {
        return roleRepository.findByName(nombre)
                .orElseThrow(() -> new IllegalStateException("Falta el rol " + nombre + " en la base de datos."));
    }

    private AppUser crearUsuarios(List<Role> roles) {
        Role rolAdmin = roles.get(0);
        Role rolGestor = roles.get(1);
        Role rolCliente = roles.get(2);

        List<AppUser> users = new java.util.ArrayList<>();
        if (adminPassword != null && !adminPassword.isBlank()
                && appUserRepository.findByUsername("admin").isEmpty()) {
            users.add(crearUsuario("admin", "admin@tienda.local", adminPassword, rolAdmin));
        }
        if (managerPassword != null && !managerPassword.isBlank()
                && appUserRepository.findByUsername("gestor").isEmpty()) {
            users.add(crearUsuario("gestor", "gestor@tienda.local", managerPassword, rolGestor));
        }

        AppUser cliente = appUserRepository.findByUsername("cliente").orElse(null);
        if (customerPassword != null && !customerPassword.isBlank() && cliente == null) {
            cliente = crearUsuario("cliente", "cliente@tienda.local", customerPassword, rolCliente);
            users.add(cliente);
        }
        if (!users.isEmpty()) {
            appUserRepository.saveAll(users);
        }
        return cliente;
    }

    private AppUser crearUsuario(String username, String email, String rawPassword, Role role) {
        if (rawPassword.length() < 6) {
            throw new IllegalStateException("La contraseña configurada para " + username + " debe tener al menos 6 caracteres.");
        }
        AppUser user = new AppUser();
        user.setUsername(username);
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(rawPassword));
        user.setRoles(new HashSet<>(Set.of(role)));
        return user;
    }

    private List<Category> crearCategorias() {
        Category catRopa = new Category();
        catRopa.setName("Ropa");

        Category catCalzado = new Category();
        catCalzado.setName("Calzado");

        Category catAccesorios = new Category();
        catAccesorios.setName("Accesorios");

        Category catDeporte = new Category();
        catDeporte.setName("Deporte");

        return categoryRepository.saveAll(
                List.of(catRopa, catCalzado, catAccesorios, catDeporte)
        );
    }

    private List<Brand> crearMarcas() {
        List<Brand> brands = List.of(
                buildBrand("SepulvedaWear", "España"),
                buildBrand("NordicStep", "Suecia"),
                buildBrand("VeloceSport", "Italia"),
                buildBrand("AtlasGear", "Alemania")
        );
        return brandRepository.saveAll(brands);
    }

    private Brand buildBrand(String name, String country) {
        Brand brand = new Brand();
        brand.setName(name);
        brand.setCountry(country);
        return brand;
    }

    private List<Tag> crearEtiquetas() {
        List<Tag> tags = List.of(
                buildTag("Novedad"),
                buildTag("Oferta"),
                buildTag("TopVentas"),
                buildTag("Algodon"),
                buildTag("Invierno"),
                buildTag("EdicionLimitada")
        );
        return tagRepository.saveAll(tags);
    }

    private Tag buildTag(String name) {
        Tag tag = new Tag();
        tag.setName(name);
        return tag;
    }

    private List<Product> crearProductos(List<Category> categorias,
                                         List<Brand> marcas,
                                         List<Tag> etiquetas) {
        List<Product> productos = List.of(
                buildProduct("Camiseta Básica", "Camiseta de corte clásico", "19.99", 25,
                        categorias.get(0), marcas.get(0), Set.of(etiquetas.get(0), etiquetas.get(3))),
                buildProduct("Sudadera Capucha", "Sudadera interior perchado", "44.95", 15,
                        categorias.get(0), marcas.get(0), Set.of(etiquetas.get(2), etiquetas.get(4))),
                buildProduct("Pantalón Chino", "Tejido elástico diario", "39.50", 20,
                        categorias.get(0), marcas.get(3), Set.of(etiquetas.get(3))),
                buildProduct("Zapatillas Running", "Amortiguación para asfalto", "79.90", 12,
                        categorias.get(1), marcas.get(1), Set.of(etiquetas.get(0), etiquetas.get(2))),
                buildProduct("Botas Trekking", "Suela agarre en montaña", "95.00", 8,
                        categorias.get(1), marcas.get(1), Set.of(etiquetas.get(4), etiquetas.get(5))),
                buildProduct("Zapatillas Casual", "Uso urbano cómodo", "59.99", 18,
                        categorias.get(1), marcas.get(2), Set.of(etiquetas.get(1))),
                buildProduct("Mochila Urbana", "Compartimento portátil", "49.00", 14,
                        categorias.get(2), marcas.get(3), Set.of(etiquetas.get(2), etiquetas.get(5))),
                buildProduct("Gorra Técnica", "Transpirable y ligera", "16.50", 30,
                        categorias.get(2), marcas.get(2), Set.of(etiquetas.get(1), etiquetas.get(3))),
                buildProduct("Cinturón Cuero", "Hebilla metálica mate", "24.00", 22,
                        categorias.get(2), marcas.get(0), Set.of(etiquetas.get(5))),
                buildProduct("Malla Entreno", "Ajuste compresivo", "34.90", 16,
                        categorias.get(3), marcas.get(2), Set.of(etiquetas.get(0), etiquetas.get(2))),
                buildProduct("Chaqueta Cortavientos", "Protección frente al viento", "64.50", 10,
                        categorias.get(3), marcas.get(3), Set.of(etiquetas.get(4))),
                buildProduct("Botella Térmica", "Acero inoxidable 750 ml", "18.00", 40,
                        categorias.get(3), marcas.get(1), Set.of(etiquetas.get(0), etiquetas.get(1)))
        );
        return productRepository.saveAll(productos);
    }

    private Product buildProduct(String name,
                                 String description,
                                 String price,
                                 int stock,
                                 Category category,
                                 Brand brand,
                                 Set<Tag> tags) {
        Product product = new Product();
        product.setName(name);
        product.setDescription(description);
        product.setPrice(new BigDecimal(price));
        product.setStock(stock);
        product.setCategory(category);
        product.setBrand(brand);
        product.setTags(new HashSet<>(tags));
        return product;
    }

    private void crearPedidosEjemplo(AppUser cliente, List<Product> productos){

//        Reutilizo lógica implementada en el service para crear un pedido y crearle y añadirle líneas de pedido

        Order pedido1 = orderService.create(
                cliente.getId(),
                Set.of(
                        new ItemPedidoRequest(productos.get(0).getId(), 5),
                        new ItemPedidoRequest(productos.get(0).getId(), 3)
                )
        );

        Order pedido2 = orderService.create(
                cliente.getId(),
                Set.of(
                        new ItemPedidoRequest(productos.get(0).getId(), 8)
                )
        );
        pedido2.setStatus(Order.Status.CONFIRMED);
        orderRepository.save(pedido2);
    }

}