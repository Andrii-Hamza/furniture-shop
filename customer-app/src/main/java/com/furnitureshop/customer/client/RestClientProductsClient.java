package com.furnitureshop.customer.client;

import com.furnitureshop.customer.entity.Product;
import lombok.RequiredArgsConstructor;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;

import java.util.Optional;

/**
 * ProductsClient over HTTP. The RestClient comes with the base URI of catalogue-service already set (see ClientConfig).
 * Only 404 is translated into empty Optional; any other failure propagates:
 * - ResourceAccessException: no connection or timeout;
 * - HttpServerErrorException: catalogue-service answered 5xx.
 */
@RequiredArgsConstructor
public class RestClientProductsClient implements ProductsClient {

    private final RestClient restClient;

    @Override
    public Optional<Product> findProduct(int productId) {
        try {
            return Optional.ofNullable(this.restClient.get()
                    .uri("/catalogue-api/products/{productId}", productId)
                    .retrieve()
                    .body(Product.class));
        } catch (HttpClientErrorException.NotFound exception) {
            return Optional.empty();
        }
    }
}
