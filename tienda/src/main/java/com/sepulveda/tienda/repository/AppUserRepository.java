package com.sepulveda.tienda.repository;

import com.sepulveda.tienda.model.AppUser;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface AppUserRepository  extends JpaRepository<AppUser,Long> {

    Optional<AppUser> findByUsername(String Username);

    Optional<AppUser> findById(Long id);

    //Comprobar si un usuario existe mediante su username o email
    boolean existsByUsername(String username);

    boolean existsByEmail(String email);

    boolean existsByUsernameAndIdNot(String username, Long id);

    boolean existsByEmailAndIdNot(String email, Long id);

    boolean existsByIdAndEnabledTrue(Long id);
}