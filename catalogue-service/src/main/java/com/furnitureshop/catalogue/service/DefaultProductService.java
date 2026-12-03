package com.furnitureshop.catalogue.service;

import com.furnitureshop.catalogue.entity.Availability;
import com.furnitureshop.catalogue.entity.Product;
import com.furnitureshop.catalogue.entity.ProductAttribute;
import com.furnitureshop.catalogue.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class DefaultProductService implements ProductService {

    private final ProductRepository productRepository;

    @Override
    @Transactional(readOnly = true)
    public Optional<Product> findProduct(int productId) {
        return this.productRepository.findById(productId);
    }

    /**
     * id = null: the database generates it (identity), save() returns the entity with the id set.
     * The name is stripped of leading/trailing spaces: the DB check counts length(trim(name)).
     */
    @Override
    @Transactional
    public Product createProduct(String name, String description, BigDecimal price,
                                 Availability availability, List<ProductAttribute> attributes) {
        return this.productRepository.save(
                new Product(null, name.strip(), description, price, availability, attributes));
    }
}
