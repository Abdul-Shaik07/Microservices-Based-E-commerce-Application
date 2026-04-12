package com.productservice.service;
import com.productservice.dto.ProductDto;
import com.productservice.event.ProductEvent;
import com.productservice.exception.*;
import com.productservice.model.Product;
import com.productservice.repository.ProductRepository;
import com.productservice.response.PageResponse;
import com.productservice.response.ProductResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

import static org.springframework.data.jpa.domain.AbstractPersistable_.id;

@Service
@RequiredArgsConstructor
@Slf4j
public class ProductService implements IProductService{
    private final ProductRepository productRepository;
    private final ModelMapper modelMapper;
    private final KafkaTemplate<String, ProductEvent> kafkaTemplate;


    @Override
    @CacheEvict(value = "products", allEntries = true)
    public ProductResponse registerProduct(ProductDto productDto) {

        if(productDto.getPrice() != null) {
            if(productDto.getPrice() <= 0) {
                throw new ProductPriceIsLessThanZeroException("price is less than 0");
            }
        }

        Product product = modelMapper.map(productDto, Product.class);


        Product savedProduct = productRepository.save(product);
        publishProductEvent(savedProduct);
        return mapToResponse(savedProduct);
    }

    @Override
    @CacheEvict(value = "products", allEntries = true)
    public ProductResponse updateProduct(ProductDto productDto, Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ProductIdNotFoundException("Id is not found to update"));

        if(product.isDeleted()) {
            throw new ProductIsDeletedException("product already deleted that you are trying to update");
        }

        if(productDto.getPrice() != null) {
            if(productDto.getPrice() <= 0) {
                throw new ProductPriceIsLessThanZeroException("product price is lessthan 0");
            }
        }

        modelMapper.map(productDto, product);
        Product savedProduct = productRepository.save(product);
        publishProductEvent(savedProduct);
        return mapToResponse(savedProduct);
    }

//    @Override
//    @Cacheable(value = "products")
//    public List<ProductResponse> findAllProducts() {
//        List<Product> products = productRepository.findByIsDeletedFalse();
//
//        if(products.isEmpty()) {
//            throw new ProductsNotFoundException("products not found");
//        }
//        return products.stream()
//                .map(this::mapToResponse).collect(Collectors.toList());
//    }

    @Override
    @CacheEvict(value = "products", allEntries = true)
    public void deleteProductById(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ProductIdNotFoundException("Product id doesn't exist to delete"));
        if(product.isDeleted()) {
            throw new IllegalStateException("product was already deleted");
        }
        product.setDeleted(true);
        productRepository.save(product);
//        if(productRepository.existsById(id)) {
//            productRepository.deleteById(id);
//            return "Product deleted successfully";
//        } else {
//            throw new ProductIdNotFoundException("Product Id doesn't exist to delete");
//        }
    }

    @Override
    @Cacheable(value = "products", key = "#id")
    public ProductResponse findProductById(Long id) {
        Product returningProduct = productRepository.findById(id)
                .orElseThrow(() -> new ProductIdNotFoundException("Product Id doesn't exist to get the product"));
        return mapToResponse(returningProduct);
    }

    @Override
    @Cacheable(value = "products", key = "#productName")
    public List<ProductResponse> findProductByName(String productName) {
        List<Product> byProductName = productRepository.findByProductNameAndIsDeletedFalse(productName);
        if(byProductName.isEmpty()) {
            throw new ProductNameNotFoundException("Product name is not found");
        }
        return  byProductName.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Cacheable(value = "products", key = "#category")
    public List<ProductResponse> findProductByCategory(String category) {
        List<Product> productByCategory = productRepository.findProductByCategory(category);
        if(productByCategory.isEmpty()) {
            throw new ProductsNotFoundByCategoryException("products not found by category called: " +category);
        }
        return productByCategory.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Cacheable(value = "products", key = "#page + ' - ' + #size + ' - ' + #sortBy")
    public PageResponse<ProductResponse> findAllProductsByPagination(int page, int size, String sortBy) {
        PageRequest pageRequest = PageRequest.of(page, size, Sort.by(sortBy));
        Page<Product> byIsDeletedFalse = productRepository.findByIsDeletedFalse(pageRequest);
//        return byIsDeletedFalse.getContent().stream().map(this::mapToResponse).toList();

        return new PageResponse<>(byIsDeletedFalse.getContent().stream().map(this::mapToResponse).toList(),
                page, size, (int) byIsDeletedFalse.getTotalElements());
    }

    @Override
    @CacheEvict(value = "products", allEntries = true)
    public PageResponse<ProductResponse> deletedProducts(int page, int size, String sortBy) {
        PageRequest pageRequest = PageRequest.of(page, size, Sort.by(sortBy));
        Page<Product> byIsDeletedTrue = productRepository.findByIsDeletedTrue(pageRequest);
        return new PageResponse<>(byIsDeletedTrue.getContent().stream().map(this::mapToResponse).toList(), page, size, (int) byIsDeletedTrue.getTotalElements());

    }

    @Override
    @CacheEvict(value = {"products", "deleted-products"}, allEntries = true)
    public String restoreProduct(Long id) {
        // System.out.println("Hello ");
        Product idNotFound = productRepository.findById(id).orElseThrow(() -> new ProductIdNotFoundException("Id not found"));
       // System.out.println("Before: " + idNotFound.isDeleted());
        idNotFound.setDeleted(false);
       // System.out.println("After: " + idNotFound.isDeleted());
        productRepository.save(idNotFound);
        return "Product Restored with an Id: " +id;
    }

    private ProductResponse mapToResponse(Product product) {
        return modelMapper.map(product, ProductResponse.class);
    }

    public void publishProductEvent(Product product) {

        ProductEvent productEvent = new ProductEvent(product.getId(), product.getStock());
        log.info("Received PRODUCT EVENT: {}", productEvent);
        kafkaTemplate.send("product-topic-v1", productEvent);
        log.info("Product Event SENT for productId:{}", product.getId());
    }
}
