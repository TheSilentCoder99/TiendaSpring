package com.sepulveda.tienda.config;

import com.sepulveda.tienda.dto.ItemPedidoRequest;
import com.sepulveda.tienda.model.*;
import com.sepulveda.tienda.repository.*;
import com.sepulveda.tienda.service.OrderService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;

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
        // Evita duplicar datos si ya hay roles o usuarios cargados
        if (roleRepository.count() > 0 || appUserRepository.count() > 0) {
            return;
        }
//        En run declaro todos los métodos que mas tarde creo debajo. Se van a iniciar y van a crear datos antes de que empiece la app.

        // 1. Roles y usuarios con contraseña cifrada mediante BCrypt

        List<Role> roles = crearRoles();
        AppUser cliente = crearUsuarios(roles);

        // 2. Categorías, marcas y etiquetas
        List<Category> categorias = crearCategorias();
        List<Brand> marcas = crearMarcas();
        List<Tag> etiquetas = crearEtiquetas();

        // 3. Productos vinculados a categoría, marca y etiquetas
        List<Product> productos = crearProductos(categorias, marcas, etiquetas);

        // 4. Pedidos de ejemplo para el usuario "cliente"
        crearPedidosEjemplo(cliente, productos);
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

    private AppUser crearUsuarios(List<Role> roles) {
        Role rolAdmin = roles.get(0);
        Role rolGestor = roles.get(1);
        Role rolCliente = roles.get(2);

        AppUser admin = new AppUser();
        admin.setUsername("admin");
        admin.setEmail("admin@tienda.local");
        admin.setPassword(passwordEncoder.encode("password"));
        admin.setRoles(new HashSet<>(Set.of(rolAdmin)));

        AppUser gestor = new AppUser();
        gestor.setUsername("gestor");
        gestor.setEmail("gestor@tienda.local");
        gestor.setPassword(passwordEncoder.encode("password"));
        gestor.setRoles(new HashSet<>(Set.of(rolGestor)));

        AppUser cliente = new AppUser();
        cliente.setUsername("cliente");
        cliente.setEmail("cliente@tienda.local");
        cliente.setPassword(passwordEncoder.encode("password"));
        cliente.setRoles(new HashSet<>(Set.of(rolCliente)));

        appUserRepository.saveAll(List.of(admin, gestor, cliente));
        return cliente;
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

        int indiceAleatorio = ThreadLocalRandom.current().nextInt(productos.size());

        Order pedido1 = orderService.create(
                cliente.getId(),
                Set.of(
                        new ItemPedidoRequest(productos.get(indiceAleatorio).getId(), 5),
                        new ItemPedidoRequest(productos.get(indiceAleatorio).getId(), 3)
                )
        );

        Order pedido2 = orderService.create(
                cliente.getId(),
                Set.of(
                        new ItemPedidoRequest(productos.get(indiceAleatorio).getId(), 8)
                )
        );
        pedido2.setStatus(Order.Status.CONFIRMED);
        orderRepository.save(pedido2);
    }

}