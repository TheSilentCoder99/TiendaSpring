package com.sepulveda.tienda.repository;

import com.sepulveda.tienda.model.Brand;
import com.sepulveda.tienda.model.Order;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BrandRepository  extends JpaRepository<Brand,Long> {

}
