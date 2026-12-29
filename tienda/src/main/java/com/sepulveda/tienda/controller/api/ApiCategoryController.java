package com.sepulveda.tienda.controller.api;

import com.sepulveda.tienda.model.Category;
import com.sepulveda.tienda.model.Product;
import com.sepulveda.tienda.service.CategoryService;
import com.sepulveda.tienda.service.ProductService;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Positive;
import org.springframework.http.ResponseEntity;
import org.springframework.ui.Model;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/categories")
@Validated
public class ApiCategoryController {

    private final CategoryService categoryService;

    private final ProductService productService;

    public ApiCategoryController(CategoryService categoryService, ProductService productService){
        this.categoryService = categoryService;
        this.productService = productService;
    }

    @GetMapping
    public ResponseEntity<List<Category>> listar() {

        return ResponseEntity.ok(categoryService.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Category> FindOne(@PathVariable @Positive @Min(1) Long id) {
        return ResponseEntity.ok(categoryService.findById(id));
    }

    @GetMapping("/{id}/products")
    public ResponseEntity<List<Product>> FindProductsCategory(@PathVariable @Positive @Min(1) Long id) {

//        obtengo la categoria del id
        Category category = categoryService.findById(id);

//        a través de la categoría devuelvo sus productos
        return ResponseEntity.ok(productService.findByCategoryId(category.getId()));
    }
}
