package com.furnitureshop.customer.controller;

import com.furnitureshop.customer.client.ProductsClient;
import com.furnitureshop.customer.entity.Product;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.MessageSource;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClientException;

import java.util.Locale;
import java.util.NoSuchElementException;

/**
 * Product page. \d+ in the path: non-numeric ids do not match this controller at all.
 * Error handlers live here while this is the only controller; move them to a @ControllerAdvice
 * when a second controller calls catalogue-service.
 */
@Slf4j
@Controller
@RequiredArgsConstructor
@RequestMapping("catalogue/products/{productId:\\d+}")
public class ProductController {

    private final ProductsClient productsClient;

    private final MessageSource messageSource;

    /**
     * Runs before every handler of this controller: loads the product once and puts it into the model as "product".
     */
    @ModelAttribute("product")
    public Product getProduct(@PathVariable("productId") int productId) {
        return this.productsClient.findProduct(productId)
                .orElseThrow(() -> new NoSuchElementException("customer.products.errors.not_found"));
    }

    @GetMapping
    public String getProductPage() {
        return "catalogue/products/product";
    }

    /**
     * Product not found in catalogue-service (it answered 404).
     * The exception message is a key in messages.properties; the key itself is the fallback text.
     */
    @ExceptionHandler(NoSuchElementException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public String handleNoSuchElementException(NoSuchElementException exception, Model model, Locale locale) {
        model.addAttribute("error", this.messageSource.getMessage(exception.getMessage(), new Object[0],
                exception.getMessage(), locale));
        return "errors/404";
    }

    /**
     * catalogue-service is down: no connection, timeout (ResourceAccessException) or 5xx (HttpServerErrorException).
     * The message contains the requested URI and the cause, e.g. "I/O error on GET request for ...: Connection refused".
     */
    @ExceptionHandler({ResourceAccessException.class, HttpServerErrorException.class})
    @ResponseStatus(HttpStatus.SERVICE_UNAVAILABLE)
    public String handleCatalogueUnavailable(RestClientException exception, Model model, Locale locale) {
        log.error("catalogue-service is unavailable: {}", exception.getMessage());
        model.addAttribute("error", this.messageSource.getMessage("customer.errors.catalogue_unavailable",
                new Object[0], "customer.errors.catalogue_unavailable", locale));
        return "errors/503";
    }
}
