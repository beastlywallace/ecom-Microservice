package com.ecommerce.order.service;

import com.ecommerce.order.clients.ProductServiceClient;
import com.ecommerce.order.clients.UserServiceClient;
import com.ecommerce.order.dto.CartItemRequest;
import com.ecommerce.order.dto.ProductResponse;
import com.ecommerce.order.dto.UserResponse;
import com.ecommerce.order.model.CartItem;

import com.ecommerce.order.repository.CartItemRepository;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class CartService {
    private final CartItemRepository cartItemRepository;
    private final ProductServiceClient productServiceClient;
    private final UserServiceClient userServiceClient;
    int attempt = 0;
//    @CircuitBreaker(name="productService", fallbackMethod = "addToCartFallBack")
    @Retry(name="retryBreaker", fallbackMethod = "addToCartFallBack")
    public boolean addToCart(String userId, CartItemRequest request) {
        System.out.println("Attempts : " + ++attempt);
        // Look for product
        ProductResponse productResponse;
        try {
            productResponse = productServiceClient.getProductDetails(request.getProductId());
            if (productResponse == null
                    || productResponse.getStockQuantity() == null
                    || productResponse.getStockQuantity() < request.getQuantity())
                return false;

            UserResponse userResponse = userServiceClient.getUsersDetails(userId);
            if(userResponse == null)
                return false;
        } catch (RestClientException e) {
            return false;
        }

        if (userId != null) userId = userId.trim();
        String productId = request.getProductId() != null ? request.getProductId().trim() : null;

        //find item for user and product, check if it already has that product
        CartItem existingCartItem = cartItemRepository.findByUserIdAndProductId(userId, productId);
        if(existingCartItem != null) {
            //update qtn
            existingCartItem.setQuantity(existingCartItem.getQuantity() + request.getQuantity());
            existingCartItem.setPrice(BigDecimal.valueOf(1000.00));
            cartItemRepository.save(existingCartItem);
        }else{
            //create new cart item
            CartItem cartItem = new CartItem();
            cartItem.setUserId(userId);
            cartItem.setProductId(productId);
            cartItem.setQuantity(request.getQuantity());
            cartItem.setPrice(BigDecimal.valueOf(1000.00));
            cartItemRepository.save(cartItem);

        }
        return true;


    }


    public boolean addToCartFallBack(String userId, CartItemRequest request,
                                     Exception exception){
        exception.printStackTrace();
        return false;
    }
    @CircuitBreaker(name="cartServiceBreaker", fallbackMethod = "deleteItemFromCartFallback")
    public boolean deleteItemFromCart(String userId, String productId) {
        if (userId != null) userId = userId.trim();
        if (productId != null) productId = productId.trim();
        CartItem cartItem = cartItemRepository.findByUserIdAndProductId(userId, productId);
        if(cartItem != null){
            cartItemRepository.delete(cartItem);
            return true;
        }
        return false;
    }

    @CircuitBreaker(name="cartServiceBreaker", fallbackMethod = "getCartFallback")
    public List<CartItem> getCart(String userId) {
        if (userId != null) userId = userId.trim();
        return cartItemRepository.findByUserId(userId);
    }

    @CircuitBreaker(name="cartServiceBreaker", fallbackMethod = "clearCartFallback")
    public void clearCart(String userId) {
        if (userId != null) userId = userId.trim();
        cartItemRepository.deleteByUserId(userId);
    }

    public boolean deleteItemFromCartFallback(String userId, String productId, Exception exception) {
        exception.printStackTrace();
        return false;
    }

    public List<CartItem> getCartFallback(String userId, Exception exception) {
        exception.printStackTrace();
        return java.util.Collections.emptyList();
    }

    public void clearCartFallback(String userId, Exception exception) {
        exception.printStackTrace();
    }
}
