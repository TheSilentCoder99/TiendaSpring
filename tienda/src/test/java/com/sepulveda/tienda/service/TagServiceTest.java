package com.sepulveda.tienda.service;

import com.sepulveda.tienda.model.Tag;
import com.sepulveda.tienda.repository.ProductRepository;
import com.sepulveda.tienda.repository.TagRepository;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class TagServiceTest {

    private final TagRepository tagRepository = mock(TagRepository.class);
    private final ProductRepository productRepository = mock(ProductRepository.class);
    private final TagService tagService = new TagService(tagRepository, productRepository);

    @Test
    void buscarTrimsQueryBeforeSearchingByName() {
        List<Tag> tags = List.of(new Tag());
        when(tagRepository.findByNameContainingIgnoreCase("oferta")).thenReturn(tags);

        assertEquals(tags, tagService.buscar(" oferta "));
    }

    @Test
    void buscarReturnsAllTagsWhenQueryIsBlank() {
        List<Tag> tags = List.of(new Tag());
        when(tagRepository.findAll()).thenReturn(tags);

        assertEquals(tags, tagService.buscar("   "));
    }
}