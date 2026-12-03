package com.furnitureshop.catalogue.controller;

import com.furnitureshop.catalogue.TestcontainersConfiguration;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.transaction.annotation.Transactional;

import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.hamcrest.Matchers.matchesRegex;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Full stack: HTTP request -> validation -> controller -> service -> PostgreSQL in Testcontainers.
 * Each test runs in a transaction that is rolled back at the end.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
@Transactional
class ProductsRestControllerIT {

    @Autowired
    MockMvc mockMvc;

    @Test
    void createProduct_RequestIsValid_ReturnsCreatedProduct() throws Exception {
        // given: spaces around the name are stripped by the service
        var requestBuilder = MockMvcRequestBuilders.post("/catalogue-api/products")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                            "name": "  Стіл дубовий  ",
                            "description": "Стіл з масиву дуба.",
                            "price": 8999.00,
                            "availability": "ON_ORDER",
                            "attributes": [
                                {"name": "Каркас", "value": "дуб"},
                                {"name": "Розміри (Ш × Г × В)", "value": "160 × 90 × 75 см"}
                            ]
                        }""");

        // when
        this.mockMvc.perform(requestBuilder)
                // then
                .andDo(print())
                .andExpectAll(
                        status().isCreated(),
                        header().string("Location", matchesRegex("http://localhost/catalogue-api/products/\\d+")),
                        content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON),
                        jsonPath("$.id").isNumber(),
                        jsonPath("$.name").value("Стіл дубовий"),
                        jsonPath("$.description").value("Стіл з масиву дуба."),
                        jsonPath("$.price").value(8999.00),
                        jsonPath("$.availability").value("ON_ORDER"),
                        // order is kept: JSON array in jsonb
                        jsonPath("$.attributes[0].name").value("Каркас"),
                        jsonPath("$.attributes[1].value").value("160 × 90 × 75 см")
                );
    }

    @Test
    void createProduct_RequestIsInvalid_ReturnsBadRequestProblemDetail() throws Exception {
        // given: no name (only @NotBlank fails, @Size ignores null), a negative price, no availability,
        // an attribute without a value
        var requestBuilder = MockMvcRequestBuilders.post("/catalogue-api/products")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                            "description": "Стіл з масиву дуба.",
                            "price": -1,
                            "attributes": [{"name": "Каркас", "value": " "}]
                        }""");

        // when
        this.mockMvc.perform(requestBuilder)
                // then
                .andDo(print())
                .andExpectAll(
                        status().isBadRequest(),
                        content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON),
                        jsonPath("$.detail").value("Запит містить помилки"),
                        // the order of validation errors is not defined
                        jsonPath("$.errors").value(containsInAnyOrder(
                                "Назву товару не вказано",
                                "Ціна товару має бути більшою за 0",
                                "Наявність товару не вказано",
                                "Значення характеристики не вказано"))
                );
    }

    @Test
    void createProduct_PriceHasTooManyDigits_ReturnsBadRequestProblemDetail() throws Exception {
        // given: 9 digits before the decimal point, numeric(10, 2) allows 8
        var requestBuilder = MockMvcRequestBuilders.post("/catalogue-api/products")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                            "name": "Стіл дубовий",
                            "price": 123456789.00,
                            "availability": "IN_STOCK"
                        }""");

        // when
        this.mockMvc.perform(requestBuilder)
                // then
                .andDo(print())
                .andExpectAll(
                        status().isBadRequest(),
                        content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON),
                        jsonPath("$.errors").value(containsInAnyOrder(
                                "Ціна товару: не більше 8 цифр до коми і 2 після"))
                );
    }
}
