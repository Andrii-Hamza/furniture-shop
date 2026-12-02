package com.furnitureshop.catalogue.service;

import com.furnitureshop.catalogue.entity.Product;

import java.util.Optional;

public interface ProductService {

    Optional<Product> findProduct(int productId);
}
