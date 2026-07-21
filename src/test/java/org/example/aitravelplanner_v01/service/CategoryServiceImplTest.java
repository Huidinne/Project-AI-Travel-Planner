package org.example.aitravelplanner_v01.service;

import org.example.aitravelplanner_v01.dto.response.CategoryResponse;
import org.example.aitravelplanner_v01.entity.Category;
import org.example.aitravelplanner_v01.exception.ResourceNotFoundException;
import org.example.aitravelplanner_v01.mapper.CategoryMapper;
import org.example.aitravelplanner_v01.repository.CategoryRepository;
import org.example.aitravelplanner_v01.service.impl.CategoryServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CategoryServiceImplTest {

    @Mock
    private CategoryRepository categoryRepository;

    @Mock
    private CategoryMapper categoryMapper;

    @InjectMocks
    private CategoryServiceImpl categoryService;

    private Category category;
    private CategoryResponse categoryResponse;

    @BeforeEach
    void setUp() {
        category = Category.builder()
                .id(2L)
                .name("Beach & Coast")
                .slug("beach-coast")
                .iconUrl("/icons/beach.png")
                .build();

        categoryResponse = new CategoryResponse(2L, "Beach & Coast", "beach-coast", "/icons/beach.png");
    }

    @Test
    void getAllCategories_Success() {
        when(categoryRepository.findAll()).thenReturn(List.of(category));
        when(categoryMapper.toCategoryResponseList(List.of(category))).thenReturn(List.of(categoryResponse));

        List<CategoryResponse> result = categoryService.getAllCategories();

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("Beach & Coast", result.get(0).name());
        verify(categoryRepository, times(1)).findAll();
    }

    @Test
    void getCategoryById_Success() {
        when(categoryRepository.findById(2L)).thenReturn(Optional.of(category));
        when(categoryMapper.toCategoryResponse(category)).thenReturn(categoryResponse);

        CategoryResponse result = categoryService.getCategoryById(2L);

        assertNotNull(result);
        assertEquals("beach-coast", result.slug());
        verify(categoryRepository, times(1)).findById(2L);
    }

    @Test
    void getCategoryById_NotFound() {
        when(categoryRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> categoryService.getCategoryById(99L));
    }

    @Test
    void getCategoryBySlug_Success() {
        when(categoryRepository.findBySlug("beach-coast")).thenReturn(Optional.of(category));
        when(categoryMapper.toCategoryResponse(category)).thenReturn(categoryResponse);

        CategoryResponse result = categoryService.getCategoryBySlug("beach-coast");

        assertNotNull(result);
        assertEquals("Beach & Coast", result.name());
        verify(categoryRepository, times(1)).findBySlug("beach-coast");
    }

    @Test
    void getCategoryBySlug_NotFound() {
        when(categoryRepository.findBySlug("unknown")).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> categoryService.getCategoryBySlug("unknown"));
    }
}
