package com.sepulveda.tienda.repository;

import com.sepulveda.tienda.model.Brand;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BrandRepository extends JpaRepository<Brand, Long> {

  List<Brand> findByNameContainingIgnoreCase(String text);

  List<Brand> findByIdAndNameContainingIgnoreCase(Long brandId, String busqueda);
}
