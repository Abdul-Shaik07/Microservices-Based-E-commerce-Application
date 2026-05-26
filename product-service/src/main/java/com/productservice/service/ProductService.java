package com.productservice.service;
import com.productservice.client.InventoryClient;
import com.productservice.dto.ProductDto;
import com.productservice.dto.SizeStockRequest;
import com.productservice.enums.Size;
import com.productservice.event.ProductEvent;
import com.productservice.event.SizeStockEvent;
import com.productservice.exception.*;
import com.productservice.model.Product;
import com.productservice.repository.ProductRepository;
import com.productservice.response.InventoryResponse;
import com.productservice.response.PageResponse;
import com.productservice.response.ProductResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class ProductService implements IProductService{
    private final ProductRepository productRepository;
    private final ModelMapper modelMapper;
    private final KafkaTemplate<String, ProductEvent> kafkaTemplate;
    private final InventoryClient inventoryClient;

    @Override
    @CacheEvict(value = "products", allEntries = true)
    public ProductResponse registerProduct(ProductDto productDto) {

        if(productDto.getPrice() != null && productDto.getPrice() <= 0) {
            throw new ProductPriceIsLessThanZeroException("price is less than 0");
        }
        log.info("before validate stock method");
        validateStock(productDto);

        log.info("after validate stock method");

        Product product = modelMapper.map(productDto, Product.class);
        log.info("Product: {}", product);
        Product savedProduct = productRepository.save(product);
        publishProductEvent(savedProduct, productDto);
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
                throw new ProductPriceIsLessThanZeroException("product price is  less than 0");
            }
        }

        validateStock(productDto);
        modelMapper.map(productDto, product);
        Product savedProduct = productRepository.save(product);
        publishProductEvent(savedProduct, productDto);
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
        return new PageResponse<>(byIsDeletedFalse.getContent().stream().map(this::mapToBasicResponse).toList(),
                page, size, (int) byIsDeletedFalse.getTotalElements());
    }

    @Override
    @CacheEvict(value = "products", allEntries = true)
    public PageResponse<ProductResponse> deletedProducts(int page, int size, String sortBy) {
        PageRequest pageRequest = PageRequest.of(page, size, Sort.by(sortBy));
        Page<Product> byIsDeletedTrue = productRepository.findByIsDeletedTrue(pageRequest);
        return new PageResponse<>(byIsDeletedTrue.getContent().stream()
                .map(this::mapToResponse).toList(), page, size, (int) byIsDeletedTrue.getTotalElements());

    }

    @Override
    @CacheEvict(value = {"products", "deleted-products"}, allEntries = true)
    public String restoreProduct(Long id) {
        // System.out.println("Hello ");
        Product idNotFound = productRepository.findById(id)
                .orElseThrow(() -> new ProductIdNotFoundException("Id not found"));
       // System.out.println("Before: " + idNotFound.isDeleted());
        idNotFound.setDeleted(false);
       // System.out.println("After: " + idNotFound.isDeleted());
        productRepository.save(idNotFound);
        return "Product Restored with an Id: " +id;
    }

    @Override
    public PageResponse<ProductResponse> findAllProductsWithStock(int page, int size, String sortBy) {
        PageRequest pageRequest = PageRequest.of(page, size, Sort.by(sortBy));

        Page<Product> products = productRepository.findByIsDeletedFalse(pageRequest);

        List<ProductResponse> response = products.getContent().stream()
                .map(this::mapToResponse) // 🔥 includes inventory
                .toList();

        return new PageResponse<>(response, page, size, (int) products.getTotalElements());
    }

    private ProductResponse mapToBasicResponse(Product product) {
        return modelMapper.map(product, ProductResponse.class);
    }

    public ProductResponse mapToResponse(Product product) {

        ProductResponse productResponse = modelMapper.map(product, ProductResponse.class);

        try {
            List<InventoryResponse> stockByProduct = inventoryClient.getStockByProduct(product.getId());
            productResponse.setSizeStock(stockByProduct);
        } catch (Exception e) {
            log.error("Inventory service failed for productId: {}", product.getId());
            productResponse.setSizeStock(List.of()); // fallback
        }

        return productResponse;

    }

    private void validateStock(ProductDto productDto) {
        Set<Size> sizes = new HashSet<>(productDto.getSizes());
        Set<Size> stockSizes = productDto.getStock().stream()
                .map(SizeStockRequest::getSize)
                .collect(Collectors.toSet());
        if (!sizes.equals(stockSizes)) {
            throw new RuntimeException("Sizes and stock mismatch");
        }
        if (productDto.getStock().size() != stockSizes.size()) {
            throw new RuntimeException("Duplicate sizes in stock");
        }
    }

    public void publishProductEvent(Product product, ProductDto productDto) {

        List<SizeStockEvent> stockList = productDto.getStock().stream().map(s -> {
                    SizeStockEvent sizeStockEvent = new SizeStockEvent();
                    sizeStockEvent.setQuantity(s.getQuantity());
                    sizeStockEvent.setSize(String.valueOf(s.getSize()));
                    return sizeStockEvent;
                }).toList();
        ProductEvent productEvent = new ProductEvent();
        productEvent.setProductId(product.getId());
        productEvent.setProductName(product.getProductName());
        productEvent.setSizeStock(stockList);
        log.info("Sending PRODUCT EVENT: {}", productEvent);
        kafkaTemplate.send("product-topic-v1", productEvent);
        log.info("Product Event SENT for productId:{}", product.getId());
    }
}
