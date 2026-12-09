package com.sepulveda.tienda.service;

import com.sepulveda.tienda.exception.ResourceHasProductException;
import com.sepulveda.tienda.exception.ResourceNotFoundException;
import com.sepulveda.tienda.model.Category;
import com.sepulveda.tienda.repository.CategoryRepository;
import com.sepulveda.tienda.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CategoryService {

    //"Inyección de las dependencias"
    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;


    public List<Category> findAll() {
        return categoryRepository.findAll();
    }

    public Category findById(Long categoryId) {
        return categoryRepository.findById(categoryId).orElseThrow(() -> new ResourceNotFoundException("Categoría", categoryId));
    }

    public Category save(Category categoria) {
        return categoryRepository.save(categoria);
    }

    public void delete(Long categoryId) {
        //Compruebo si la categoría existe
        Category BorrarCategoria = this.findById(categoryId);

        //Compruebo si algún producto pertenece a la categoría
        boolean categoriaContieneProducto = productRepository.existsByCategoryId(categoryId);

        if (categoriaContieneProducto) {
            throw new ResourceHasProductException("categoría");
        }
        categoryRepository.delete(BorrarCategoria);
    }

}
