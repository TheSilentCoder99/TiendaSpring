package com.sepulveda.tienda.repository;

import com.sepulveda.tienda.model.Order;
import com.sepulveda.tienda.model.Tag;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TagRepository  extends JpaRepository<Tag,Long> {
}
