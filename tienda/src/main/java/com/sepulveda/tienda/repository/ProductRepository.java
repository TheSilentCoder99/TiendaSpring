package com.sepulveda.tienda.repository;
import com.sepulveda.tienda.model.Product;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ProductRepository extends JpaRepository<Product,Long> {

//    EntityGraph funciona en consultas concretas, no es una propiedad permanente de la entidad. Solo se pone en repositorios.
    @EntityGraph(attributePaths = {"category", "brand", "tags"})
    List<Product> findAll();

    List<Product> findByCategoryId(Long categoryId);

    //Pregunta si hay algún producto que pertenezca a una categoría/marca/etiqueta concreta
    //En SQL-> SELECT EXISTS (SELECT 1 FROM products WHERE category_id = ?)

    boolean existsByCategoryId(Long categoryId);

    boolean existsByBrandId(Long brandId);

    boolean existsByTagsId(Long tagId);

    List<Product> findByNameContainingIgnoreCase(String text);

    List<Product> findByCategoryIdAndNameContainingIgnoreCase(Long categoryId, String busqueda);

    List<Product> findByBrandId(Long brandId);

}
