package com.sepulveda.tienda.repository;

import com.sepulveda.tienda.model.Order;
import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface OrderRepository extends JpaRepository<Order, Long> {

  //    Bloqueo pesimista. Bloqueo de transacciones en espera hasta que termine la primera que se
  // inició.
  @Lock(LockModeType.PESSIMISTIC_WRITE)
  @Query("select o from Order o where o.id = :id")
  Optional<Order> findByIdForUpdate(@Param("id") Long id);

  List<Order> findByUserIdOrderByCreatedAtDesc(Long userId);
}
