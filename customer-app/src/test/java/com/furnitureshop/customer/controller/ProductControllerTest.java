package com.furnitureshop.customer.controller;

import com.furnitureshop.customer.client.ProductsClient;
import com.furnitureshop.customer.entity.Availability;
import com.furnitureshop.customer.entity.Product;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.MessageSource;
import org.springframework.ui.ConcurrentModel;
import org.springframework.web.client.ResourceAccessException;

import java.math.BigDecimal;
import java.util.List;
import java.util.Locale;
import java.util.NoSuchElementException;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verifyNoMoreInteractions;

@ExtendWith(MockitoExtension.class)
class ProductControllerTest {

    @Mock
    ProductsClient productsClient;

    @Mock
    MessageSource messageSource;

    @InjectMocks
    ProductController controller;

    @Test
    void getProduct_ProductExists_ReturnsProduct() {
        // given
        var product = new Product(1, "Диван дубовий сірий", "Диван з масиву дуба.", new BigDecimal("22499.00"),
                Availability.IN_STOCK, List.of(), List.of(), null);
        doReturn(Optional.of(product)).when(this.productsClient).findProduct(1);

        // when
        var result = this.controller.getProduct(1);

        // then
        assertEquals(product, result);

        verify(this.productsClient).findProduct(1);
        verifyNoMoreInteractions(this.productsClient);
    }

    @Test
    void getProduct_ProductDoesNotExist_ThrowsNoSuchElementException() {
        // given: the mock returns Optional.empty() by default

        // when
        var exception = assertThrows(NoSuchElementException.class, () -> this.controller.getProduct(1));

        // then
        assertEquals("customer.products.errors.not_found", exception.getMessage());

        verify(this.productsClient).findProduct(1);
        verifyNoMoreInteractions(this.productsClient);
    }

    @Test
    void getProductPage_ReturnsProductPage() {
        // when
        var result = this.controller.getProductPage();

        // then
        assertEquals("catalogue/products/product", result);

        verifyNoInteractions(this.productsClient);
    }

    @Test
    void handleNoSuchElementException_ReturnsNotFoundPage() {
        // given
        var exception = new NoSuchElementException("error_code");
        var model = new ConcurrentModel();
        var locale = Locale.of("uk");
        doReturn("Помилка").when(this.messageSource)
                .getMessage("error_code", new Object[0], "error_code", locale);

        // when
        var result = this.controller.handleNoSuchElementException(exception, model, locale);

        // then
        assertEquals("errors/404", result);
        assertEquals("Помилка", model.getAttribute("error"));

        verify(this.messageSource).getMessage("error_code", new Object[0], "error_code", locale);
        verifyNoMoreInteractions(this.messageSource);
        verifyNoInteractions(this.productsClient);
    }

    @Test
    void handleCatalogueUnavailable_ReturnsServiceUnavailablePage() {
        // given
        var exception = new ResourceAccessException("Connection refused");
        var model = new ConcurrentModel();
        var locale = Locale.of("uk");
        doReturn("Каталог недоступний").when(this.messageSource)
                .getMessage("customer.errors.catalogue_unavailable", new Object[0],
                        "customer.errors.catalogue_unavailable", locale);

        // when
        var result = this.controller.handleCatalogueUnavailable(exception, model, locale);

        // then
        assertEquals("errors/503", result);
        assertEquals("Каталог недоступний", model.getAttribute("error"));

        verify(this.messageSource).getMessage("customer.errors.catalogue_unavailable", new Object[0],
                "customer.errors.catalogue_unavailable", locale);
        verifyNoMoreInteractions(this.messageSource);
        verifyNoInteractions(this.productsClient);
    }
}
