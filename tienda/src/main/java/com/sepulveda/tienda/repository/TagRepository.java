package com.sepulveda.tienda.repository;

import com.sepulveda.tienda.model.Tag;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TagRepository  extends JpaRepository<Tag,Long> {

    List<Tag> findByNameContainingIgnoreCase(String q);
}
