package com.sepulveda.tienda.dto;

import com.sepulveda.tienda.model.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.HashSet;
import java.util.Set;

@Getter
@Setter
@NoArgsConstructor

public class AdminUserEditForm {

    @NotBlank(message = "El nombre de usuario es obligatorio")
    @Size(min = 3, max = 50, message = "Debe tener entre 3 y 50 caracteres")
    private String username;

    @NotBlank(message = "El correo es obligatorio")
    @Email(message = "Introduce un correo válido")
    private String email;

    // Opcional en edición: si viene en blanco, se mantiene el hash actual
    @Pattern(regexp = "^$|^.{6,}$", message = "La contraseña debe tener al menos 6 caracteres")
    private String password;

    private boolean enabled;

    private Set<Role.RolNombre> roleIds = new HashSet<>();

}