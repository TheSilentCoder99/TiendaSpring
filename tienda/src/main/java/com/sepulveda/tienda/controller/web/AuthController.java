package com.sepulveda.tienda.controller.web;

import com.sepulveda.tienda.exception.UserAlreadyExistsException;
import com.sepulveda.tienda.model.AppUser;
import com.sepulveda.tienda.service.AppUserService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class AuthController {

    private final AppUserService userService;

    public AuthController(AppUserService userService) {
        this.userService = userService;
    }

    @GetMapping("/login")
    public String login() {
        return "templates/auth/login";
    }

    @GetMapping("/registro")
    public String formularioRegistro(Model model) {
        model.addAttribute("user", new AppUser());
        return "templates/auth/registro";
    }

    @PostMapping("/registro")
    public String registrarUsuario(@Valid @ModelAttribute("usuario") AppUser user,
                                   BindingResult bindingResult,
                                   RedirectAttributes redirectAttributes,
                                   Model model) {
        if (bindingResult.hasErrors()) {
            return "templates/auth/registro";
        }
        try {
            userService.register(user);
        } catch (UserAlreadyExistsException ex) {
            model.addAttribute("errorRegistro", ex.getMessage());
            return "templates/auth/registro";
        }
        redirectAttributes.addFlashAttribute("mensajeExito", "Registro completado. Ya puedes iniciar sesión.");
        return "redirect:/login";
    }

//    El POST /login real lo procesa Spring Security cuando configures formLogin
    @GetMapping("/acceso-denegado")
    public String accesoDenegado() {
        return "templates/custom-error";
    }
}