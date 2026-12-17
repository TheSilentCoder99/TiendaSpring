package com.sepulveda.tienda.config;

import com.sepulveda.tienda.model.*;
import com.sepulveda.tienda.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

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
        // 1. Crear roles (ADMIN, GESTOR, CLIENTE) y guardarlos para poder asignarlos a los usuarios

        Role rolAdmin = new Role();
        rolAdmin.setName(Role.RolNombre.ADMIN);

        Role rolGestor = new Role();
        rolGestor.setName(Role.RolNombre.GESTOR);

        Role rolCliente = new Role();
        rolCliente.setName(Role.RolNombre.CLIENTE);
        roleRepository.saveAll(List.of(rolAdmin, rolGestor, rolCliente));

        // 2. Crear usuarios admin, gestor, cliente con passwordEncoder.encode("...")
        AppUser admin = new AppUser();
        admin.setUsername("admin");
        admin.setEmail("admin@tienda.local");
        admin.setPassword(passwordEncoder.encode("123456"));
        admin.setRoles(Set.of(rolAdmin));

        AppUser gestor = new AppUser();
        gestor.setUsername("gestor");
        gestor.setEmail("gestor@tienda.local");
        gestor.setPassword(passwordEncoder.encode("123456"));
        gestor.setRoles(Set.of(rolGestor));

        AppUser cliente = new AppUser();
        cliente.setUsername("cliente");
        cliente.setEmail("cliente@tienda.local");
        cliente.setPassword(passwordEncoder.encode("123456"));
        cliente.setRoles(Set.of(rolCliente));
        appUserRepository.saveAll(List.of(admin, gestor, cliente));

        // 3. Crear >= 4 categorías
        Category catRopa = new Category();
        catRopa.setName("Ropa");

        Category catCalzado = new Category();
        catCalzado.setName("Calzado");

        Category catAccesorios = new Category();
        catAccesorios.setName("Accesorios");

        Category catDeporte = new Category();
        catDeporte.setName("Deporte");

//        Se guardan
        List<Category> categorias = categoryRepository.saveAll(
                List.of(catRopa, catCalzado, catAccesorios, catDeporte)
        );

        // 5. Crear >= 2 pedidos para cliente usando order.addItem(...) y orderRepository.save(...)

    }

    //        Creando las marcas
//    Creo y guardo una lista de marcas
    private List<Brand> crearMarcas() {
        List<Brand> brands = List.of(
                buildBrand("SepulvedaWear", "España"),
                buildBrand("NordicStep", "Suecia"),
                buildBrand("VeloceSport", "Italia"),
                buildBrand("AtlasGear", "Alemania")
        );
        return brandRepository.saveAll(brands);
    }

//    Mtodo para construir marcas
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

//    Creo los productos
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
                buildProduct("Mochila Urbana", "Compartimento portátil 15\"", "49.00", 14,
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
}

