package com.sepulveda.tienda.controller.api;

import com.sepulveda.tienda.model.Category;
import com.sepulveda.tienda.model.Product;
import com.sepulveda.tienda.service.CategoryService;
import com.sepulveda.tienda.service.ProductService;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/categories")
public class ApiCategoryController {

    private final CategoryService categoryService;

    private final ProductService productService;

    public ApiCategoryController(CategoryService categoryService, ProductService productService){
        this.categoryService = categoryService;
        this.productService = productService;
    }

    @GetMapping
    public List<Category> listar() {
        return categoryService.findAll();
    }

    @GetMapping("/{id}")
    public Category FindOne(@PathVariable Long id) {
        return categoryService.findById(id);
    }

    @GetMapping("/categories/{id}/products")
    public List<Product> FindProductsCategory(@PathVariable Long id) {

//        obtengo la categoria del id
        Category category = categoryService.findById(id);

//        a través de la categoría devuelvo sus productos
        return productService.findByCategoryId(category.getId());
    }
}
