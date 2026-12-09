package com.sepulveda.tienda.repository;

import com.sepulveda.tienda.model.AppUser;

import java.util.List;
import java.util.Optional;

public interface AppUserRepository {

    List<AppUser> FindByName(String name);

    //Comprobar si un usuario existe mediante su username o email
    Optional<Boolean> existsByUsername(String username);

    Boolean existsByEmail(String email);

}
