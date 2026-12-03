package com.furnitureshop.catalogue.controller;

import com.furnitureshop.catalogue.TestcontainersConfiguration;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.json.JsonCompareMode;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Full stack: HTTP request -> controller -> service -> repository -> PostgreSQL in Testcontainers (schema from Flyway).
 * The table is empty except for rows inserted by @Sql.
 * Each test runs in a transaction that is rolled back at the end.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
@Transactional
class ProductRestControllerIT {

    @Autowired
    MockMvc mockMvc;

    @Test
    @Sql({"/sql/colors.sql", "/sql/categories.sql", "/sql/products.sql"})
    void findProduct_ProductExists_ReturnsProduct() throws Exception {
        // given
        var requestBuilder = MockMvcRequestBuilders.get("/catalogue-api/products/1");

        // when
        this.mockMvc.perform(requestBuilder)
                // then
                .andDo(print())
                .andExpectAll(
                        status().isOk(),
                        content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON),
                        content().json("""
                                {
                                    "id": 1,
                                    "name": "Диван дубовий сірий",
                                    "description": "Диван з масиву дуба. Колір: сірий.",
                                    "price": 22499.00,
                                    "availability": "IN_STOCK",
                                    "attributes": [
                                        {"name": "Каркас", "value": "дуб"},
                                        {"name": "Розміри (Ш × Г × В)", "value": "220 × 95 × 85 см"}
                                    ],
                                    "colors": [
                                        {"id": 102, "name": "Сірий", "hex": "#808080"},
                                        {"id": 101, "name": "Білий", "hex": "#FFFFFF"}
                                    ],
                                    "category": {
                                        "id": 102,
                                        "name": "Кутові дивани",
                                        "parent": {"id": 101, "name": "Дивани", "parent": null}
                                    }
                                }""", JsonCompareMode.STRICT)
                );
    }

    @Test
    void findProduct_ProductDoesNotExist_ReturnsNotFound() throws Exception {
        // given
        var requestBuilder = MockMvcRequestBuilders.get("/catalogue-api/products/1");

        // when
        this.mockMvc.perform(requestBuilder)
                // then
                .andDo(print())
                .andExpectAll(
                        status().isNotFound(),
                        content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON),
                        jsonPath("$.detail").value("Товар не знайдено")
                );
    }

    @Test
    void findProduct_ProductIdIsNotNumber_ReturnsNotFoundProblemDetail() throws Exception {
        // given: "abc" does not match {productId:\d+}, so no handler is found at all
        var requestBuilder = MockMvcRequestBuilders.get("/catalogue-api/products/abc");

        // when
        this.mockMvc.perform(requestBuilder)
                // then
                .andDo(print())
                .andExpectAll(
                        status().isNotFound(),
                        content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON)
                );
    }
}
