package com.sepulveda.tienda.controller.web;

import com.sepulveda.tienda.dto.AdminUserEditForm;
import com.sepulveda.tienda.exception.UserAlreadyExistsException;
import com.sepulveda.tienda.model.AppUser;
import com.sepulveda.tienda.model.Role;
import com.sepulveda.tienda.service.AppUserService;
import com.sepulveda.tienda.service.RoleService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Positive;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.util.Set;
import java.util.stream.Collectors;


@Controller
@RequestMapping("/admin/users")
@Validated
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

    @GetMapping("/new")
    public String mostrarFormularioNuevoUsuario(Model model) {
        model.addAttribute("user", new AppUser());
        return "admin/users/create";
    }

    @PostMapping("/new")
    public String crearUsuario(@Valid @ModelAttribute("user") AppUser user,
                               BindingResult bindingResult,
                               Model model,
                               RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            return "admin/users/create";
        }
        try {
            userService.register(user);
        } catch (UserAlreadyExistsException ex) {
            model.addAttribute("mensajeError", ex.getMessage());
            return "admin/users/create";
        }
        redirectAttributes.addFlashAttribute("mensajeExito", "Usuario creado correctamente.");
        return "redirect:/admin/users";
    }

    @GetMapping("/{id}/edit")
    public String mostrarEdicionUsuario(@PathVariable @Min(1) @Positive Long id, Model model) {
        AppUser user = userService.findById(id);

//        Si tiene roles asignados los extrae
        Set<Role.RolNombre> roleIds = user.getRoles() == null ? Set.of() : user.getRoles().stream().map(Role::getName).collect(Collectors.toSet());

        AdminUserEditForm form = new AdminUserEditForm();
        form.setUsername(user.getUsername());
        form.setEmail(user.getEmail());
        form.setEnabled(user.isEnabled());
        form.setRoleIds(roleIds); // o mapea user.getRoles() a Set<Role.RolNombre>

        model.addAttribute("userId", id);
        model.addAttribute("userForm", form);
        model.addAttribute("allRoles", roleService.findAll());
        return "admin/users/edit";
    }

    @PostMapping("/{id}/save")
    public String guardarEdicionUsuario(@PathVariable @Min(1) @Positive Long id,
                                        @Valid @ModelAttribute("userForm") AdminUserEditForm form,
                                        BindingResult bindingResult,
                                        Authentication authentication,
                                        Model model,
                                        RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("userId", id);
            model.addAttribute("allRoles", roleService.findAll());
            return "admin/users/edit";
        }

        AppUser actual = userService.findByUsername(authentication.getName());

        if (actual.getId().equals(id) && !form.isEnabled()) {
            model.addAttribute("userId", id);
            model.addAttribute("allRoles", roleService.findAll());
            model.addAttribute("mensajeError", "No puedes desactivar tu propia cuenta.");
            return "admin/users/edit";
        }

        try {
            userService.updateAdminUser(id, form);
        } catch (UserAlreadyExistsException ex) {
            model.addAttribute("userId", id);
            model.addAttribute("allRoles", roleService.findAll());
            model.addAttribute("mensajeError", ex.getMessage());
            return "admin/users/edit";
        }

        redirectAttributes.addFlashAttribute("mensajeExito", "Usuario actualizado correctamente.");
        return "redirect:/admin/users";
    }

    @PostMapping("/{id}/activate")
    public String cambiarEstadoActivacion(@PathVariable @Min(1) @Positive Long id,
                                          Authentication authentication,
                                          RedirectAttributes redirectAttributes) {

        AppUser actual = userService.findByUsername(authentication.getName());

        if (actual.getId().equals(id)) {
            redirectAttributes.addFlashAttribute("mensajeError", "No puedes desactivar tu propia cuenta.");
            return "redirect:/admin/users";
        }
        userService.activarDesactivar(id);
        redirectAttributes.addFlashAttribute("mensajeExito", "Estado de la cuenta actualizado.");
        return "redirect:/admin/users";
    }


}