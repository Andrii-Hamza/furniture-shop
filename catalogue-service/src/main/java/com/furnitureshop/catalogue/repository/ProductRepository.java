package com.furnitureshop.catalogue.repository;

import com.furnitureshop.catalogue.entity.Product;
import org.springframework.data.repository.CrudRepository;

/**
 * Spring Data generates the implementation at startup: findById, findAll, save, deleteById, etc.
 */
public interface ProductRepository extends CrudRepository<Product, Integer> {
}
