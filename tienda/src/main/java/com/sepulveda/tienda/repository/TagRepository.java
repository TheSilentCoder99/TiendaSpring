package com.sepulveda.tienda.repository;

import com.sepulveda.tienda.model.Tag;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TagRepository extends JpaRepository<Tag, Long> {

  List<Tag> findByNameContainingIgnoreCase(String q);
}
