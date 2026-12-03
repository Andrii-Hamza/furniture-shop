package com.furnitureshop.catalogue.service;

import com.furnitureshop.catalogue.entity.Availability;
import com.furnitureshop.catalogue.entity.Product;
import com.furnitureshop.catalogue.entity.ProductAttribute;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface ProductService {

    Optional<Product> findProduct(int productId);

    Product createProduct(String name, String description, BigDecimal price,
                          Availability availability, List<ProductAttribute> attributes);
}
