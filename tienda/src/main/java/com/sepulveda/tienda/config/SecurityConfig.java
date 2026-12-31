package com.sepulveda.tienda.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

  @Bean
  public PasswordEncoder passwordEncoder() {
    return new BCryptPasswordEncoder();
  }

  //    Primero las rutas públicas, después las restringidas y finalmente la regla general.
  @Bean
  public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {

    http.authorizeHttpRequests(
        auth ->
            auth

                // 1. Recursos públicos
                .requestMatchers("/", "/login", "/registro", "/css/**", "/js/**", "/images/**")
                .permitAll()

                // 2. Listados públicos: solamente GET
                .requestMatchers(HttpMethod.GET, "/products", "/categories", "/brands", "/tags")
                .permitAll()

                // 3. API pública: solamente GET
                .requestMatchers(HttpMethod.GET, "/api/**")
                .permitAll()
                .requestMatchers("/api/**")
                .denyAll()

                // 4. Crear y editar productos, categorías, marcas y etiquetas
                .requestMatchers(
                    "/products/nuevo",
                    "/products/editar/**",
                    "/products/guardar",
                    "/categories/nuevo",
                    "/categories/editar/**",
                    "/categories/guardar",
                    "/brands/nuevo",
                    "/brands/editar/**",
                    "/brands/guardar",
                    "/tags/nuevo",
                    "/tags/editar/**",
                    "/tags/guardar")
                .hasAnyRole("GESTOR", "ADMIN")

                // 5. Eliminar productos, categorías, marcas y etiquetas
                .requestMatchers(
                    "/products/eliminar/**",
                    "/categories/eliminar/**",
                    "/brands/eliminar/**",
                    "/tags/eliminar/**")
                .hasRole("ADMIN")

                // 6. Pedidos del cliente
                .requestMatchers("/pedidos/nuevo", "/pedidos/guardar", "/pedidos/mis")
                .hasRole("CLIENTE")

                // 7. Cancelar pedidos
                .requestMatchers("/pedidos/*/cancelar")
                .hasAnyRole("CLIENTE", "GESTOR", "ADMIN")

                // 8. Ver el detalle de un pedido
                .requestMatchers(HttpMethod.GET, "/pedidos/*")
                .hasAnyRole("CLIENTE", "GESTOR", "ADMIN")

                //            regla especial para la consulta del estado un pedido específico
                .requestMatchers(HttpMethod.POST, "/pedidos/*/estado")
                .hasAnyRole("GESTOR", "ADMIN")

                // 9. Listado de todos los pedidos y cambio de estado
                .requestMatchers("/pedidos", "/pedidos/estado/**")
                .hasAnyRole("GESTOR", "ADMIN")

                // 10. Administración de usuarios
                .requestMatchers("/admin/**")
                .hasRole("ADMIN")

                // 11. Cualquier otra ruta requiere autenticación
                .anyRequest()
                .authenticated());

    http.formLogin(form -> form.loginPage("/login").permitAll());

    http.logout(logout -> logout.logoutUrl("/logout").logoutSuccessUrl("/login?logout"));

    // Página personalizada para errores 403
    http.exceptionHandling(exception -> exception.accessDeniedPage("/acceso-denegado"));

    return http.build();
  }
}
