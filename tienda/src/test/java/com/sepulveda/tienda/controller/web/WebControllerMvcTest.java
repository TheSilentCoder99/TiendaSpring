package com.sepulveda.tienda.controller.web;

import com.sepulveda.tienda.config.SecurityConfig;
import com.sepulveda.tienda.exception.WebExceptionHandler;
import com.sepulveda.tienda.model.AppUser;
import com.sepulveda.tienda.model.Brand;
import com.sepulveda.tienda.model.Order;
import com.sepulveda.tienda.model.Role;
import com.sepulveda.tienda.service.AppUserService;
import com.sepulveda.tienda.service.BrandService;
import com.sepulveda.tienda.service.CategoryService;
import com.sepulveda.tienda.service.OrderService;
import com.sepulveda.tienda.service.ProductService;
import com.sepulveda.tienda.service.RoleService;
import com.sepulveda.tienda.service.TagService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Set;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@WebMvcTest(controllers = {
        HomeController.class,
        AuthController.class,
        BrandController.class,
        CategoryController.class,
        TagController.class,
        ProductController.class,
        OrderController.class,
        UserAdminController.class
}, properties = {
        "DB_USERNAME=test",
        "DB_PASSWORD=test",
        "ADMIN_EMAIL=admin@tienda.local",
        "ADMIN_PASSWORD=admin123",
        "GESTOR_EMAIL=gestor@tienda.local",
        "GESTOR_PASSWORD=gestor123",
        "CUSTOMER_PASSWORD=cliente123"
})
@Import({SecurityConfig.class, WebExceptionHandler.class})
class WebControllerMvcTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AppUserService userService;

    @MockitoBean
    private BrandService brandService;

    @MockitoBean
    private CategoryService categoryService;

    @MockitoBean
    private TagService tagService;

    @MockitoBean
    private ProductService productService;

    @MockitoBean
    private OrderService orderService;

    @MockitoBean
    private RoleService roleService;

    @Test
    void homeAndLoginPagesArePublic() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(view().name("index"));

        mockMvc.perform(get("/login"))
                .andExpect(status().isOk())
                .andExpect(view().name("auth/login"));

        mockMvc.perform(get("/registro"))
                .andExpect(status().isOk())
                .andExpect(view().name("auth/registro"))
                .andExpect(model().attributeExists("usuario"));
    }

    @Test
    void brandSearchRendersTheQueryAndSearchControls() throws Exception {
        when(brandService.buscar(null, "Acme")).thenReturn(List.of());

        mockMvc.perform(get("/brands").param("q", "Acme"))
                .andExpect(status().isOk())
                .andExpect(view().name("brands/list"))
                .andExpect(model().attribute("q", "Acme"))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("name=\"q\"")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("value=\"Acme\"")));

        verify(brandService).buscar(null, "Acme");
    }

    @Test
    void categoryAndTagSearchPagesRetainTheSearchText() throws Exception {
        when(categoryService.buscar(null, "ropa")).thenReturn(List.of());
        when(tagService.buscar("rebaja")).thenReturn(List.of());

        mockMvc.perform(get("/categories").param("q", "ropa"))
                .andExpect(status().isOk())
                .andExpect(view().name("categories/list"))
                .andExpect(model().attribute("q", "ropa"))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("value=\"ropa\"")));
        mockMvc.perform(get("/tags").param("q", "rebaja"))
                .andExpect(status().isOk())
                .andExpect(view().name("tags/list"))
                .andExpect(model().attribute("q", "rebaja"))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("value=\"rebaja\"")));

        verify(categoryService).buscar(null, "ropa");
        verify(tagService).buscar("rebaja");
    }

    @Test
    void productFiltersArePassedToServiceAndKeptInModel() throws Exception {
        when(productService.buscar(3L, 4L, "camisa")).thenReturn(List.of());
        when(categoryService.findAll()).thenReturn(List.of());
        when(brandService.findAll()).thenReturn(List.of());

        mockMvc.perform(get("/products")
                        .param("brandId", "3")
                        .param("categoryId", "4")
                        .param("q", "camisa"))
                .andExpect(status().isOk())
                .andExpect(view().name("products/list"))
                .andExpect(model().attribute("selectedBrandId", 3L))
                .andExpect(model().attribute("selectedCategoryId", 4L))
                .andExpect(model().attribute("q", "camisa"));

        verify(productService).buscar(3L, 4L, "camisa");
    }

    @Test
    void productCreationPageRequiresManagerOrAdminRole() throws Exception {
        mockMvc.perform(get("/products/nuevo"))
                .andExpect(status().is3xxRedirection());

        when(categoryService.findAll()).thenReturn(List.of());
        when(brandService.findAll()).thenReturn(List.of());
        when(tagService.findAll()).thenReturn(List.of());

        mockMvc.perform(get("/products/nuevo").with(user("gestor").roles("GESTOR")))
                .andExpect(status().isOk())
                .andExpect(view().name("products/form"));
    }

    @Test
    void brandFormValidationRequiresCountryBeforeSaving() throws Exception {
        mockMvc.perform(post("/brands/guardar")
                        .with(user("gestor").roles("GESTOR"))
                        .with(csrf())
                        .param("name", "Marca sin país"))
                .andExpect(status().isOk())
                .andExpect(view().name("brands/form"))
                .andExpect(model().attributeHasFieldErrors("brand", "country"));

        verify(brandService, never()).save(any(Brand.class));
    }

    @Test
    void validBrandSubmissionRedirectsAndSetsSuccessMessage() throws Exception {
        mockMvc.perform(post("/brands/guardar")
                        .with(user("gestor").roles("GESTOR"))
                        .with(csrf())
                        .param("name", "Marca válida")
                        .param("country", "España"))
                .andExpect(status().is3xxRedirection())
                .andExpect(view().name("redirect:/brands"))
                .andExpect(flash().attribute("mensajeExito", "Marca guardada correctamente."));

        verify(brandService).save(any(Brand.class));
    }

    @Test
    void customerCannotAccessAdministrationAndAdminCan() throws Exception {
        mockMvc.perform(get("/admin/users").with(user("cliente").roles("CLIENTE")))
                .andExpect(status().isForbidden());

        when(userService.findAll()).thenReturn(List.of());
        mockMvc.perform(get("/admin/users").with(user("admin").roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/users/list"));
    }

    @Test
    void customerCannotChangeOrderStatus() throws Exception {
        mockMvc.perform(post("/pedidos/12/estado")
                        .with(user("cliente").roles("CLIENTE"))
                        .with(csrf())
                        .param("status", "SHIPPED"))
                .andExpect(status().isForbidden());

        verifyNoInteractions(orderService);
    }

    @Test
    void managerCanChangeOrderStatus() throws Exception {
        AppUser manager = userWithRole("gestor", 7L, Role.RolNombre.GESTOR);
        when(userService.findByUsername("gestor")).thenReturn(manager);
        when(orderService.findById(12L)).thenReturn(new Order());

        mockMvc.perform(post("/pedidos/12/estado")
                        .with(user("gestor").roles("GESTOR"))
                        .with(csrf())
                        .param("status", "SHIPPED"))
                .andExpect(status().is3xxRedirection())
                .andExpect(view().name("redirect:/pedidos/12"));

        verify(orderService).cambiarEstado(12L, Order.Status.SHIPPED);
    }

    @Test
    void customerAndAdminCancellationUseTheirOwnServiceOperations() throws Exception {
        when(userService.findByUsername("cliente"))
                .thenReturn(userWithRole("cliente", 8L, Role.RolNombre.CLIENTE));
        when(userService.findByUsername("admin"))
                .thenReturn(userWithRole("admin", 9L, Role.RolNombre.ADMIN));

        mockMvc.perform(post("/pedidos/12/cancelar")
                        .with(user("cliente").roles("CLIENTE"))
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(view().name("redirect:/pedidos/mis"));
        mockMvc.perform(post("/pedidos/13/cancelar")
                        .with(user("admin").roles("ADMIN"))
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(view().name("redirect:/pedidos"));

        verify(orderService).cancelarPedidoPropio(12L, 8L);
        verify(orderService).cancelarPedidoComoAdmin(13L);
    }

    private AppUser userWithRole(String username, Long id, Role.RolNombre roleName) {
        Role role = new Role();
        role.setName(roleName);
        AppUser user = new AppUser();
        user.setUsername(username);
        user.setId(id);
        user.setRoles(Set.of(role));
        return user;
    }
}