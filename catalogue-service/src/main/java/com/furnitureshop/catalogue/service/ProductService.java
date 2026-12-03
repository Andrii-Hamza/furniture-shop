package com.furnitureshop.catalogue.service;

import com.furnitureshop.catalogue.entity.Availability;
import com.furnitureshop.catalogue.entity.Product;
import com.furnitureshop.catalogue.entity.ProductAttribute;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface ProductService {

    Optional<Product> findProduct(int productId);

    /**
     * @param colorIds   colours in display order
     * @param categoryId null = no category
     * @throws java.util.NoSuchElementException if a colour or the category does not exist
     */
    Product createProduct(String name, String description, BigDecimal price,
                          Availability availability, List<ProductAttribute> attributes,
                          List<Integer> colorIds, Integer categoryId);
}
