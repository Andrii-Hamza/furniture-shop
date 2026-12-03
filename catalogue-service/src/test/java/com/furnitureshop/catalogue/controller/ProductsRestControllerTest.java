package com.furnitureshop.catalogue.controller;

import com.furnitureshop.catalogue.controller.payload.NewProductPayload;
import com.furnitureshop.catalogue.controller.payload.ProductAttributePayload;
import com.furnitureshop.catalogue.entity.Availability;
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

import static org.junit.jupiter.api.Assertions.assertEquals;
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
                Availability.IN_STOCK, List.of(new ProductAttributePayload("Каркас", "дуб")));
        var attributes = List.of(new ProductAttribute("Каркас", "дуб"));
        var product = new Product(1, "Стіл дубовий", "Стіл з масиву дуба.", new BigDecimal("8999.00"),
                Availability.IN_STOCK, attributes);
        doReturn(product).when(this.productService).createProduct("Стіл дубовий", "Стіл з масиву дуба.",
                new BigDecimal("8999.00"), Availability.IN_STOCK, attributes);

        // when
        var result = this.controller.createProduct(payload, UriComponentsBuilder.fromUriString("http://localhost"));

        // then
        assertEquals(HttpStatus.CREATED, result.getStatusCode());
        assertEquals(URI.create("http://localhost/catalogue-api/products/1"), result.getHeaders().getLocation());
        assertEquals(product, result.getBody());

        verify(this.productService).createProduct("Стіл дубовий", "Стіл з масиву дуба.",
                new BigDecimal("8999.00"), Availability.IN_STOCK, attributes);
        verifyNoMoreInteractions(this.productService);
        verifyNoInteractions(this.messageSource);
    }

    @Test
    void newProductPayload_AttributesAreMissing_AreEmptyList() {
        // given, when
        var payload = new NewProductPayload("Стіл дубовий", null, new BigDecimal("8999.00"),
                Availability.IN_STOCK, null);

        // then
        assertEquals(List.of(), payload.attributes());
    }
}
