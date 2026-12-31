package com.sepulveda.tienda.service;

import com.sepulveda.tienda.dto.AdminUserEditForm;
import com.sepulveda.tienda.exception.ResourceNotFoundException;
import com.sepulveda.tienda.exception.UserAlreadyExistsException;
import com.sepulveda.tienda.exception.UserNotFoundException;
import com.sepulveda.tienda.model.AppUser;
import com.sepulveda.tienda.model.Role;
import com.sepulveda.tienda.repository.AppUserRepository;
import com.sepulveda.tienda.repository.RoleRepository;
import jakarta.transaction.Transactional;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AppUserService {

  private final AppUserRepository appUserRepository;
  private final RoleRepository roleRepository;
  private final PasswordEncoder passwordEncoder;

  public List<AppUser> findAll() {
    return appUserRepository.findAll();
  }

  public AppUser findById(Long id) {

    return appUserRepository
        .findById(id)
        .orElseThrow(() -> new UserNotFoundException("El usuario buscado no se encuentra"));
  }

  public AppUser findByUsername(String username) {
    return appUserRepository
        .findByUsername(username)
        .orElseThrow(() -> new UserNotFoundException("El usuario buscado no se encuentra"));
  }

  //    Comprobar si el usuario está activo o no
  public boolean isEnabled(Long id) {
    return appUserRepository.existsByIdAndEnabledTrue(id);
  }

  public AppUser register(AppUser user) {
    if (appUserRepository.existsByUsername(user.getUsername())) {
      throw new UserAlreadyExistsException("El nombre de usuario elegido ya existe");
    }
    if (appUserRepository.existsByEmail(user.getEmail())) {
      throw new UserAlreadyExistsException("El email ya está registrado.");
    }

    Role rolCliente =
        roleRepository
            .findByName(Role.RolNombre.CLIENTE)
            .orElseThrow(
                () -> new IllegalStateException("Falta el rol CLIENTE en la base de datos."));

    user.setPassword(passwordEncoder.encode(user.getPassword()));
    user.setEnabled(true);
    if (user.getRoles() == null) {
      user.setRoles(new HashSet<>());
    }
    user.getRoles().clear();
    user.getRoles().add(rolCliente);

    return appUserRepository.save(user);
  }

  @Transactional
  public AppUser updateAdminUser(Long userId, AdminUserEditForm form) {
    AppUser user =
        appUserRepository
            .findById(userId)
            .orElseThrow(() -> new UserNotFoundException("El usuario buscado no se encuentra"));

    if (appUserRepository.existsByUsernameAndIdNot(form.getUsername(), userId)) {
      throw new UserAlreadyExistsException("El nombre de usuario elegido ya existe");
    }
    if (appUserRepository.existsByEmailAndIdNot(form.getEmail(), userId)) {
      throw new UserAlreadyExistsException("El email ya está registrado.");
    }

    user.setUsername(form.getUsername());
    user.setEmail(form.getEmail());
    user.setEnabled(form.isEnabled());
    if (form.getPassword() != null && !form.getPassword().isBlank()) {
      user.setPassword(passwordEncoder.encode(form.getPassword()));
    }

    Set<Role> newRoles = new HashSet<>();
    if (form.getRoleIds() != null) {
      for (Role.RolNombre roleName : form.getRoleIds()) {
        Role role =
            roleRepository
                .findByName(roleName)
                .orElseThrow(
                    () ->
                        new IllegalStateException(
                            "El rol " + roleName + " no existe en la base de datos."));
        newRoles.add(role);
      }
    }
    user.setRoles(newRoles);
    return appUserRepository.save(user);
  }

  @Transactional
  public void actualizarRoles(Long userId, Set<Role.RolNombre> nombres) {

    // Compruebo que el usuario existe
    AppUser usuario =
        appUserRepository
            .findById(userId)
            .orElseThrow(() -> new ResourceNotFoundException("Usuario", userId));

    Set<Role> nuevosRoles = new HashSet<>();

    // 2. Busco cada nombre que me pasa el usuario en la BD, si existe lo agrego al nuevo hashSet de
    // roles que después le voy a asignar a ese mismo usuario. Si no existe porque se lo ha
    // inventado, le lanzo una excepción.
    if (nombres != null) {
      for (Role.RolNombre nombre : nombres) {
        Role rol =
            roleRepository
                .findByName(nombre)
                .orElseThrow(
                    () ->
                        new IllegalStateException(
                            "El rol " + nombre + " no existe en la base de datos."));
        nuevosRoles.add(rol);
      }
    }

    // Le doy los nuevos roles (sustituyendo los antiguos) y guardo los cambios en la BD. save se
    // usa para crear y para actualizar.
    usuario.setRoles(nuevosRoles);
    appUserRepository.save(usuario);
  }

  public void activarDesactivar(Long userId) {

    AppUser usuario =
        appUserRepository
            .findById(userId)
            .orElseThrow(() -> new ResourceNotFoundException("Usuario", userId));

    if (usuario.isEnabled()) {
      usuario.setEnabled(false);
    } else {
      usuario.setEnabled(true);
    }
    appUserRepository.save(usuario);
  }
}
