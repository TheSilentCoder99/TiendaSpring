package com.sepulveda.tienda.controller.web;

import com.sepulveda.tienda.model.Category;
import com.sepulveda.tienda.service.CategoryService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Positive;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/categories")
@Validated
public class CategoryController {

    private final CategoryService categoryService;

    public CategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

//    Recibir peticiones y devolver vistas cargadas con datos desde la BD. Llegan a la vista a través de model

    @GetMapping
    public String listar(@RequestParam(required = false) Long categoryId,@RequestParam(required = false) String q, Model model) {
        model.addAttribute("categories", categoryService.buscar(categoryId,q));
        model.addAttribute("q", q);
        return "categories/list";
    }

    @GetMapping("/nuevo")
    public String mostrarFormularioNuevo(Model model) {
        model.addAttribute("category", new Category());
        return "categories/form";
    }

    @PostMapping("/guardar")
    public String guardar(@Valid @ModelAttribute("category") Category category,
                          BindingResult bindingResult,
                          RedirectAttributes redirectAttributes,
                          Model model) {
        if (bindingResult.hasErrors()) {
            return "categories/form";
        }
        categoryService.save(category);
        redirectAttributes.addFlashAttribute("mensajeExito", "Categoría guardada correctamente.");
        return "redirect:/categories";
    }

    @GetMapping("/editar/{id}")
    public String mostrarFormularioEditar(@PathVariable @Min(1) @Positive Long id, Model model) {
        model.addAttribute("category", categoryService.findById(id));
        return "categories/form";
    }

    @PostMapping("/eliminar/{id}")
    public String eliminar(@PathVariable @Min(1) @Positive Long id, RedirectAttributes redirectAttributes) {
        categoryService.delete(id);
        redirectAttributes.addFlashAttribute("mensajeExito", "Categoría eliminada correctamente.");
        return "redirect:/categories";
    }
}