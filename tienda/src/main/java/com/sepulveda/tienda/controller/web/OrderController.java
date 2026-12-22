package com.sepulveda.tienda.controller.web;

import com.sepulveda.tienda.dto.ItemPedidoRequest;
import com.sepulveda.tienda.model.AppUser;
import com.sepulveda.tienda.model.Order;
import com.sepulveda.tienda.model.Role;
import com.sepulveda.tienda.service.AppUserService;
import com.sepulveda.tienda.service.OrderService;
import com.sepulveda.tienda.service.ProductService;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.authentication.InsufficientAuthenticationException;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;

@Controller
@RequestMapping("/pedidos")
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
    public String nuevoPedido(Model model, Authentication authentication) {

        if(userService.findByUsername(authentication.getName()) == null || authentication instanceof AnonymousAuthenticationToken)
        {
            throw new InsufficientAuthenticationException("Acceso denegado. Debes registrarte o iniciar sesión.");
        }
        model.addAttribute("products", productService.findAll());
        return "orders/new";
    }

    @PostMapping("/guardar")
    public String guardarPedido(@RequestParam(required = false) Map<String, String> allParams,Authentication authentication, RedirectAttributes redirectAttributes) {

//        nombre de usuario obtenido a través de los datos de autenticación
        AppUser usuario = userService.findByUsername(authentication.getName());

        Set<ItemPedidoRequest> items = extraerItemsSolicitados(allParams);

        orderService.create(usuario.getId(), items);

        redirectAttributes.addFlashAttribute("mensajeExito", "Pedido creado correctamente.");
        return "redirect:/pedidos/mis";
    }

    @GetMapping("/mis")
    public String misPedidos(Authentication authentication, Model model) {
        AppUser usuario = userService.findByUsername(authentication.getName());

        model.addAttribute("orders", orderService.findAllByUserId(usuario.getId()));
        return "orders/mine";
    }

    @GetMapping("/{id}")
    public String detallePedido(@PathVariable Long id, Model model,Authentication authentication) {

        if(authentication.getName() == null || authentication instanceof AnonymousAuthenticationToken){
            throw new InsufficientAuthenticationException("Acceso denegado. Debes registrarte o iniciar sesión.");
        }

        AppUser PropietarioPedido = userService.findByUsername(authentication.getName());

        Order order = orderService.findbyId(id)
                .orElseThrow(() -> new IllegalArgumentException("Pedido no encontrado: " + id));

        if(!order.getUser().getId().equals(PropietarioPedido.getId())){
            throw new AccessDeniedException("Acceso denegado. No puedes acceder a este recurso ya que no te pertenece.");
        }

        model.addAttribute("order", order);
        model.addAttribute("total", orderService.calcularTotal(order));
        return "orders/detail";
    }

    @GetMapping
    public String todosLosPedidos(Model model, Authentication authentication) {

        if(comprobarAdmin(authentication.getName())){

            model.addAttribute("orders", orderService.findAll());
            return "orders/list";
        }

        throw new AccessDeniedException("Acceso denegado. No tienes permiso para ver este recurso.");
    }

    @PostMapping("/{id}/estado")
    public String cambiarEstado(@PathVariable Long id,
                                @RequestParam Order.Status status,
                                RedirectAttributes redirectAttributes, Authentication authentication) {


        if(comprobarAdmin(authentication.getName())){
            orderService.cambiarEstado(id, status);
            redirectAttributes.addFlashAttribute("mensajeExito", "Estado del pedido actualizado.");

            return "redirect:/pedidos/" + id;
        }

        throw new AccessDeniedException("Acceso denegado. No tienes permiso para ver este recurso.");

    }

    @PostMapping("/{id}/cancelar")
    public String cancelarPedido(@PathVariable Long id,
                                 Authentication authentication,
                                 RedirectAttributes redirectAttributes) {


        AppUser usuario = userService.findByUsername(authentication.getName());
        orderService.cancelarPedidoPropio(id, usuario.getId());
        redirectAttributes.addFlashAttribute("mensajeExito", "Pedido cancelado y stock devuelto.");

        return "redirect:/pedidos/mis";
    }

    private Set<ItemPedidoRequest> extraerItemsSolicitados(Map<String, String> allParams) {
        Set<ItemPedidoRequest> items = new HashSet<>();
        if (allParams == null) {
            return items;
        }
        // Esperamos inputs con nombre tipo "qty_<productId>" en el formulario HTML
        for (Map.Entry<String, String> entry : allParams.entrySet()) {
            if (entry.getKey().startsWith("qty_") && entry.getValue() != null && !entry.getValue().isBlank()) {
                Long productId = Long.parseLong(entry.getKey().substring(4));
                int cantidad = Integer.parseInt(entry.getValue().trim());
                if (cantidad > 0) {
                    items.add(new ItemPedidoRequest(productId, cantidad));
                }
            }
        }
        return items;
    }

    boolean comprobarAdmin(String Username){

        AppUser usuario = userService.findByUsername(Username);

        return usuario.getRoles().contains(Role.RolNombre.ADMIN);
    }
}