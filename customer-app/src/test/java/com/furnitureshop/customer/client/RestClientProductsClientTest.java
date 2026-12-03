package com.furnitureshop.customer.client;

import com.furnitureshop.customer.entity.Availability;
import com.furnitureshop.customer.entity.Category;
import com.furnitureshop.customer.entity.Color;
import com.furnitureshop.customer.entity.Product;
import com.furnitureshop.customer.entity.ProductAttribute;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withException;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withServerError;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

/**
 * No Spring context and no network: MockRestServiceServer replaces the HTTP layer of the RestClient,
 * so the real request building and JSON parsing of RestClientProductsClient are tested.
 */
class RestClientProductsClientTest {

    private static final String PRODUCT_URI = "http://catalogue.test/catalogue-api/products/1";

    private MockRestServiceServer server;

    private RestClientProductsClient client;

    @BeforeEach
    void setUp() {
        var builder = RestClient.builder().baseUrl("http://catalogue.test");
        // bindTo must be called before build(): it installs the mock request factory into the builder
        this.server = MockRestServiceServer.bindTo(builder).build();
        this.client = new RestClientProductsClient(builder.build());
    }

    @Test
    void findProduct_ProductExists_ReturnsProduct() {
        // given
        this.server.expect(requestTo(PRODUCT_URI))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess("""
                        {"id":1,"name":"Диван","description":"Опис","price":14399.00,"availability":"IN_STOCK",
                         "attributes":[{"name":"Каркас","value":"сосна"}],
                         "colors":[{"id":2,"name":"Сірий","hex":"#808080"}],
                         "category":{"id":5,"name":"Кутові дивани","parent":{"id":1,"name":"Дивани","parent":null}}}""",
                        MediaType.APPLICATION_JSON));

        // when
        var result = this.client.findProduct(1);

        // then
        assertThat(result).contains(new Product(1, "Диван", "Опис", new BigDecimal("14399.00"),
                Availability.IN_STOCK, List.of(new ProductAttribute("Каркас", "сосна")),
                List.of(new Color(2, "Сірий", "#808080")),
                new Category(5, "Кутові дивани", new Category(1, "Дивани", null))));
        this.server.verify();
    }

    @Test
    void findProduct_ProductDoesNotExist_ReturnsEmptyOptional() {
        // given
        this.server.expect(requestTo(PRODUCT_URI))
                .andRespond(withStatus(HttpStatus.NOT_FOUND)
                        .contentType(MediaType.APPLICATION_PROBLEM_JSON)
                        .body("""
                                {"detail":"Товар не знайдено","status":404,"title":"Not Found"}"""));

        // when
        var result = this.client.findProduct(1);

        // then
        assertThat(result).isEqualTo(Optional.empty());
        this.server.verify();
    }

    @Test
    void findProduct_CatalogueReturnsServerError_ThrowsHttpServerErrorException() {
        // given
        this.server.expect(requestTo(PRODUCT_URI))
                .andRespond(withServerError());

        // when, then
        assertThatThrownBy(() -> this.client.findProduct(1))
                .isInstanceOf(HttpServerErrorException.class);
        this.server.verify();
    }

    @Test
    void findProduct_CatalogueIsUnreachable_ThrowsResourceAccessException() {
        // given: IOException is what the HTTP client throws on "Connection refused" or a timeout
        this.server.expect(requestTo(PRODUCT_URI))
                .andRespond(withException(new IOException("Connection refused")));

        // when, then
        assertThatThrownBy(() -> this.client.findProduct(1))
                .isInstanceOf(ResourceAccessException.class);
        this.server.verify();
    }
}
