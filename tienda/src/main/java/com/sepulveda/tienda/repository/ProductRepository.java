package com.sepulveda.tienda.repository;

import com.sepulveda.tienda.model.Product;
import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ProductRepository extends JpaRepository<Product, Long> {

  //    EntityGraph funciona en consultas concretas, no es una propiedad permanente de la entidad. Indica las relaciones que se deben cargar en la BD antes de que lleguen a JAVA.
  @EntityGraph(attributePaths = {"category", "brand", "tags"})
  List<Product> findAll();

  //    Bloqueo pesimista. Bloqueo de transacciones en espera hasta que termine la primera que se
  // inició.
  @Lock(LockModeType.PESSIMISTIC_WRITE)
  @Query("select p from Product p where p.id = :id")
  Optional<Product> findByIdForUpdate(@Param("id") Long id);

  List<Product> findByCategoryId(Long categoryId);

  List<Product> findByBrandId(Long brandId);

  // Pregunta si hay algún producto que pertenezca a una categoría/marca/etiqueta concreta.
  // En SQL-> SELECT EXISTS (SELECT 1 FROM products WHERE category_id = ?)
  boolean existsByCategoryId(Long categoryId);

  boolean existsByBrandId(Long brandId);

  boolean existsByTagsId(Long tagId);

  List<Product> findByNameContainingIgnoreCase(String text);

  List<Product> findByCategoryIdAndNameContainingIgnoreCase(Long categoryId, String busqueda);

  List<Product> findByBrandIdAndNameContainingIgnoreCase(Long brandId, String busqueda);

  List<Product> findByBrandIdAndCategoryIdAndNameContainingIgnoreCase(
      Long brandId, Long categoryId, String busqueda);

  List<Product> findByBrandIdAndCategoryId(Long brandId, Long categoryId);
}
