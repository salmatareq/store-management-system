
package com.example.demo.controller;

import com.example.demo.dto.request.CategoryRequest;
import com.example.demo.dto.response.CategoryResponse;
import com.example.demo.dto.response.ProductResponse;
import com.example.demo.service.CategoryService;

import tools.jackson.databind.json.JsonMapper;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.Mockito.*;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(CategoryController.class)
class CategoryControllerTest {

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private JsonMapper jsonMapper;

    @MockitoBean
    private CategoryService categoryService;

    @Test
    void getAllCategories_shouldReturnList() throws Exception {

        when(categoryService.getAllCategories())
                .thenReturn(List.of(
                        new CategoryResponse(1L, "Laptops", 2, 5000)
                ));

        mockMvc.perform(get("/api/categories"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].name").value("Laptops"))
                .andExpect(jsonPath("$[0].productCount").value(2));
    }

    @Test
    void getCategoryById_shouldReturnCategory() throws Exception {

        when(categoryService.getCategoryById(1L))
                .thenReturn(
                        new CategoryResponse(1L, "Laptops", 2, 5000)
                );

        mockMvc.perform(get("/api/categories/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Laptops"));
    }

    @Test
    void createCategory_shouldReturnCreatedCategory() throws Exception {

        CategoryRequest request = new CategoryRequest("Monitors");

        when(categoryService.createCategory(any(CategoryRequest.class)))
                .thenReturn(
                        new CategoryResponse(3L, "Monitors", 0, 0)
                );

        mockMvc.perform(post("/api/categories")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(3))
                .andExpect(jsonPath("$.name").value("Monitors"));
    }

    @Test
    void createCategory_shouldReturnBadRequest_whenNameIsBlank() throws Exception {

        mockMvc.perform(post("/api/categories")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\" \"}"))
                .andExpect(status().isBadRequest());

        verify(categoryService, never())
                .createCategory(any(CategoryRequest.class));
    }

    @Test
    void updateCategory_shouldReturnUpdatedCategory() throws Exception {

        CategoryRequest request = new CategoryRequest("Gaming Laptops");

        when(categoryService.updateCategory(eq(1L), any(CategoryRequest.class)))
                .thenReturn(
                        new CategoryResponse(1L, "Gaming Laptops", 1, 2000)
                );

        mockMvc.perform(put("/api/categories/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Gaming Laptops"));
    }

    @Test
    void deleteCategory_shouldReturnNoContent() throws Exception {

        doNothing().when(categoryService).deleteCategory(1L);

        mockMvc.perform(delete("/api/categories/1"))
                .andExpect(status().isNoContent());

        verify(categoryService).deleteCategory(1L);
    }

    @Test
    void getCategoryProducts_shouldReturnProducts() throws Exception {

        when(categoryService.getCategoryProducts(1L))
                .thenReturn(List.of());

        mockMvc.perform(get("/api/categories/1/products"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
    }
}
