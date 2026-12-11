package com.sepulveda.tienda.service;


import com.sepulveda.tienda.exception.ResourceNotFoundException;
import com.sepulveda.tienda.model.Product;
import com.sepulveda.tienda.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;

    public List<Product> findAll() {
        return productRepository.findAll();
    }

    public List<Product> findByCategoryId(Long CategoryId){
       return productRepository.findByCategoryId(CategoryId);
    }

    public Product findById(Long productoId) {
        return productRepository.findById(productoId).orElseThrow(() -> new ResourceNotFoundException("Producto", productoId));
    }

    public Product save(Product producto) {
        return productRepository.save(producto);
    }

    public void delete(Long productoId) {
        //Compruebo si la marca existe. FindById lanza 404 si no existe.
        Product productoABorrar = this.findById(productoId);

        productRepository.delete(productoABorrar);
    }

}
