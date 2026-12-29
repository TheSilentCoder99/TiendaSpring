package com.sepulveda.tienda.controller.api;

import com.sepulveda.tienda.model.Product;
import com.sepulveda.tienda.model.Tag;
import com.sepulveda.tienda.service.TagService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/tags")
public class ApiTagController {

    private final TagService tagService;

    public ApiTagController(TagService brandService) {
        this.tagService = brandService;
    }

    @GetMapping
    public ResponseEntity<List<Tag>> listarMarcas() {
        return ResponseEntity.ok(tagService.findAll());
    }

}