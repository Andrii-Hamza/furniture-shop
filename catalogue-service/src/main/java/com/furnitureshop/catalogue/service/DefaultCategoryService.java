package com.furnitureshop.catalogue.service;

import com.furnitureshop.catalogue.entity.Category;
import com.furnitureshop.catalogue.repository.CategoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.NoSuchElementException;

@Service
@RequiredArgsConstructor
public class DefaultCategoryService implements CategoryService {

    private final CategoryRepository categoryRepository;

    /**
     * Duplicate names are caught by the unique index, not by a pre-check query (see DefaultColorService).
     */
    @Override
    @Transactional
    public Category createCategory(String name, Integer parentId) {
        var parent = parentId == null ? null : findParent(parentId);
        return this.categoryRepository.save(new Category(null, name.strip(), parent));
    }

    private Category findParent(int parentId) {
        var parent = this.categoryRepository.findById(parentId)
                .orElseThrow(() -> new NoSuchElementException("catalogue.errors.category.not_found"));
        // Only a top-level category can have subcategories. The null check does not load the lazy parent.
        if (parent.getParent() != null) {
            throw new CategoryTooDeepException();
        }
        return parent;
    }
}
