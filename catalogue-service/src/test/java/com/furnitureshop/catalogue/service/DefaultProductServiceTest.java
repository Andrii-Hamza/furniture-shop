package com.furnitureshop.catalogue.service;

import com.furnitureshop.catalogue.entity.Availability;
import com.furnitureshop.catalogue.entity.Category;
import com.furnitureshop.catalogue.entity.Color;
import com.furnitureshop.catalogue.entity.Product;
import com.furnitureshop.catalogue.entity.ProductAttribute;
import com.furnitureshop.catalogue.repository.CategoryRepository;
import com.furnitureshop.catalogue.repository.ColorRepository;
import com.furnitureshop.catalogue.repository.ProductRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verifyNoMoreInteractions;

@ExtendWith(MockitoExtension.class)
class DefaultProductServiceTest {

    @Mock
    ProductRepository productRepository;

    @Mock
    ColorRepository colorRepository;

    @Mock
    CategoryRepository categoryRepository;

    @InjectMocks
    DefaultProductService service;

    @Test
    void findProduct_ProductExists_ReturnsNotEmptyOptional() {
        // given
        var product = new Product(1, "Диван дубовий сірий", "Диван з масиву дуба.", new BigDecimal("22499.00"),
                Availability.IN_STOCK, List.of(), List.of(), null);
        doReturn(Optional.of(product)).when(this.productRepository).findById(1);

        // when
        var result = this.service.findProduct(1);

        // then
        assertEquals(Optional.of(product), result);

        verify(this.productRepository).findById(1);
        verifyNoMoreInteractions(this.productRepository);
        verifyNoInteractions(this.colorRepository, this.categoryRepository);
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
        verifyNoInteractions(this.colorRepository, this.categoryRepository);
    }

    @Test
    void createProduct_AllFieldsSet_SavesStrippedNameColorsInRequestOrderAndCategory() {
        // given: the repository returns the colours in its own order (by id), the request wants 3, 1
        var white = new Color(1, "Білий", "#FFFFFF");
        var beige = new Color(3, "Бежевий", "#D9C7AB");
        doReturn(List.of(white, beige)).when(this.colorRepository).findAllById(List.of(3, 1));
        var category = new Category(2, "Обідні столи", new Category(1, "Столи", null));
        doReturn(Optional.of(category)).when(this.categoryRepository).findById(2);
        var attributes = List.of(new ProductAttribute("Каркас", "дуб"));
        var savedProduct = new Product(1, "Стіл дубовий", "Стіл з масиву дуба.", new BigDecimal("8999.00"),
                Availability.ON_ORDER, attributes, List.of(beige, white), category);
        doReturn(savedProduct).when(this.productRepository).save(any(Product.class));

        // when
        var result = this.service.createProduct("  Стіл дубовий  ", "Стіл з масиву дуба.", new BigDecimal("8999.00"),
                Availability.ON_ORDER, attributes, List.of(3, 1), 2);

        // then
        assertEquals(savedProduct, result);

        // Product has no equals(), so the saved argument is captured and checked field by field
        var captor = ArgumentCaptor.forClass(Product.class);
        verify(this.categoryRepository).findById(2);
        verify(this.colorRepository).findAllById(List.of(3, 1));
        verify(this.productRepository).save(captor.capture());
        verifyNoMoreInteractions(this.productRepository, this.colorRepository, this.categoryRepository);

        var productToSave = captor.getValue();
        assertNull(productToSave.getId());
        assertEquals("Стіл дубовий", productToSave.getName());
        assertEquals("Стіл з масиву дуба.", productToSave.getDescription());
        assertEquals(new BigDecimal("8999.00"), productToSave.getPrice());
        assertEquals(Availability.ON_ORDER, productToSave.getAvailability());
        assertEquals(attributes, productToSave.getAttributes());
        assertEquals(List.of(beige, white), productToSave.getColors());
        assertEquals(category, productToSave.getCategory());
    }

    @Test
    void createProduct_NoCategory_SavesProductWithoutCategory() {
        // given
        var savedProduct = new Product(1, "Стіл дубовий", null, new BigDecimal("8999.00"),
                Availability.IN_STOCK, List.of(), List.of(), null);
        doReturn(savedProduct).when(this.productRepository).save(any(Product.class));

        // when
        var result = this.service.createProduct("Стіл дубовий", null, new BigDecimal("8999.00"),
                Availability.IN_STOCK, List.of(), List.of(), null);

        // then
        assertEquals(savedProduct, result);

        var captor = ArgumentCaptor.forClass(Product.class);
        verify(this.colorRepository).findAllById(List.of());
        verify(this.productRepository).save(captor.capture());
        verifyNoMoreInteractions(this.productRepository, this.colorRepository);
        verifyNoInteractions(this.categoryRepository);

        assertNull(captor.getValue().getCategory());
    }

    @Test
    void createProduct_ColorDoesNotExist_ThrowsNoSuchElementException() {
        // given: colour 999 is not in the database
        doReturn(List.of(new Color(1, "Білий", "#FFFFFF"))).when(this.colorRepository).findAllById(List.of(1, 999));

        // when
        var exception = assertThrows(NoSuchElementException.class, () -> this.service.createProduct(
                "Стіл дубовий", null, new BigDecimal("8999.00"), Availability.IN_STOCK, List.of(),
                List.of(1, 999), null));

        // then
        assertEquals("catalogue.errors.color.not_found", exception.getMessage());

        verify(this.colorRepository).findAllById(List.of(1, 999));
        verifyNoMoreInteractions(this.colorRepository);
        verifyNoInteractions(this.productRepository, this.categoryRepository);
    }

    @Test
    void createProduct_CategoryDoesNotExist_ThrowsNoSuchElementException() {
        // given: the mock returns Optional.empty() by default

        // when
        var exception = assertThrows(NoSuchElementException.class, () -> this.service.createProduct(
                "Стіл дубовий", null, new BigDecimal("8999.00"), Availability.IN_STOCK, List.of(),
                List.of(), 999));

        // then
        assertEquals("catalogue.errors.category.not_found", exception.getMessage());

        verify(this.categoryRepository).findById(999);
        verifyNoMoreInteractions(this.categoryRepository);
        verifyNoInteractions(this.productRepository, this.colorRepository);
    }
}
