package com.example.demo.controller;
import com.example.demo.service.CategoryService;
import org.springframework.web.bind.annotation.*;
import com.example.demo.dto.response.CategoryResponse;
import java.util.List;
import com.example.demo.dto.request.CategoryRequest;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import com.example.demo.dto.response.ProductResponse;

@RestController
@RequestMapping("/api/categories")

public class CategoryController {
    private final CategoryService categoryService;
    public CategoryController (CategoryService categoryService){
        this.categoryService = categoryService;
    }

    @GetMapping
    public List<CategoryResponse> getAllCategories(){
        return categoryService.getAllCategories();
    }

    @GetMapping("/{id}")
    public CategoryResponse getCategoryById(@PathVariable Long id){
        return categoryService.getCategoryById(id);
    }

    @PostMapping
    public CategoryResponse createCategory(@Valid @RequestBody CategoryRequest request){

        return categoryService.createCategory(request);

    }

    @PutMapping("/{id}")
    public CategoryResponse updateCategory(@PathVariable Long id, @Valid @RequestBody CategoryRequest request){
        return categoryService.updateCategory(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void>  deleteCategory(@PathVariable Long id){
        categoryService.deleteCategory(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/products")
    public List<ProductResponse> getCategoryProducts(@PathVariable Long id) {
        return categoryService.getCategoryProducts(id);
    }
}
