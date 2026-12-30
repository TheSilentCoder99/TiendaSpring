package com.sepulveda.tienda.service;

import com.sepulveda.tienda.exception.ResourceHasProductException;
import com.sepulveda.tienda.exception.ResourceNotFoundException;
import com.sepulveda.tienda.model.Brand;
import com.sepulveda.tienda.model.Product;
import com.sepulveda.tienda.repository.BrandRepository;
import com.sepulveda.tienda.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
@RequiredArgsConstructor
public class BrandService {

    //"Inyección de las dependencias"
    private final BrandRepository brandRepository;
    private final ProductRepository productRepository;

    public List<Brand> findAll() {
        return brandRepository.findAll();
    }

    public Brand findById(Long brandId) {
        return brandRepository.findById(brandId).orElseThrow(() -> new ResourceNotFoundException("Marca", brandId));
    }

    public Brand save(Brand marca) {
        return brandRepository.save(marca);
    }

    public void delete(Long brandId) {
        //Compruebo si la marca existe
        Brand marcaABorrar = this.findById(brandId);

        //La borro o lanzo una excepción
        if(productRepository.existsByBrandId(brandId)){
            throw new ResourceHasProductException("marca");
        }
            brandRepository.delete(marcaABorrar);
    }

    public List<Brand> buscar(Long brandId, String q) {
        boolean tieneMarca = brandId != null;

        boolean tieneTexto = q != null && !q.trim().isEmpty();

        if (tieneMarca && tieneTexto) {
            return brandRepository
                    .findByIdAndNameContainingIgnoreCase(
                            brandId, q.trim());
        }

        if (tieneMarca) {
            return brandRepository.findById(brandId)
                    .map(List::of)
                    .orElseGet(List::of);
        }

        if (tieneTexto) {
            return brandRepository.findByNameContainingIgnoreCase(q.trim());
        }

        return brandRepository.findAll();
    }
}

