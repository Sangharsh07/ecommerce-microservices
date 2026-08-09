package controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import service.ProductService;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import dto.ApiResponse;
import dto.ProductRequest;
import dto.ProductResponse;

import java.util.List;

@RestController
@RequestMapping("/products")   // Base path (gateway strips /api prefix)
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;

    @GetMapping
    public ApiResponse<List<ProductResponse>> getAllProducts() {
        return ApiResponse.success(productService.getAllProducts());
    }

    @GetMapping("/{id}")
    public ApiResponse<ProductResponse> getProductById(@PathVariable Long id) {
        return ApiResponse.success(productService.getProductById(id));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)  // Returns HTTP 201 instead of 200
    public ApiResponse<ProductResponse> createProduct(
            @Valid @RequestBody ProductRequest request) {
        return ApiResponse.success(productService.createProduct(request));
    }

    @PutMapping("/{id}")
    public ApiResponse<ProductResponse> updateProduct(
            @PathVariable Long id,
            @Valid @RequestBody ProductRequest request) {
        return ApiResponse.success(productService.updateProduct(id, request));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)  // Returns HTTP 204 with no body
    public void deleteProduct(@PathVariable Long id) {
        productService.deleteProduct(id);
    }
}
