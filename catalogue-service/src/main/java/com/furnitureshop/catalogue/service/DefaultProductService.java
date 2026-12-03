package com.furnitureshop.catalogue.service;

import com.furnitureshop.catalogue.entity.Availability;
import com.furnitureshop.catalogue.entity.Category;
import com.furnitureshop.catalogue.entity.Color;
import com.furnitureshop.catalogue.entity.Product;
import com.furnitureshop.catalogue.entity.ProductAttribute;
import com.furnitureshop.catalogue.repository.CategoryRepository;
import com.furnitureshop.catalogue.repository.ColorRepository;
import com.furnitureshop.catalogue.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class DefaultProductService implements ProductService {

    private final ProductRepository productRepository;

    private final ColorRepository colorRepository;

    private final CategoryRepository categoryRepository;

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
                                 Availability availability, List<ProductAttribute> attributes,
                                 List<Integer> colorIds, Integer categoryId) {
        var category = categoryId == null ? null : findCategory(categoryId);
        return this.productRepository.save(new Product(null, name.strip(), description, price, availability,
                attributes, findColors(colorIds), category));
    }

    /**
     * Loaded with its parent (entity graph of CategoryRepository.findById): the response JSON contains both.
     */
    private Category findCategory(int categoryId) {
        return this.categoryRepository.findById(categoryId)
                .orElseThrow(() -> new NoSuchElementException("catalogue.errors.category.not_found"));
    }

    /**
     * Loads all colours with one query and returns them in the order of the ids.
     */
    private List<Color> findColors(List<Integer> colorIds) {
        var colorsById = new HashMap<Integer, Color>();
        this.colorRepository.findAllById(colorIds).forEach(color -> colorsById.put(color.getId(), color));
        return colorIds.stream()
                .map(colorId -> Optional.ofNullable(colorsById.get(colorId))
                        .orElseThrow(() -> new NoSuchElementException("catalogue.errors.color.not_found")))
                .toList();
    }
}
