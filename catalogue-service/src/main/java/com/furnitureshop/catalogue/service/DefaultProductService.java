package com.furnitureshop.catalogue.service;

import com.furnitureshop.catalogue.entity.Product;
import com.furnitureshop.catalogue.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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
}
