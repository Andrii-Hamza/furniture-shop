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
 * /sql/categories.sql: 101 "Дивани" (top level), 102 "Кутові дивани" (subcategory of 101).
 * Each test runs in a transaction that is rolled back at the end.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
@Transactional
class CategoriesRestControllerIT {

    @Autowired
    MockMvc mockMvc;

    @Test
    @Sql("/sql/categories.sql")
    void createCategory_ParentIsTopLevel_ReturnsCreatedSubcategory() throws Exception {
        // given
        var requestBuilder = MockMvcRequestBuilders.post("/catalogue-api/categories")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"name": "  Прямі дивани  ", "parentId": 101}""");

        // when
        this.mockMvc.perform(requestBuilder)
                // then
                .andDo(print())
                .andExpectAll(
                        status().isCreated(),
                        content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON),
                        jsonPath("$.id").isNumber(),
                        jsonPath("$.name").value("Прямі дивани"),
                        jsonPath("$.parent.id").value(101),
                        jsonPath("$.parent.name").value("Дивани")
                );
    }

    @Test
    void createCategory_NoParent_ReturnsCreatedTopLevelCategory() throws Exception {
        // given
        var requestBuilder = MockMvcRequestBuilders.post("/catalogue-api/categories")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"name": "Стільці"}""");

        // when
        this.mockMvc.perform(requestBuilder)
                // then
                .andDo(print())
                .andExpectAll(
                        status().isCreated(),
                        jsonPath("$.name").value("Стільці"),
                        jsonPath("$.parent").isEmpty()
                );
    }

    @Test
    void createCategory_NameIsBlank_ReturnsBadRequestProblemDetail() throws Exception {
        // given
        var requestBuilder = MockMvcRequestBuilders.post("/catalogue-api/categories")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"name": " "}""");

        // when
        this.mockMvc.perform(requestBuilder)
                // then
                .andDo(print())
                .andExpectAll(
                        status().isBadRequest(),
                        content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON),
                        jsonPath("$.errors").value(containsInAnyOrder("Назву категорії не вказано"))
                );
    }

    @Test
    void createCategory_ParentDoesNotExist_ReturnsBadRequestProblemDetail() throws Exception {
        // given
        var requestBuilder = MockMvcRequestBuilders.post("/catalogue-api/categories")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"name": "Кутові дивани", "parentId": 999}""");

        // when
        this.mockMvc.perform(requestBuilder)
                // then
                .andDo(print())
                .andExpectAll(
                        status().isBadRequest(),
                        content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON),
                        jsonPath("$.detail").value("Категорію не знайдено")
                );
    }

    @Test
    @Sql("/sql/categories.sql")
    void createCategory_ParentIsSubcategory_ReturnsBadRequestProblemDetail() throws Exception {
        // given: 102 is a subcategory, a third level is not allowed
        var requestBuilder = MockMvcRequestBuilders.post("/catalogue-api/categories")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"name": "Модульні", "parentId": 102}""");

        // when
        this.mockMvc.perform(requestBuilder)
                // then
                .andDo(print())
                .andExpectAll(
                        status().isBadRequest(),
                        content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON),
                        jsonPath("$.detail").value("Підкатегорію можна створити лише в категорії верхнього рівня")
                );
    }

    @Test
    @Sql("/sql/categories.sql")
    void createCategory_TopLevelNameExistsInOtherCase_ReturnsConflict() throws Exception {
        // given: "Дивани" exists at the top level; "nulls not distinct" makes the index see the same parent (null)
        var requestBuilder = MockMvcRequestBuilders.post("/catalogue-api/categories")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"name": "дивани"}""");

        // when
        this.mockMvc.perform(requestBuilder)
                // then
                .andDo(print())
                .andExpectAll(
                        status().isConflict(),
                        content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON),
                        jsonPath("$.detail").value("Категорія з такою назвою вже існує в цьому розділі")
                );
    }

    @Test
    @Sql("/sql/categories.sql")
    void createCategory_SameNameInOtherParent_ReturnsCreated() throws Exception {
        // given: "Кутові дивани" exists under 101; at the top level the same name is allowed
        var requestBuilder = MockMvcRequestBuilders.post("/catalogue-api/categories")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"name": "Кутові дивани"}""");

        // when
        this.mockMvc.perform(requestBuilder)
                // then
                .andDo(print())
                .andExpect(status().isCreated());
    }
}
