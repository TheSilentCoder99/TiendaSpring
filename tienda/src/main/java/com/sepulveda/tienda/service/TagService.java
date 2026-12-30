package com.sepulveda.tienda.service;

import com.sepulveda.tienda.exception.ResourceHasProductException;
import com.sepulveda.tienda.exception.ResourceNotFoundException;
import com.sepulveda.tienda.model.Category;
import com.sepulveda.tienda.model.Tag;
import com.sepulveda.tienda.repository.ProductRepository;
import com.sepulveda.tienda.repository.TagRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TagService {

    private final TagRepository tagRepository;
    private final ProductRepository productRepository;

    public List<Tag> findAll() {
        return tagRepository.findAll();
    }

    public List<Tag> buscar(String q) {
        if (q != null && !q.trim().isEmpty()) {
            return tagRepository.findByNameContainingIgnoreCase(q.trim());
        }
        return tagRepository.findAll();
    }

    public Tag findById(Long etiquetaId) {
        return tagRepository.findById(etiquetaId).orElseThrow(() -> new ResourceNotFoundException("Etiqueta", etiquetaId));
    }

    public Tag save(Tag etiqueta) {
        return tagRepository.save(etiqueta);
    }

    public void delete(Long etiquetaId) {

        //Compruebo si la etiqueta existe
        Tag etiquetaABorrar = this.findById(etiquetaId);

        //La borro o lanzo una excepción
        if(productRepository.existsByTagsId(etiquetaId)){
            throw new ResourceHasProductException("etiqueta");
        }
        tagRepository.delete(etiquetaABorrar);
    }

}
