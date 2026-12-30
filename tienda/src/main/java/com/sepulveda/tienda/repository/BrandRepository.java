package com.sepulveda.tienda.repository;

import com.sepulveda.tienda.model.Brand;
import com.sepulveda.tienda.model.Order;
import com.sepulveda.tienda.model.Product;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface BrandRepository  extends JpaRepository<Brand,Long> {

    List<Brand> findByNameContainingIgnoreCase(String text);

    List<Brand> findByIdAndNameContainingIgnoreCase(Long brandId, String busqueda);

}
