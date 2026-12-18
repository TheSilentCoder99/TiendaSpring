package com.sepulveda.tienda.repository;

import com.sepulveda.tienda.model.Role;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface RoleRepository extends JpaRepository<Role,Long> {

    Optional<Role> findByName(Role.RolNombre rol);

    List<Role> findAll();
}
