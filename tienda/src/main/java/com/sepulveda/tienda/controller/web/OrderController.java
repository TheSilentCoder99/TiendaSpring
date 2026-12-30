package com.sepulveda.tienda.controller.web;

import com.sepulveda.tienda.dto.ItemPedidoRequest;
import com.sepulveda.tienda.exception.InsufficientStockException;
import com.sepulveda.tienda.model.AppUser;
import com.sepulveda.tienda.model.Order;
import com.sepulveda.tienda.model.Role;
import com.sepulveda.tienda.service.AppUserService;
import com.sepulveda.tienda.service.OrderService;
import com.sepulveda.tienda.service.ProductService;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Positive;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.authentication.InsufficientAuthenticationException;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;

@Controller
@RequestMapping("/pedidos")
@Validated
public class OrderController {

    private final OrderService orderService;
    private final ProductService productService;
    private final AppUserService userService;

    public OrderController(OrderService orderService,
                           ProductService productService,
                           AppUserService userService) {
        this.orderService = orderService;
        this.productService = productService;
        this.userService = userService;
    }

    @GetMapping("/nuevo")
    public String nuevoPedido(@RequestParam(required = false) Long productId,
                              @RequestParam(required = false, defaultValue = "1") Integer quantity,
                              Model model) {

        model.addAttribute("products", productService.findAll());
        model.addAttribute("selectedProductId", productId);
        model.addAttribute("selectedQuantity", quantity == null || quantity < 1 ? 1 : quantity);
        return "orders/new";
    }

    @PostMapping("/guardar")
    public String guardarPedido(@RequestParam(required = false) Map<String, String> allParams, Authentication authentication, RedirectAttributes redirectAttributes) {

        if(comprobarSesion(authentication)){

//        nombre de usuario obtenido a través de los datos de autenticación
        AppUser usuario = userService.findByUsername(authentication.getName());

        try {
            Set<ItemPedidoRequest> items = this.extraerItemsSolicitados(allParams);
            orderService.create(usuario.getId(), items);
        } catch (IllegalArgumentException | InsufficientStockException ex) {
            redirectAttributes.addFlashAttribute("mensajeError", ex.getMessage());
            return "redirect:/pedidos/nuevo";
        }

        redirectAttributes.addFlashAttribute("mensajeExito", "Pedido creado correctamente.");
        return "redirect:/pedidos/mis";
        }

        throw new InsufficientAuthenticationException("Acceso denegado. Debes registrarte o iniciar sesión.");
    }


    @GetMapping("/mis")
    public String misPedidos(Authentication authentication, Model model) {

        AppUser usuario = userService.findByUsername(authentication.getName());
            model.addAttribute("orders", orderService.findAllByUserId(usuario.getId()));
            return "orders/mine";
        }

    @GetMapping("/{id}")
    public String detallePedido(@PathVariable @Min(1) @Positive Long id, Model model, Authentication authentication) {

        Order order = orderService.findById(id);

        AppUser PropietarioPedido = userService.findByUsername(authentication.getName());

//        Solo pueden ver el detalle de un pedido los administradores, los gestores y los propietarios del pedido
        if((comprobarAdmin(authentication.getName()) || comprobarGestor(PropietarioPedido.getUsername())|| order.getUser().getId().equals(PropietarioPedido.getId()))){

            model.addAttribute("order", order);
            model.addAttribute("total", orderService.calcularTotal(order));
            return "orders/detail";
        }

        throw new AccessDeniedException("Acceso denegado. No puedes acceder a este recurso ya que no te pertenece.");

    }

    @GetMapping
    public String todosLosPedidos(Model model, Authentication authentication) {

            model.addAttribute("orders", orderService.findAll());
            return "orders/list";
    }

    @PostMapping("/{id}/estado")
    public String cambiarEstado(@PathVariable Long id,
                                @RequestParam Order.Status status,
                                RedirectAttributes redirectAttributes, Authentication authentication) {

//        Obtengo los datos del usuario
        AppUser usuario = userService.findByUsername(authentication.getName());

//        Obtengo los datos del pedido
        Order pedido = orderService.findById(id);

        boolean is_gestor = usuario.getRoles().stream()
                .anyMatch(role -> role.getName() == Role.RolNombre.GESTOR);

        if(comprobarAdmin(usuario.getUsername()) || is_gestor){

                orderService.cambiarEstado(id, status);
                redirectAttributes.addFlashAttribute("mensajeExito", "Estado del pedido actualizado.");
                return "redirect:/pedidos/" + id;
            }

        return "templates/error/405.html";
    }

    @PostMapping("/{id}/cancelar")
    public String cancelarPedido(@PathVariable Long id,
                                 Authentication authentication,
                                 RedirectAttributes redirectAttributes) {

        AppUser usuario = userService.findByUsername(authentication.getName());
        boolean esAdmin = comprobarAdmin(authentication.getName());

        try {
            if (esAdmin) {
                orderService.cancelarPedidoComoAdmin(id);
            } else {
                orderService.cancelarPedidoPropio(id, usuario.getId());
            }
            redirectAttributes.addFlashAttribute("mensajeExito", "Pedido cancelado y stock devuelto.");
        } catch (IllegalStateException ex) {
            redirectAttributes.addFlashAttribute("mensajeError", ex.getMessage());
        }

        return esAdmin ? "redirect:/pedidos" : "redirect:/pedidos/mis";
    }

    private Set<ItemPedidoRequest> extraerItemsSolicitados(Map<String, String> allParams) {

        Set<ItemPedidoRequest> items = new HashSet<>();
        if (allParams == null) {
            return items;
        }
        // Esperamos inputs con nombre tipo "qty_<productId>" en el formulario HTML
        for (Map.Entry<String, String> entry : allParams.entrySet()) {
            if (entry.getKey().startsWith("qty_") && entry.getValue() != null && !entry.getValue().isBlank()) {
                Long productId;
                int cantidad;
                try {
                    productId = Long.parseLong(entry.getKey().substring(4));
                    cantidad = Integer.parseInt(entry.getValue().trim());
                } catch (NumberFormatException ex) {
                    throw new IllegalArgumentException("El producto o la cantidad no son válidos.", ex);
                }
                if (cantidad < 0) {
                    throw new IllegalArgumentException("La cantidad no puede ser negativa.");
                }
                if (cantidad > 0) {
                    items.add(new ItemPedidoRequest(productId, cantidad));
                }
            }
        }
        return items;
    }

    public boolean comprobarAdmin(String Username) {
        AppUser usuario = userService.findByUsername(Username);

        if (usuario == null || usuario.getRoles() == null) {
            return false;
        }
//        Se comprueba si los roles del usuario incluye el de administrador
        return usuario.getRoles().stream()
                .anyMatch(role -> role.getName() == Role.RolNombre.ADMIN);
    }

    public boolean comprobarGestor(String Username){

        AppUser usuario = userService.findByUsername(Username);

        return usuario.getRoles().stream()
                .anyMatch(role -> role.getName() == Role.RolNombre.GESTOR);
    }

    public boolean comprobarSesion(Authentication auth) {
        return (auth != null && auth.isAuthenticated()) && !(auth instanceof AnonymousAuthenticationToken);
    }

}