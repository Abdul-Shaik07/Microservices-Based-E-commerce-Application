package com.productservice.service;

import com.productservice.dto.ProductDto;
import com.productservice.response.PageResponse;
import com.productservice.response.ProductResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

public interface IProductService {

    ProductResponse registerProduct(ProductDto productDto);
    ProductResponse updateProduct(ProductDto productDto, Long id);
//     List<ProductResponse> findAllProducts();
    void deleteProductById(Long id);
    ProductResponse findProductById(Long id);
    List<ProductResponse> findProductByName(String productName);
    List<ProductResponse> findProductByCategory(String category);
    PageResponse<ProductResponse> findAllProductsByPagination(int page, int size, String sortBy);
    PageResponse<ProductResponse> deletedProducts(int page, int size, String sortBy);
    String restoreProduct(Long id);
    PageResponse<ProductResponse> findAllProductsWithStock(int page, int size, String sortBy);
}
