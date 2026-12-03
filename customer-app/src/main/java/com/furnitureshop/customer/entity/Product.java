package com.furnitureshop.customer.entity;

import java.math.BigDecimal;
import java.util.List;

/**
 * Product as returned by catalogue-service API. Not a JPA entity: customer-app has no database.
 */
public record Product(Integer id, String name, String description, BigDecimal price,
                      Availability availability, List<ProductAttribute> attributes) {
}
