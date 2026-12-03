package com.furnitureshop.catalogue.controller;

import com.furnitureshop.catalogue.controller.payload.NewProductPayload;
import com.furnitureshop.catalogue.entity.Product;
import com.furnitureshop.catalogue.entity.ProductAttribute;
import com.furnitureshop.catalogue.service.ProductService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.context.MessageSource;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.Locale;
import java.util.Map;
import java.util.NoSuchElementException;

/**
 * Operations on the collection of products. Validation errors are handled by ProblemDetailsControllerAdvice.
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("catalogue-api/products")
public class ProductsRestController {

    private final ProductService productService;

    private final MessageSource messageSource;

    /**
     * 201 Created + Location of the new product + the product in the body.
     * {@code @Valid}: the payload is validated before this method runs.
     * UriComponentsBuilder is filled by Spring from the current request (scheme, host, port).
     */
    @PostMapping
    public ResponseEntity<Product> createProduct(@Valid @RequestBody NewProductPayload payload,
                                                 UriComponentsBuilder uriComponentsBuilder) {
        var attributes = payload.attributes().stream()
                .map(attribute -> new ProductAttribute(attribute.name(), attribute.value()))
                .toList();
        var product = this.productService.createProduct(payload.name(), payload.description(), payload.price(),
                payload.availability(), attributes, payload.colorIds(), payload.categoryId());
        return ResponseEntity
                .created(uriComponentsBuilder
                        .replacePath("/catalogue-api/products/{productId}")
                        .build(Map.of("productId", product.getId())))
                .body(product);
    }

    /**
     * A colour or category id from the request body does not exist. The URL is fine, the request is wrong:
     * 400, not 404.
     */
    @ExceptionHandler(NoSuchElementException.class)
    public ResponseEntity<ProblemDetail> handleNoSuchElementException(NoSuchElementException exception,
                                                                      Locale locale) {
        return ResponseEntity.badRequest()
                .body(ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST,
                        this.messageSource.getMessage(exception.getMessage(), new Object[0],
                                exception.getMessage(), locale)));
    }
}
