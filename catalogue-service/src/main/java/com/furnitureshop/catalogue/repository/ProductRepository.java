package com.furnitureshop.catalogue.repository;

import com.furnitureshop.catalogue.entity.Product;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.repository.CrudRepository;

import java.util.Optional;

/**
 * Spring Data generates the implementation at startup: findById, findAll, save, deleteById, etc.
 */
public interface ProductRepository extends CrudRepository<Product, Integer> {

    /**
     * Same as the generated findById, but loads the colours, the category and its parent in the same SQL query
     * (left joins). Without it the lazy associations would be read by Jackson after the transaction is closed
     * (open-in-view: false) and fail with LazyInitializationException.
     */
    @Override
    @EntityGraph(attributePaths = {"colors", "category.parent"})
    Optional<Product> findById(Integer id);
}
