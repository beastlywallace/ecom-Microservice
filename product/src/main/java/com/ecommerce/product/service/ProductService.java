package com.ecommerce.product.service;




import com.ecommerce.product.dto.ProductRequest;
import com.ecommerce.product.dto.ProductResponse;
import com.ecommerce.product.model.Product;
import com.ecommerce.product.repository.ProductRepository;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ProductService {
    private final ProductRepository productRepository;
    @CircuitBreaker(name="productServiceBreaker", fallbackMethod = "createProductFallback")
    public ProductResponse createProduct(ProductRequest productRequest) {
        Product product = new Product();
        updateProductFromProductRequest(product, productRequest);
        Product savedProduct = productRepository.save(product);
        return mapToProductResponse(savedProduct);
    }

    private ProductResponse mapToProductResponse(Product savedProduct) {
        ProductResponse response = new ProductResponse();
        response.setId(savedProduct.getId());
        response.setCategory(savedProduct.getCategory());
        response.setName(savedProduct.getName());
        response.setPrice(savedProduct.getPrice());
        response.setStockQuantity(savedProduct.getStockQuantity());
        response.setDescription(savedProduct.getDescription());
        response.setActive(savedProduct.getActive());
        response.setImageUrl(savedProduct.getImageUrl());
        return response;


    }

    private void updateProductFromProductRequest(Product product, ProductRequest productRequest) {
//        ProductResponse response = new ProductResponse();
        product.setCategory(productRequest.getCategory());
        product.setName(productRequest.getName());
        product.setPrice(productRequest.getPrice());
        product.setStockQuantity(productRequest.getStockQuantity());
        product.setDescription(productRequest.getDescription());
//        product.setActive(productRequest.getActive());
        product.setImageUrl(productRequest.getImageUrl());


    }

    @CircuitBreaker(name="productServiceBreaker", fallbackMethod = "updateProductFallback")
    public Optional<ProductResponse> updateProduct(Long id, ProductRequest productRequest) {
        return productRepository.findById(id)
                .map(existingProduct->{
                    updateProductFromProductRequest(existingProduct, productRequest);
                    Product savedProduct = productRepository.save(existingProduct);
                    return  mapToProductResponse(savedProduct);
        });
    }

    @CircuitBreaker(name="productServiceBreaker", fallbackMethod = "getAllProductsFallback")
    public List<ProductResponse> getAllProducts() {
        return productRepository.findByActiveTrue().stream()
                .map(this::mapToProductResponse)
                .collect(Collectors.toList());
    }

    @CircuitBreaker(name="productServiceBreaker", fallbackMethod = "deleteProductFallback")
    public boolean deleteProduct(Long id) {
       return productRepository.findById(id)
                .map(product -> {
                    product.setActive(false);
                    productRepository.save(product);
                    return true;
                }).orElse(false);
    }

    @CircuitBreaker(name="productServiceBreaker", fallbackMethod = "searchProductsFallback")
    public List<ProductResponse> searchProducts(String keyword) {
        return  productRepository.searchProducts(keyword).stream()
                .map(this::mapToProductResponse)
                .collect(Collectors.toList());
    }
    @CircuitBreaker(name="productServiceBreaker", fallbackMethod = "getProductByIdFallback")
    public Optional<ProductResponse> getProductById(String id){
        return productRepository.findByIdAndActiveTrue(Long.valueOf(id))
                .map(this::mapToProductResponse);
    }

    public ProductResponse createProductFallback(ProductRequest productRequest, Exception exception) {
        exception.printStackTrace();
        return null;
    }

    public Optional<ProductResponse> updateProductFallback(Long id, ProductRequest productRequest, Exception exception) {
        exception.printStackTrace();
        return Optional.empty();
    }

    public List<ProductResponse> getAllProductsFallback(Exception exception) {
        exception.printStackTrace();
        return Collections.emptyList();
    }

    public boolean deleteProductFallback(Long id, Exception exception) {
        exception.printStackTrace();
        return false;
    }

    public List<ProductResponse> searchProductsFallback(String keyword, Exception exception) {
        exception.printStackTrace();
        return Collections.emptyList();
    }

    public Optional<ProductResponse> getProductByIdFallback(String id, Exception exception) {
        exception.printStackTrace();
        return Optional.empty();
    }
}
