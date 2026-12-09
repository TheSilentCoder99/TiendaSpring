package com.sepulveda.tienda.service;


import com.sepulveda.tienda.repository.ProductRepository;
import com.sepulveda.tienda.repository.TagRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;


}
