package com.furnitureshop.catalogue.repository;

import com.furnitureshop.catalogue.entity.Category;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.repository.CrudRepository;

import java.util.Optional;

public interface CategoryRepository extends CrudRepository<Category, Integer> {

    /**
     * Loads the parent in the same query: a category is returned in JSON with its parent
     * (product card breadcrumbs), after the transaction is closed.
     */
    @Override
    @EntityGraph(attributePaths = "parent")
    Optional<Category> findById(Integer id);
}
