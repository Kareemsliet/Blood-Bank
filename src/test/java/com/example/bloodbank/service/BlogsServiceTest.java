package com.example.bloodbank.service;

import com.example.bloodbank.dto.request.BlogRequest;
import com.example.bloodbank.entity.BlogEntity;
import com.example.bloodbank.exception.NotFoundIDException;
import com.example.bloodbank.repository.BlogRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class BlogsServiceTest {

    private BlogRepository blogRepository;
    private BlogsService blogsService;

    @BeforeEach
    void setUp() {
        blogRepository = mock(BlogRepository.class);
        blogsService = new BlogsService(blogRepository);
    }

    @Test
    void findByIdReturnsBlogWhenFound() {
        BlogEntity blog = new BlogEntity();
        when(blogRepository.findById(7L)).thenReturn(Optional.of(blog));

        assertSame(blog, blogsService.findById(7L));
    }

    @Test
    void findByIdThrowsWhenBlogDoesNotExist() {
        when(blogRepository.findById(7L)).thenReturn(Optional.empty());

        NotFoundIDException exception = assertThrows(
                NotFoundIDException.class,
                () -> blogsService.findById(7L)
        );

        assertEquals("Blog with id 7 not found", exception.getMessage());
    }

    @Test
    void createSavesBlogWithRequestFieldsAndCreationTime() {
        BlogRequest request = new BlogRequest();
        request.setTitle("Blood donation");
        request.setContent("Information about donating blood.");
        request.setCategoryId(4L);
        when(blogRepository.save(any(BlogEntity.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        blogsService.create(request);

        var savedBlog = org.mockito.ArgumentCaptor.forClass(BlogEntity.class);
        verify(blogRepository).save(savedBlog.capture());
        assertEquals("Blood donation", savedBlog.getValue().getTitle());
        assertEquals(4L, savedBlog.getValue().getCategoryId());
        assertNotNull(savedBlog.getValue().getCreatedAt());
    }
}
