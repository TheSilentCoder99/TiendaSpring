package com.sepulveda.tienda.controller.web;

import com.sepulveda.tienda.model.AppUser;
import com.sepulveda.tienda.model.Role;
import com.sepulveda.tienda.service.AppUserService;
import com.sepulveda.tienda.service.RoleService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.util.HashSet;
import java.util.List;
import java.util.Set;


@Controller
@RequestMapping("/admin/usuarios")
public class UserAdminController {

    private final AppUserService userService;
    private final RoleService roleService;

    public UserAdminController(AppUserService userService, RoleService roleService) {
        this.userService = userService;
        this.roleService = roleService;
    }

    @GetMapping
    public String listarUsuarios(Model model) {
        model.addAttribute("users", userService.findAll());
        return "admin/users/list";
    }

    @GetMapping("/editar/{id}")
    public String editarRoles(@PathVariable Long id, Model model) {
        model.addAttribute("user", userService.findById(id));
        model.addAttribute("allRoles", roleService.findAll());
        return "admin/users/edit-roles";
    }

    @PostMapping("/guardar")
    public String guardarRoles(@RequestParam Long userId,
                               @RequestParam(name = "roleIds", required = false) List<Role.RolNombre> roleIds,
                               RedirectAttributes redirectAttributes) {
        Set<Role.RolNombre> ids = roleIds != null ? new HashSet<>(roleIds) : Set.of();
        userService.actualizarRoles(userId, ids);
        redirectAttributes.addFlashAttribute("mensajeExito", "Roles actualizados correctamente.");
        return "redirect:/admin/usuarios";
    }

    @PostMapping("/{id}/activar")
    public String cambiarEstadoActivacion(@PathVariable Long id,
                                          Authentication authentication,
                                          RedirectAttributes redirectAttributes) {

        AppUser actual = userService.findByUsername(authentication.getName());

        if (actual.getId().equals(id)) {
            redirectAttributes.addFlashAttribute("mensajeError", "No puedes desactivar tu propia cuenta.");
            return "redirect:/admin/usuarios";
        }
        userService.activarDesactivar(id);
        redirectAttributes.addFlashAttribute("mensajeExito", "Estado de la cuenta actualizado.");
        return "redirect:/admin/usuarios";
    }
}