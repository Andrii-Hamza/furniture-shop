package com.furnitureshop.catalogue.service;

import com.furnitureshop.catalogue.entity.Category;

public interface CategoryService {

    /**
     * @param parentId null for a top-level category
     * @throws java.util.NoSuchElementException if the parent does not exist
     * @throws CategoryTooDeepException if the parent is itself a subcategory
     * @throws org.springframework.dao.DataIntegrityViolationException if the parent already has a category with this name
     */
    Category createCategory(String name, Integer parentId);
}
