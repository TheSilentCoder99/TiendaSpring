package com.sepulveda.tienda.controller.api;

import com.sepulveda.tienda.config.SecurityConfig;
import com.sepulveda.tienda.exception.ApiExceptionHandler;
import com.sepulveda.tienda.exception.ResourceNotFoundException;
import com.sepulveda.tienda.model.Brand;
import com.sepulveda.tienda.model.Category;
import com.sepulveda.tienda.model.Product;
import com.sepulveda.tienda.model.Tag;
import com.sepulveda.tienda.service.BrandService;
import com.sepulveda.tienda.service.CategoryService;
import com.sepulveda.tienda.service.ProductService;
import com.sepulveda.tienda.service.TagService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = {
        ApiBrandController.class,
        ApiCategoryController.class,
        ApiProductController.class,
        ApiTagController.class
}, properties = {
        "DB_USERNAME=test",
        "DB_PASSWORD=test",
        "ADMIN_EMAIL=admin@tienda.local",
        "ADMIN_PASSWORD=admin123",
        "GESTOR_EMAIL=gestor@tienda.local",
        "GESTOR_PASSWORD=gestor123",
        "CUSTOMER_PASSWORD=cliente123"
})
@Import({SecurityConfig.class, ApiExceptionHandler.class})
class ApiControllerMvcTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private BrandService brandService;

    @MockitoBean
    private CategoryService categoryService;

    @MockitoBean
    private ProductService productService;

    @MockitoBean
    private TagService tagService;

    @Test
    void publicApiListsBrandsCategoriesAndTagsAsJson() throws Exception {
        Brand brand = new Brand();
        brand.setName("Acme");
        brand.setCountry("España");
        Category category = new Category();
        category.setName("Accesorios");
        Tag tag = new Tag();
        tag.setName("Oferta");
        when(brandService.findAll()).thenReturn(List.of(brand));
        when(categoryService.findAll()).thenReturn(List.of(category));
        when(tagService.findAll()).thenReturn(List.of(tag));

        mockMvc.perform(get("/api/brands"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Acme"))
                .andExpect(jsonPath("$[0].country").value("España"));
        mockMvc.perform(get("/api/categories"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Accesorios"));
        mockMvc.perform(get("/api/tags"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Oferta"));
    }

    @Test
    void productApiPassesFiltersAndReturnsJson() throws Exception {
        Product product = new Product();
        product.setName("Teclado");
        product.setPrice(new BigDecimal("19.99"));
        when(productService.buscar(2L, 3L, "teclado")).thenReturn(List.of(product));

        mockMvc.perform(get("/api/products")
                        .param("brandId", "2")
                        .param("categoryId", "3")
                        .param("q", "teclado"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Teclado"))
                .andExpect(jsonPath("$[0].price").value(19.99));

        verify(productService).buscar(2L, 3L, "teclado");
    }

    @Test
    void categoryDetailAndProductsRoutesReturnTheirResources() throws Exception {
        Category category = new Category();
        category.setId(5L);
        category.setName("Accesorios");
        Product product = new Product();
        product.setName("Ratón");
        when(categoryService.findById(5L)).thenReturn(category);
        when(productService.findByCategoryId(5L)).thenReturn(List.of(product));

        mockMvc.perform(get("/api/categories/5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Accesorios"));
        mockMvc.perform(get("/api/categories/5/products"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Ratón"));

        verify(productService).findByCategoryId(5L);
    }

    @Test
    void invalidParameterAndMissingProductReturnStructuredErrors() throws Exception {
        mockMvc.perform(get("/api/products").param("categoryId", "no-es-numero"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.estado").value(400))
                .andExpect(jsonPath("$.titulo").value("Parámetro inválido"));

        when(productService.findById(404L))
                .thenThrow(new ResourceNotFoundException("Producto", 404L));
        mockMvc.perform(get("/api/products/404"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.estado").value(404))
                .andExpect(jsonPath("$.titulo").value("Recurso no encontrado"));
    }

    @Test
    void apiRejectsWriteRequests() throws Exception {
        mockMvc.perform(post("/api/products")
                        .with(user("cliente").roles("CLIENTE"))
                        .with(csrf()))
                .andExpect(status().isForbidden());
    }
}