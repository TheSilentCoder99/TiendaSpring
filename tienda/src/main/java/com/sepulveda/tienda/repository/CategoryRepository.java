package com.sepulveda.tienda.repository;

import com.sepulveda.tienda.model.Category;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CategoryRepository extends JpaRepository<Category, Long> {

  List<Category> findByIdAndNameContainingIgnoreCase(Long id, String q);

  List<Category> findByNameContainingIgnoreCase(String q);
}
