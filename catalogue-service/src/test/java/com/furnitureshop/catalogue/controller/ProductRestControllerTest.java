package com.furnitureshop.catalogue.controller;

import com.furnitureshop.catalogue.entity.Availability;
import com.furnitureshop.catalogue.entity.Product;
import com.furnitureshop.catalogue.service.ProductService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.MessageSource;
import org.springframework.http.HttpStatus;

import java.math.BigDecimal;
import java.util.List;
import java.util.Locale;
import java.util.NoSuchElementException;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verifyNoMoreInteractions;

@ExtendWith(MockitoExtension.class)
class ProductRestControllerTest {

    @Mock
    ProductService productService;

    @Mock
    MessageSource messageSource;

    @InjectMocks
    ProductRestController controller;

    @Test
    void getProduct_ProductExists_ReturnsProduct() {
        // given
        var product = new Product(1, "Диван дубовий сірий", "Диван з масиву дуба.", new BigDecimal("22499.00"),
                Availability.IN_STOCK, List.of(), List.of(), null);
        doReturn(Optional.of(product)).when(this.productService).findProduct(1);

        // when
        var result = this.controller.getProduct(1);

        // then
        assertEquals(product, result);

        verify(this.productService).findProduct(1);
        verifyNoMoreInteractions(this.productService);
    }

    @Test
    void getProduct_ProductDoesNotExist_ThrowsNoSuchElementException() {
        // given: the mock returns Optional.empty() by default

        // when
        var exception = assertThrows(NoSuchElementException.class, () -> this.controller.getProduct(1));

        // then
        assertEquals("catalogue.errors.product.not_found", exception.getMessage());

        verify(this.productService).findProduct(1);
        verifyNoMoreInteractions(this.productService);
    }

    @Test
    void findProduct_ReturnsProduct() {
        // given
        var product = new Product(1, "Диван дубовий сірий", "Диван з масиву дуба.", new BigDecimal("22499.00"),
                Availability.IN_STOCK, List.of(), List.of(), null);

        // when
        var result = this.controller.findProduct(product);

        // then
        assertEquals(product, result);

        verifyNoInteractions(this.productService);
    }

    @Test
    void handleNoSuchElementException_ReturnsNotFound() {
        // given
        var exception = new NoSuchElementException("error_code");
        var locale = Locale.of("uk");
        doReturn("Помилка").when(this.messageSource)
                .getMessage("error_code", new Object[0], "error_code", locale);

        // when
        var result = this.controller.handleNoSuchElementException(exception, locale);

        // then
        assertEquals(HttpStatus.NOT_FOUND, result.getStatusCode());
        assertNotNull(result.getBody());
        assertEquals("Помилка", result.getBody().getDetail());

        verify(this.messageSource).getMessage("error_code", new Object[0], "error_code", locale);
        verifyNoMoreInteractions(this.messageSource);
        verifyNoInteractions(this.productService);
    }
}
