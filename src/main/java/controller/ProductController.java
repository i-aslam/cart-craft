package controller;

import dto.ProductDto;
import exceptions.ResourceNotFoundException;
import model.Product;
import request.AddProductRequest;
import request.ProductUpdateRequest;
import response.ApiResponse;
import service.product.IProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.springframework.http.HttpStatus.INTERNAL_SERVER_ERROR;
import static org.springframework.http.HttpStatus.NOT_FOUND;

@RequiredArgsConstructor
@RestController
@RequestMapping("${api.prefix}/products")
public class ProductController {

    private final IProductService products;

    // GET /api/v1/products
    @GetMapping
    public ResponseEntity<ApiResponse> listAll() {
        try {
            List<Product> all = products.getAllProducts();
            List<ProductDto> dtoList = products.getConvertedProducts(all);
            return ResponseEntity.ok(new ApiResponse("Products loaded", dtoList));
        } catch (Exception e) {
            return ResponseEntity.status(INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse("Failed to load products", e.getMessage()));
        }
    }

    // GET /api/v1/products/{id}
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse> getOne(@PathVariable Long id) {
        try {
            Product found = products.getProductById(id);
            return ResponseEntity.ok(new ApiResponse("Product found", products.convertToDto(found)));
        } catch (ResourceNotFoundException e) {
            return ResponseEntity.status(NOT_FOUND).body(new ApiResponse(e.getMessage(), null));
        }
    }

    // POST /api/v1/products
    @PostMapping
    public ResponseEntity<ApiResponse> create(@RequestBody AddProductRequest payload) {
        try {
            Product created = products.addProduct(payload);
            return ResponseEntity.ok(new ApiResponse("Product created", products.convertToDto(created)));
        } catch (Exception e) {
            return ResponseEntity.status(INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse("Create failed", e.getMessage()));
        }
    }

    // PUT /api/v1/products/{id}
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse> edit(@PathVariable Long id, @RequestBody ProductUpdateRequest changes) {
        try {
            Product updated = products.updateProduct(changes, id);
            return ResponseEntity.ok(new ApiResponse("Product updated", products.convertToDto(updated)));
        } catch (ResourceNotFoundException e) {
            return ResponseEntity.status(NOT_FOUND).body(new ApiResponse(e.getMessage(), null));
        }
    }

    // DELETE /api/v1/products/{id}
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse> remove(@PathVariable Long id) {
        try {
            products.deleteProductById(id);
            Map<String, Object> data = Map.of("deletedProductId", id);
            return ResponseEntity.ok(new ApiResponse("Product deleted", data));
        } catch (ResourceNotFoundException e) {
            return ResponseEntity.status(NOT_FOUND).body(new ApiResponse(e.getMessage(), null));
        }
    }

    /**
     * Search endpoint (keeps your functionality but avoids having 5+ separate weird URLs)
     * GET /api/v1/products/search?name=x&brand=y&category=z
     */
    @GetMapping("/search")
    public ResponseEntity<ApiResponse> search(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String brand,
            @RequestParam(required = false) String category
    ) {
        try {
            List<Product> result;

            // Choose the best match based on what was provided
            if (name != null && brand != null) {
                result = products.getProductsByBrandAndName(brand, name);
            } else if (category != null && brand != null) {
                result = products.getProductsByCategoryAndBrand(category, brand);
            } else if (name != null) {
                result = products.getProductsByName(name);
            } else if (brand != null) {
                result = products.getProductsByBrand(brand);
            } else if (category != null) {
                result = products.getProductsByCategory(category);
            } else {
                return ResponseEntity.status(400)
                        .body(new ApiResponse("Provide at least one filter: name, brand, or category", null));
            }

            if (result.isEmpty()) {
                return ResponseEntity.status(NOT_FOUND).body(new ApiResponse("No matching products", null));
            }

            return ResponseEntity.ok(new ApiResponse("Search results", products.getConvertedProducts(result)));
        } catch (Exception e) {
            return ResponseEntity.status(INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse("Search failed", e.getMessage()));
        }
    }

    // GET /api/v1/products/count?brand=...&name=...
    @GetMapping("/count")
    public ResponseEntity<ApiResponse> countByBrandAndName(
            @RequestParam String brand,
            @RequestParam String name
    ) {
        try {
            long count = products.countProductsByBrandAndName(brand, name);

            Map<String, Object> details = new HashMap<>();
            details.put("brand", brand);
            details.put("name", name);
            details.put("count", count);

            return ResponseEntity.ok(new ApiResponse("Count computed", details));
        } catch (Exception e) {
            return ResponseEntity.status(INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse("Count failed", e.getMessage()));
        }
    }
}
