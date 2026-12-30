package com.sepulveda.tienda.controller.web;

import com.sepulveda.tienda.model.Product;
import com.sepulveda.tienda.service.BrandService;
import com.sepulveda.tienda.service.CategoryService;
import com.sepulveda.tienda.service.ProductService;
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
@RequestMapping("/products")
@Validated
public class ProductController {

    private final ProductService productService;
    private final CategoryService categoryService;
    private final BrandService brandService;
    private final TagService tagService;

    public ProductController(ProductService productService,
                             CategoryService categoryService,
                             BrandService brandService,
                             TagService tagService) {
        this.productService = productService;
        this.categoryService = categoryService;
        this.brandService = brandService;
        this.tagService = tagService;
    }

    @GetMapping
    public String listar(@RequestParam(required = false) Long brandId,
                         @RequestParam(required = false) Long categoryId,
                         @RequestParam(required = false) String q,
                         Model model) {
        model.addAttribute("products", productService.buscar(brandId,categoryId, q));

        model.addAttribute("categories", categoryService.findAll());
        model.addAttribute("brands", brandService.findAll());
        model.addAttribute("selectedBrandId", brandId);
        model.addAttribute("selectedCategoryId", categoryId);
        model.addAttribute("q", q);
        return "products/list";
    }

    @GetMapping("/nuevo")
    public String formularioNuevo(Model model) {
        model.addAttribute("product", new Product());
        cargarCatalogosFormulario(model);
        return "products/form";
    }

    @PostMapping("/guardar")
    public String guardar(@Valid @ModelAttribute("product") Product product,
                          BindingResult bindingResult,
                          RedirectAttributes redirectAttributes,
                          Model model) {
        if (bindingResult.hasErrors()) {
            cargarCatalogosFormulario(model);
            return "products/form";
        }
        productService.save(product);
        redirectAttributes.addFlashAttribute("mensajeExito", "Producto guardado correctamente.");
        return "redirect:/products";
    }

    @GetMapping("/editar/{id}")
    public String formularioEditar(@PathVariable @Min(1) @Positive Long id, Model model) {
        model.addAttribute("product", productService.findById(id));
//        Se cargan todos los datos del resto de entidades en model para generar el formulario
        cargarCatalogosFormulario(model);
        return "products/form";
    }

    @GetMapping("/{id}")
    public String DetalleProducto(@PathVariable @Min(1) @Positive Long id, Model model) {
        model.addAttribute("product", productService.findById(id));
//      Se cargan todos los datos del resto de entidades en model para generar el formulario
        return "products/detail";
    }

    @PostMapping("/eliminar/{id}")
    public String eliminar(@PathVariable @Min(1) @Positive Long id, RedirectAttributes redirectAttributes) {
        productService.delete(id);
        redirectAttributes.addFlashAttribute("mensajeExito", "Producto eliminado correctamente.");
        return "redirect:/products";
    }

//    Method extra para centralizar el relleno de los desplegables
    private void cargarCatalogosFormulario(Model model) {
        model.addAttribute("categories", categoryService.findAll());
        model.addAttribute("brands", brandService.findAll());
        model.addAttribute("tags", tagService.findAll());
    }
}