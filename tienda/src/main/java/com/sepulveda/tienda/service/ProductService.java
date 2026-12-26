package com.sepulveda.tienda.service;


import com.sepulveda.tienda.exception.ResourceNotFoundException;
import com.sepulveda.tienda.model.Product;
import com.sepulveda.tienda.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.Nullable;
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

    public List<Product> buscar(Long brandId, Long categoryId, String q) {

        boolean tieneCategoria = categoryId != null;
        boolean tieneMarca = brandId != null;
        boolean tieneTexto = q != null && !q.trim().isEmpty();

        if (tieneMarca && tieneCategoria && tieneTexto) {
            return productRepository
                    .findByBrandIdAndCategoryIdAndNameContainingIgnoreCase(
                            brandId, categoryId, q.trim());
        }

        if (tieneMarca && tieneCategoria) {
            return productRepository.findByBrandIdAndCategoryId(brandId, categoryId);
        }

        if (tieneMarca && tieneTexto) {
            return productRepository.findByBrandIdAndNameContainingIgnoreCase(
                    brandId, q.trim());
        }

        if (tieneCategoria && tieneTexto) {
            return productRepository.findByCategoryIdAndNameContainingIgnoreCase(
                    categoryId, q.trim());
        }

        if (tieneMarca) {
            return productRepository.findByBrandId(brandId);
        }

        if (tieneCategoria) {
            return productRepository.findByCategoryId(categoryId);
        }

        if (tieneTexto) {
            return productRepository.findByNameContainingIgnoreCase(q.trim());
        }

        return productRepository.findAll();
    }
}
