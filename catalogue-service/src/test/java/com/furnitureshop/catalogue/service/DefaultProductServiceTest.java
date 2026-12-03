package com.furnitureshop.catalogue.service;

import com.furnitureshop.catalogue.entity.Availability;
import com.furnitureshop.catalogue.entity.Product;
import com.furnitureshop.catalogue.entity.ProductAttribute;
import com.furnitureshop.catalogue.repository.ProductRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;

@ExtendWith(MockitoExtension.class)
class DefaultProductServiceTest {

    @Mock
    ProductRepository productRepository;

    @InjectMocks
    DefaultProductService service;

    @Test
    void findProduct_ProductExists_ReturnsNotEmptyOptional() {
        // given
        var product = new Product(1, "Диван дубовий сірий", "Диван з масиву дуба.", new BigDecimal("22499.00"),
                Availability.IN_STOCK, List.of());
        doReturn(Optional.of(product)).when(this.productRepository).findById(1);

        // when
        var result = this.service.findProduct(1);

        // then
        assertEquals(Optional.of(product), result);

        verify(this.productRepository).findById(1);
        verifyNoMoreInteractions(this.productRepository);
    }

    @Test
    void findProduct_ProductDoesNotExist_ReturnsEmptyOptional() {
        // given: the mock returns Optional.empty() by default

        // when
        var result = this.service.findProduct(1);

        // then
        assertEquals(Optional.empty(), result);

        verify(this.productRepository).findById(1);
        verifyNoMoreInteractions(this.productRepository);
    }

    @Test
    void createProduct_NameHasSurroundingSpaces_SavesStrippedNameAndReturnsSavedProduct() {
        // given
        var attributes = List.of(new ProductAttribute("Каркас", "дуб"));
        var savedProduct = new Product(1, "Стіл дубовий", "Стіл з масиву дуба.", new BigDecimal("8999.00"),
                Availability.ON_ORDER, attributes);
        doReturn(savedProduct).when(this.productRepository).save(any(Product.class));

        // when
        var result = this.service.createProduct("  Стіл дубовий  ", "Стіл з масиву дуба.", new BigDecimal("8999.00"),
                Availability.ON_ORDER, attributes);

        // then
        assertEquals(savedProduct, result);

        // Product has no equals(), so the saved argument is captured and checked field by field
        var captor = ArgumentCaptor.forClass(Product.class);
        verify(this.productRepository).save(captor.capture());
        verifyNoMoreInteractions(this.productRepository);

        var productToSave = captor.getValue();
        assertNull(productToSave.getId());
        assertEquals("Стіл дубовий", productToSave.getName());
        assertEquals("Стіл з масиву дуба.", productToSave.getDescription());
        assertEquals(new BigDecimal("8999.00"), productToSave.getPrice());
        assertEquals(Availability.ON_ORDER, productToSave.getAvailability());
        assertEquals(attributes, productToSave.getAttributes());
    }
}
