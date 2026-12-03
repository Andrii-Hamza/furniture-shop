package com.furnitureshop.customer.entity;

import java.math.BigDecimal;
import java.util.List;

/**
 * Product as returned by catalogue-service API. Not a JPA entity: customer-app has no database.
 * category may be null (not every product has one).
 */
public record Product(Integer id, String name, String description, BigDecimal price,
                      Availability availability, List<ProductAttribute> attributes, List<Color> colors,
                      Category category) {
}
