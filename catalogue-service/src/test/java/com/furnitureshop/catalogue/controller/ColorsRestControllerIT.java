package com.furnitureshop.catalogue.controller;

import com.furnitureshop.catalogue.TestcontainersConfiguration;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.transaction.annotation.Transactional;

import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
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
class ColorsRestControllerIT {

    @Autowired
    MockMvc mockMvc;

    @Test
    void createColor_RequestIsValid_ReturnsCreatedColor() throws Exception {
        // given
        var requestBuilder = MockMvcRequestBuilders.post("/catalogue-api/colors")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"name": "  Сірий  ", "hex": "#808080"}""");

        // when
        this.mockMvc.perform(requestBuilder)
                // then
                .andDo(print())
                .andExpectAll(
                        status().isCreated(),
                        content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON),
                        jsonPath("$.id").isNumber(),
                        jsonPath("$.name").value("Сірий"),
                        jsonPath("$.hex").value("#808080")
                );
    }

    @Test
    void createColor_RequestIsInvalid_ReturnsBadRequestProblemDetail() throws Exception {
        // given
        var requestBuilder = MockMvcRequestBuilders.post("/catalogue-api/colors")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"name": " ", "hex": "808080"}""");

        // when
        this.mockMvc.perform(requestBuilder)
                // then
                .andDo(print())
                .andExpectAll(
                        status().isBadRequest(),
                        content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON),
                        jsonPath("$.errors").value(containsInAnyOrder(
                                "Назву кольору не вказано",
                                "Код кольору має бути у форматі #RRGGBB, наприклад #808080"))
                );
    }

    @Test
    @Sql("/sql/colors.sql")
    void createColor_NameAlreadyExistsInOtherCase_ReturnsConflict() throws Exception {
        // given: "Сірий" exists, the unique index compares lower(name)
        var requestBuilder = MockMvcRequestBuilders.post("/catalogue-api/colors")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"name": "сірий", "hex": "#999999"}""");

        // when
        this.mockMvc.perform(requestBuilder)
                // then
                .andDo(print())
                .andExpectAll(
                        status().isConflict(),
                        content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON),
                        jsonPath("$.detail").value("Колір з такою назвою вже існує")
                );
    }
}
