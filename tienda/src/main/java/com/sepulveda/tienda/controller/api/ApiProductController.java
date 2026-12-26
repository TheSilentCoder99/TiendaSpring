package com.sepulveda.tienda.controller.api;

import com.sepulveda.tienda.model.Product;
import com.sepulveda.tienda.service.ProductService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/products")
public class ApiProductController {

    private final ProductService productService;

    public ApiProductController(ProductService productService){
        this.productService = productService;
    }

    @GetMapping
    public List<Product> listarProductos(
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) Long brandId,
            @RequestParam(required = false) String q){

        return productService.buscar(brandId,categoryId,q);
    }

    @GetMapping("/{id}")
    public Product buscarProductos(@PathVariable Long id){

        return productService.findById(id);
    }


}
