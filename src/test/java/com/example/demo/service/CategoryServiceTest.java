package com.example.demo.service;

import com.example.demo.dto.request.CategoryRequest;
import com.example.demo.dto.response.CategoryResponse;
import com.example.demo.entity.Category;
import com.example.demo.entity.Product;
import com.example.demo.repository.CategoryRepository;
import com.example.demo.repository.ProductRepository;
import com.example.demo.exception.ResourceNotFoundException;
import com.example.demo.exception.DuplicateResourceException;
import com.example.demo.exception.BusinessRuleException;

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
class CategoryServiceTest {

    @Mock
    private CategoryRepository categoryRepository;

    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private CategoryService categoryService;

    @Test
    void getAllCategories_shouldReturnCategoriesWithStatistics() {

        Category category = new Category("Laptops");
        category.setId(1L);

        when(categoryRepository.findAll())
                .thenReturn(List.of(category));

        when(productRepository.findAllByCategory_Id(1L))
                .thenReturn(List.of(
                        createProduct(category, 100, 2),
                        createProduct(category, 50, 3)
                ));

        List<CategoryResponse> result =
                categoryService.getAllCategories();

        assertEquals(1, result.size());
        assertEquals("Laptops", result.get(0).getName());
        assertEquals(2, result.get(0).getProductCount());
        assertEquals(350, result.get(0).getInventoryValue());
    }

    @Test
    void getCategoryById_shouldReturnCategory_whenExists() {

        Category category = new Category("Laptops");
        category.setId(1L);

        when(categoryRepository.findById(1L))
                .thenReturn(Optional.of(category));

        when(productRepository.findAllByCategory_Id(1L))
                .thenReturn(List.of());

        CategoryResponse result =
                categoryService.getCategoryById(1L);

        assertEquals("Laptops", result.getName());
        assertEquals(0, result.getProductCount());
        assertEquals(0, result.getInventoryValue());
    }

    @Test
    void getCategoryById_shouldThrowException_whenNotFound() {

        when(categoryRepository.findById(99L))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> categoryService.getCategoryById(99L)
        );
    }

    @Test
    void createCategory_shouldThrowException_whenNameAlreadyExists() {

        CategoryRequest request = new CategoryRequest("Laptops");

        when(categoryRepository.existsByName("Laptops"))
                .thenReturn(true);

        assertThrows(
                DuplicateResourceException.class,
                () -> categoryService.createCategory(request)
        );

        verify(categoryRepository, never()).save(any(Category.class));
    }

    @Test
    void createCategory_shouldSaveCategory_whenNameIsUnique() {

        CategoryRequest request = new CategoryRequest("Monitors");

        when(categoryRepository.existsByName("Monitors"))
                .thenReturn(false);

        when(categoryRepository.save(any(Category.class)))
                .thenAnswer(invocation -> {
                    Category saved = invocation.getArgument(0);
                    saved.setId(3L);
                    return saved;
                });

        when(productRepository.findAllByCategory_Id(3L))
                .thenReturn(List.of());

        CategoryResponse result =
                categoryService.createCategory(request);

        assertEquals(3L, result.getId());
        assertEquals("Monitors", result.getName());

        verify(categoryRepository).save(any(Category.class));
    }

    @Test
    void updateCategory_shouldThrowException_whenCategoryNotFound() {

        when(categoryRepository.findById(99L))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> categoryService.updateCategory(
                        99L, new CategoryRequest("Monitors"))
        );
    }

    @Test
    void updateCategory_shouldThrowException_whenNameBelongsToAnotherCategory() {

        Category category = new Category("Laptops");
        category.setId(1L);

        when(categoryRepository.findById(1L))
                .thenReturn(Optional.of(category));

        when(categoryRepository.existsByNameAndIdNot("Accessories", 1L))
                .thenReturn(true);

        assertThrows(
                DuplicateResourceException.class,
                () -> categoryService.updateCategory(
                        1L, new CategoryRequest("Accessories"))
        );
    }

    @Test
    void deleteCategory_shouldThrowException_whenCategoryHasProducts() {

        Category category = new Category("Laptops");
        category.setId(1L);

        when(categoryRepository.findById(1L))
                .thenReturn(Optional.of(category));

        when(productRepository.existsByCategory_Id(1L))
                .thenReturn(true);

        assertThrows(
                BusinessRuleException.class,
                () -> categoryService.deleteCategory(1L)
        );

        verify(categoryRepository, never()).delete(any(Category.class));
    }

    @Test
    void deleteCategory_shouldDelete_whenCategoryHasNoProducts() {

        Category category = new Category("Laptops");
        category.setId(1L);

        when(categoryRepository.findById(1L))
                .thenReturn(Optional.of(category));

        when(productRepository.existsByCategory_Id(1L))
                .thenReturn(false);

        categoryService.deleteCategory(1L);

        verify(categoryRepository).delete(category);
    }

    private Product createProduct(
            Category category, int price, int stock) {

        Product product = new Product();
        product.setName("Test Product");
        product.setPrice(price);
        product.setStock(stock);
        product.setCategory(category);

        return product;
    }
}
