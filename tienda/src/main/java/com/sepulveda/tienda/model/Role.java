package com.sepulveda.tienda.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Entity
@Table(name = "roles")
@Getter
@Setter
@NoArgsConstructor
public class Role {
    //Valores cerrados para el nombre del rol
    public enum RolNombre {
        ADMIN,
        GESTOR,
        CLIENTE
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull
    @Column(nullable = false, unique = true)
    @Enumerated(EnumType.STRING)
    private RolNombre name;


    @NotNull
    @Column(nullable = false, unique = true)
    @ManyToMany(mappedBy = "roles")
    private List<AppUser>  AppUsers;

}
