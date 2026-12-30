package com.sepulveda.tienda.repository;

import com.sepulveda.tienda.model.Brand;
import com.sepulveda.tienda.model.Category;
import com.sepulveda.tienda.model.Order;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CategoryRepository  extends JpaRepository<Category,Long> {

    List<Category> findByIdAndNameContainingIgnoreCase(Long id, String q);

    List<Category> findByNameContainingIgnoreCase(String q);

}

