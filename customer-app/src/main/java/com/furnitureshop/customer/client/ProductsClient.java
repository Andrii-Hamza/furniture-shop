package com.furnitureshop.customer.client;

import com.furnitureshop.customer.entity.Product;

import java.util.Optional;

/**
 * Access to products of catalogue-service.
 */
public interface ProductsClient {

    /**
     * @return the product, or empty if catalogue-service answered 404
     */
    Optional<Product> findProduct(int productId);
}
