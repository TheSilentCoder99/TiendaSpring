package com.sepulveda.tienda.controller.web;

import com.sepulveda.tienda.model.Tag;
import com.sepulveda.tienda.service.TagService;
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
@RequestMapping("/tags")
@Validated
public class TagController {

    private final TagService tagService;

    public TagController(TagService tagService) {
        this.tagService = tagService;
    }

    @GetMapping
    public String listar(@RequestParam(required = false) String q, Model model) {
        model.addAttribute("tags", tagService.buscar(q));
        model.addAttribute("q", q);
        return "tags/list";
    }

    @GetMapping("/nuevo")
    public String formularioNuevo(Model model) {
        model.addAttribute("tag", new Tag());
        return "tags/form";
    }

    @PostMapping("/guardar")
    public String guardar(@Valid @ModelAttribute("tag") Tag tag,
                          BindingResult bindingResult,
                          RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            return "tags/form";
        }
        tagService.save(tag);
        redirectAttributes.addFlashAttribute("mensajeExito", "Etiqueta guardada correctamente.");
        return "redirect:/tags";
    }

    @GetMapping("/editar/{id}")
    public String formularioEditar(@PathVariable @Min(1) @Positive Long id, Model model) {
        model.addAttribute("tag", tagService.findById(id));
        return "tags/form";
    }

    @PostMapping("/eliminar/{id}")
    public String eliminar(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        tagService.delete(id);
        redirectAttributes.addFlashAttribute("mensajeExito", "Etiqueta eliminada correctamente.");
        return "redirect:/tags";
    }
}