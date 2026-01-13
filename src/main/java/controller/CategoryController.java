package controller;

import exceptions.AlreadyExistsException;
import exceptions.ResourceNotFoundException;
import model.Category;
import response.ApiResponse;
import service.category.ICategoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import static org.springframework.http.HttpStatus.*;

@RequiredArgsConstructor
@RestController
@RequestMapping("${api.prefix}/categories")
public class CategoryController {

    private final ICategoryService categories;

    // GET /api/v1/categories
    @GetMapping
    public ResponseEntity<ApiResponse> listCategories() {
        try {
            List<Category> results = categories.getAllCategories();
            return ResponseEntity.ok(new ApiResponse("Categories loaded", results));
        } catch (Exception e) {
            return ResponseEntity.status(INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse("Failed to load categories", null));
        }
    }

    // POST /api/v1/categories
    @PostMapping
    public ResponseEntity<ApiResponse> createCategory(@RequestBody Category payload) {
        try {
            Category created = categories.addCategory(payload);
            return ResponseEntity.status(CREATED)
                    .body(new ApiResponse("Category created", created));
        } catch (AlreadyExistsException e) {
            return ResponseEntity.status(CONFLICT)
                    .body(new ApiResponse(e.getMessage(), null));
        }
    }

    // GET /api/v1/categories/{id}
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse> findById(@PathVariable Long id) {
        try {
            Category found = categories.getCategoryById(id);
            return ResponseEntity.ok(new ApiResponse("Category found", found));
        } catch (ResourceNotFoundException e) {
            return ResponseEntity.status(NOT_FOUND)
                    .body(new ApiResponse(e.getMessage(), null));
        }
    }

    // GET /api/v1/categories/by-name/{name}
    @GetMapping("/by-name/{name}")
    public ResponseEntity<ApiResponse> findByName(@PathVariable String name) {
        try {
            Category found = categories.getCategoryByName(name);
            return ResponseEntity.ok(new ApiResponse("Category found", found));
        } catch (ResourceNotFoundException e) {
            return ResponseEntity.status(NOT_FOUND)
                    .body(new ApiResponse(e.getMessage(), null));
        }
    }

    // DELETE /api/v1/categories/{id}
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse> remove(@PathVariable Long id) {
        try {
            categories.deleteCategoryById(id);
            return ResponseEntity.ok(new ApiResponse("Category deleted", null));
        } catch (ResourceNotFoundException e) {
            return ResponseEntity.status(NOT_FOUND)
                    .body(new ApiResponse(e.getMessage(), null));
        }
    }

    // PUT /api/v1/categories/{id}
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse> edit(@PathVariable Long id, @RequestBody Category updates) {
        try {
            Category saved = categories.updateCategory(updates, id);
            return ResponseEntity.ok(new ApiResponse("Category updated", saved));
        } catch (ResourceNotFoundException e) {
            return ResponseEntity.status(NOT_FOUND)
                    .body(new ApiResponse(e.getMessage(), null));
        }
    }
}
