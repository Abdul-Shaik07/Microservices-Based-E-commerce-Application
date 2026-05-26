package com.productservice.controller;
import com.productservice.dto.ProductDto;
import com.productservice.response.PageResponse;
import com.productservice.response.ProductResponse;
import com.productservice.service.ProductService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/products/api")
@RequiredArgsConstructor
@Slf4j
public class ProductController {
    private final ProductService productService;

    @PostMapping("/admin/registerProduct")
    public ResponseEntity<ProductResponse> registerProduct(@RequestBody ProductDto productDto)  {
        log.info("controller");
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(productService.registerProduct(productDto));
    }

    @PutMapping("/admin/updateProduct/{id}")
    public ResponseEntity<ProductResponse> updateProduct(@PathVariable Long id,
                                                         @RequestBody ProductDto productDto) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(productService.updateProduct(productDto, id));
    }

    @DeleteMapping("/admin/deleteProductById/{id}")
    public ResponseEntity<String> deleteProductById(@PathVariable Long id) {
        productService.deleteProductById(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/admin/getAllProducts")
    public ResponseEntity<PageResponse<ProductResponse>> getAllProductsAdmin(@RequestParam(defaultValue = "0") int page,
                                                                             @RequestParam(defaultValue = "5") int size,
                                                                             @RequestParam(defaultValue = "id") String sortBy) {
        return ResponseEntity.ok(productService.findAllProductsWithStock(page, size, sortBy));
    }

    @GetMapping("/admin/deletedProducts")
    public ResponseEntity<PageResponse<ProductResponse>> deletedProducts(@RequestParam(defaultValue = "0") int page,
                                                                         @RequestParam(defaultValue = "5") int size,
                                                                         @RequestParam(defaultValue = "id") String sortBy) {
        return ResponseEntity.status(200).body(productService.deletedProducts(page, size, sortBy));
    }

    @PutMapping("/admin/restoreProducts/{id}")
    public ResponseEntity<String> restoreProducts(@PathVariable Long id) {
        return ResponseEntity.status(200).body(productService.restoreProduct(id));
    }

//    @GetMapping("/findAllProducts")
//    public ResponseEntity<List<ProductResponse>> findAllProducts() {
//        return ResponseEntity.ok(productService.findAllProducts());
//    }

    @GetMapping("/public/getAllProductsPublic")
    public ResponseEntity<PageResponse<ProductResponse>> getAllProductsPublic(@RequestParam(defaultValue = "0") int page,
                                                                               @RequestParam(defaultValue = "5") int size,
                                                                               @RequestParam(defaultValue = "id") String sortBy) {
        return ResponseEntity.status(200).body(productService.findAllProductsByPagination(page, size, sortBy));
    }

    @GetMapping("/public/getProductById/{id}")
    public ResponseEntity<ProductResponse> findProductById(@PathVariable Long id) {
        return ResponseEntity.ok(productService.findProductById(id));
    }

    @GetMapping("/public/productByName")
    public ResponseEntity<List<ProductResponse>> findByProductName(@RequestParam("productName") String productName) {
        return ResponseEntity.ok(productService.findProductByName(productName));
    }

    @GetMapping("/public/productByCategory")
    public ResponseEntity<List<ProductResponse>> findProductByCategory(@RequestParam("category") String category) {
        return ResponseEntity.ok(productService.findProductByCategory(category));
    }
}