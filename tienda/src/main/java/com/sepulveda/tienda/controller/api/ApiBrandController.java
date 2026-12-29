package com.sepulveda.tienda.controller.api;

import com.sepulveda.tienda.model.Brand;
import com.sepulveda.tienda.service.BrandService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/brands")
public class ApiBrandController {

    private final BrandService brandService;

    public ApiBrandController(BrandService brandService) {
        this.brandService = brandService;
    }

    @GetMapping
    public ResponseEntity<List<Brand>> listarMarcas() {
        return ResponseEntity.ok(brandService.findAll());
    }

}