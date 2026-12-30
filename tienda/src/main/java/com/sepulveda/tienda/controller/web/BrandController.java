package com.sepulveda.tienda.controller.web;

import com.sepulveda.tienda.model.Brand;
import com.sepulveda.tienda.service.BrandService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Positive;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/brands")
public class BrandController {

    private final BrandService brandService;

    public BrandController(BrandService brandService) {
        this.brandService = brandService;
    }

    @GetMapping
    public String listar(@RequestParam(required = false) Long brandId,@RequestParam(required = false) String q, Model model) {

        model.addAttribute("brands", brandService.buscar(brandId,q));
        model.addAttribute("q", q);
        return "brands/list";
    }

    @GetMapping("/nuevo")
    public String formularioNuevo(Model model) {
        model.addAttribute("brand", new Brand());
        return "brands/form";
    }

    @PostMapping("/guardar")
    public String guardar(@Valid @ModelAttribute("brand") Brand brand,
                          BindingResult bindingResult,
                          RedirectAttributes redirectAttributes) {

        if (bindingResult.hasErrors()) {
            return "brands/form";
        }
        brandService.save(brand);
        redirectAttributes.addFlashAttribute("mensajeExito", "Marca guardada correctamente.");
        return "redirect:/brands";
    }

    @GetMapping("/editar/{id}")
    public String formularioEditar(@PathVariable @Min(1) @Positive Long id, Model model) {
        model.addAttribute("brand", brandService.findById(id));
        return "brands/form";
    }

    @PostMapping("/eliminar/{id}")
    public String eliminar(@PathVariable @Min(1) @Positive Long id, RedirectAttributes redirectAttributes) {
        brandService.delete(id);
        redirectAttributes.addFlashAttribute("mensajeExito", "Marca eliminada correctamente.");
        return "redirect:/brands";
    }
}