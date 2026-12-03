package com.furnitureshop.catalogue.controller;

import com.furnitureshop.catalogue.controller.payload.NewProductPayload;
import com.furnitureshop.catalogue.controller.payload.ProductAttributePayload;
import com.furnitureshop.catalogue.entity.Availability;
import com.furnitureshop.catalogue.entity.Category;
import com.furnitureshop.catalogue.entity.Color;
import com.furnitureshop.catalogue.entity.Product;
import com.furnitureshop.catalogue.entity.ProductAttribute;
import com.furnitureshop.catalogue.service.ProductService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.MessageSource;
import org.springframework.http.HttpStatus;
import org.springframework.web.util.UriComponentsBuilder;

import java.math.BigDecimal;
import java.net.URI;
import java.util.List;
import java.util.Locale;
import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verifyNoMoreInteractions;

@ExtendWith(MockitoExtension.class)
class ProductsRestControllerTest {

    @Mock
    ProductService productService;

    @Mock
    MessageSource messageSource;

    @InjectMocks
    ProductsRestController controller;

    @Test
    void createProduct_ReturnsCreatedWithLocationAndProduct() {
        // given
        var payload = new NewProductPayload("Стіл дубовий", "Стіл з масиву дуба.", new BigDecimal("8999.00"),
                Availability.IN_STOCK, List.of(new ProductAttributePayload("Каркас", "дуб")), List.of(2), 5);
        var attributes = List.of(new ProductAttribute("Каркас", "дуб"));
        var product = new Product(1, "Стіл дубовий", "Стіл з масиву дуба.", new BigDecimal("8999.00"),
                Availability.IN_STOCK, attributes, List.of(new Color(2, "Сірий", "#808080")),
                new Category(5, "Столи", null));
        doReturn(product).when(this.productService).createProduct("Стіл дубовий", "Стіл з масиву дуба.",
                new BigDecimal("8999.00"), Availability.IN_STOCK, attributes, List.of(2), 5);

        // when
        var result = this.controller.createProduct(payload, UriComponentsBuilder.fromUriString("http://localhost"));

        // then
        assertEquals(HttpStatus.CREATED, result.getStatusCode());
        assertEquals(URI.create("http://localhost/catalogue-api/products/1"), result.getHeaders().getLocation());
        assertEquals(product, result.getBody());

        verify(this.productService).createProduct("Стіл дубовий", "Стіл з масиву дуба.",
                new BigDecimal("8999.00"), Availability.IN_STOCK, attributes, List.of(2), 5);
        verifyNoMoreInteractions(this.productService);
        verifyNoInteractions(this.messageSource);
    }

    @Test
    void handleNoSuchElementException_ReturnsBadRequest() {
        // given
        var exception = new NoSuchElementException("error_code");
        var locale = Locale.of("uk");
        doReturn("Помилка").when(this.messageSource)
                .getMessage("error_code", new Object[0], "error_code", locale);

        // when
        var result = this.controller.handleNoSuchElementException(exception, locale);

        // then
        assertEquals(HttpStatus.BAD_REQUEST, result.getStatusCode());
        assertNotNull(result.getBody());
        assertEquals("Помилка", result.getBody().getDetail());

        verify(this.messageSource).getMessage("error_code", new Object[0], "error_code", locale);
        verifyNoMoreInteractions(this.messageSource);
        verifyNoInteractions(this.productService);
    }

    @Test
    void newProductPayload_ListsAreMissing_AreEmptyLists() {
        // given, when
        var payload = new NewProductPayload("Стіл дубовий", null, new BigDecimal("8999.00"),
                Availability.IN_STOCK, null, null, null);

        // then
        assertEquals(List.of(), payload.attributes());
        assertEquals(List.of(), payload.colorIds());
    }
}
