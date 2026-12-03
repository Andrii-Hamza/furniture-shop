package com.furnitureshop.catalogue.controller;

import com.furnitureshop.catalogue.controller.payload.NewProductPayload;
import com.furnitureshop.catalogue.entity.Product;
import com.furnitureshop.catalogue.entity.ProductAttribute;
import com.furnitureshop.catalogue.service.ProductService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.context.MessageSource;
import org.springframework.context.support.DefaultMessageSourceResolvable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.Locale;
import java.util.Map;

/**
 * Operations on the collection of products.
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("catalogue-api/products")
public class ProductsRestController {

    private final ProductService productService;

    private final MessageSource messageSource;

    /**
     * 201 Created + Location of the new product + the product in the body.
     * {@code @Valid}: the payload is validated before this method runs (see the handler below for errors).
     * UriComponentsBuilder is filled by Spring from the current request (scheme, host, port).
     */
    @PostMapping
    public ResponseEntity<Product> createProduct(@Valid @RequestBody NewProductPayload payload,
                                                 UriComponentsBuilder uriComponentsBuilder) {
        var attributes = payload.attributes().stream()
                .map(attribute -> new ProductAttribute(attribute.name(), attribute.value()))
                .toList();
        var product = this.productService.createProduct(payload.name(), payload.description(), payload.price(),
                payload.availability(), attributes);
        return ResponseEntity
                .created(uriComponentsBuilder
                        .replacePath("/catalogue-api/products/{productId}")
                        .build(Map.of("productId", product.getId())))
                .body(product);
    }

    /**
     * Validation errors -> 400 ProblemDetail with all messages in the "errors" property.
     * The messages are already translated: Boot resolves "{key}" of the annotations from messages.properties.
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ProblemDetail> handleMethodArgumentNotValidException(MethodArgumentNotValidException exception,
                                                                               Locale locale) {
        var problemDetail = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST,
                this.messageSource.getMessage("catalogue.errors.request_is_invalid", new Object[0],
                        "catalogue.errors.request_is_invalid", locale));
        problemDetail.setProperty("errors", exception.getAllErrors().stream()
                .map(DefaultMessageSourceResolvable::getDefaultMessage)
                .toList());
        return ResponseEntity.badRequest().body(problemDetail);
    }
}
