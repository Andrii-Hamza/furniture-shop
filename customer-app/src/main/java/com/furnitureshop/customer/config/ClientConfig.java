package com.furnitureshop.customer.config;

import com.furnitureshop.customer.client.RestClientProductsClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

@Configuration
public class ClientConfig {

    /**
     * RestClient.Builder is provided by spring-boot-starter-restclient as a prototype bean:
     * every injection point gets its own builder, so baseUrl set here does not leak into other clients.
     */
    @Bean
    public RestClientProductsClient productsClient(
            @Value("${furniture-shop.services.catalogue.uri}") String catalogueBaseUri,
            RestClient.Builder restClientBuilder) {
        return new RestClientProductsClient(restClientBuilder
                .baseUrl(catalogueBaseUri)
                .build());
    }
}
