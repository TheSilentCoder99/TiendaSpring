package com.sepulveda.tienda.service;

import com.sepulveda.tienda.exception.UserNotFoundException;
import com.sepulveda.tienda.model.AppUser;
import com.sepulveda.tienda.repository.AppUserRepository;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final AppUserRepository appUserRepository;

    public CustomUserDetailsService(AppUserRepository appUserRepository) {
        this.appUserRepository = appUserRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {

        // 1. Buscar el usuario en AppUserRepository.
       AppUser usuario = appUserRepository.findByUsername(username).orElseThrow(()->new UsernameNotFoundException("El usuario con el nombre " + username + " no existe."));

        List<SimpleGrantedAuthority> roles = usuario.getRoles().stream()
                .map(rol -> new SimpleGrantedAuthority("ROLE_" + rol.getName().name()))
                .toList();

        // 3. Devolver un UserDetails.
        return User.builder()
                .username(usuario.getUsername())
                .password(usuario.getPassword())
                .authorities(roles)
                .disabled(!usuario.isEnabled())
                .build();
    }
}