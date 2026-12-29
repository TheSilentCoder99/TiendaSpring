package com.sepulveda.tienda.controller.api;

import com.sepulveda.tienda.model.Product;
import com.sepulveda.tienda.service.ProductService;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Positive;
import org.apache.coyote.Response;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/products")
@Validated
public class ApiProductController {

    private final ProductService productService;

    public ApiProductController(ProductService productService){
        this.productService = productService;
    }

    @GetMapping
    public ResponseEntity<List<Product>> listarProductos(
            @RequestParam(required = false) @Positive @Min(1) Long categoryId,
            @RequestParam(required = false) @Positive @Min(1) Long brandId,
            @RequestParam(required = false) String q){

        return ResponseEntity.ok(productService.buscar(brandId,categoryId,q));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Product> buscarProductos(@PathVariable @Positive @Min(1) Long id){
        return ResponseEntity.ok(productService.findById(id));
    }

}
