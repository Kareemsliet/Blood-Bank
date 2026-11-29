package com.example.bloodbank.service;

import com.example.bloodbank.dto.request.BlogCategoryRequest;
import com.example.bloodbank.entity.BlogCategoryEntity;
import com.example.bloodbank.entity.BlogEntity;
import com.example.bloodbank.exception.NotFoundIDException;
import com.example.bloodbank.repository.BlogCategoryRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class BlogCategoriesServiceTest {

    private BlogCategoryRepository categoryRepository;
    private BlogCategoriesService categoriesService;

    @BeforeEach
    void setUp() {
        categoryRepository = mock(BlogCategoryRepository.class);
        categoriesService = new BlogCategoriesService(categoryRepository);
    }

    @Test
    void findByIdReturnsCategoryWhenFound() {
        BlogCategoryEntity category = new BlogCategoryEntity();
        when(categoryRepository.findById(7L)).thenReturn(Optional.of(category));

        assertSame(category, categoriesService.findById(7L));
    }

    @Test
    void findByIdThrowsWhenCategoryDoesNotExist() {
        when(categoryRepository.findById(7L)).thenReturn(Optional.empty());

        NotFoundIDException exception = assertThrows(
                NotFoundIDException.class,
                () -> categoriesService.findById(7L)
        );

        assertEquals("Blog Category with id 7 not found", exception.getMessage());
    }

    @Test
    void createSavesCategoryWithNameAndCreationTime() {
        BlogCategoryRequest request = new BlogCategoryRequest();
        request.setName("News");
        when(categoryRepository.save(any(BlogCategoryEntity.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        categoriesService.create(request);

        var savedCategory = org.mockito.ArgumentCaptor.forClass(BlogCategoryEntity.class);
        verify(categoryRepository).save(savedCategory.capture());
        assertEquals("News", savedCategory.getValue().getName());
        assertNotNull(savedCategory.getValue().getCreatedAt());
    }

    @Test
    void deleteDoesNotRemoveCategoryWhenItHasBlogs() {
        BlogCategoryEntity category = new BlogCategoryEntity();
        category.setBlogs(List.of(new BlogEntity()));

        assertFalse(categoriesService.delete(category));

        verify(categoryRepository, never()).delete(category);
    }
}
