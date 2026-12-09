package com.sepulveda.tienda.repository;

import com.sepulveda.tienda.model.AppUser;
import com.sepulveda.tienda.model.Role;

import java.util.List;

public interface RoleRepository {

    List<Role.RolNombre> FindByName(Role.RolNombre rol);

}
