package com.furnitureshop.customer.controller;

import com.furnitureshop.customer.client.ProductsClient;
import com.furnitureshop.customer.entity.Availability;
import com.furnitureshop.customer.entity.Category;
import com.furnitureshop.customer.entity.Color;
import com.furnitureshop.customer.entity.Product;
import com.furnitureshop.customer.entity.ProductAttribute;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.web.client.ResourceAccessException;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.doThrow;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

/**
 * Full Spring MVC stack with real Thymeleaf templates and messages.properties:
 * HTTP request -> controller -> view rendering. ProductsClient is replaced by a Mockito mock,
 * so catalogue-service is not needed (the client itself is covered by RestClientProductsClientTest).
 */
@SpringBootTest
@AutoConfigureMockMvc
class ProductControllerIT {

    @Autowired
    MockMvc mockMvc;

    @MockitoBean
    ProductsClient productsClient;

    @Test
    void getProductPage_ProductExists_ReturnsProductPage() throws Exception {
        // given
        doReturn(Optional.of(new Product(1, "Диван дубовий сірий", "Диван з масиву дуба.",
                new BigDecimal("22499.00"), Availability.ON_ORDER,
                List.of(new ProductAttribute("Каркас", "дуб"), new ProductAttribute("Оббивка", "велюр")),
                List.of(new Color(2, "Сірий", "#808080"), new Color(1, "Білий", "#FFFFFF")),
                new Category(5, "Кутові дивани", new Category(1, "Дивани", null)))))
                .when(this.productsClient).findProduct(1);
        var requestBuilder = MockMvcRequestBuilders.get("/catalogue/products/1");

        // when
        this.mockMvc.perform(requestBuilder)
                // then
                .andDo(print())
                .andExpectAll(
                        status().isOk(),
                        view().name("catalogue/products/product"),
                        content().contentTypeCompatibleWith(MediaType.TEXT_HTML),
                        content().string(containsString("Диван дубовий сірий")),
                        content().string(containsString("Диван з масиву дуба.")),
                        content().string(containsString("Під замовлення")),
                        // category line and breadcrumbs: parent, then subcategory
                        content().string(containsString("Дивани · Кутові дивани")),
                        content().string(containsString("title=\"Функціонал у розробці\">Дивани</span>")),
                        content().string(containsString("title=\"Функціонал у розробці\">Кутові дивани</span>")),
                        content().string(containsString("<th>Каркас</th>")),
                        content().string(containsString("<td>велюр</td>")),
                        // the label shows the first colour, its radio is checked
                        content().string(containsString("<span id=\"selected-color-name\">Сірий</span>")),
                        content().string(containsString("style=\"background: #808080\"")),
                        content().string(containsString(
                                "value=\"2\" data-color-name=\"Сірий\" checked=\"checked\">")),
                        content().string(containsString("value=\"1\" data-color-name=\"Білий\">"))
                );
    }

    @Test
    void getProductPage_ProductHasOnlyRequiredFields_ReturnsPageWithoutOptionalBlocks() throws Exception {
        // given: no description, attributes or colours
        doReturn(Optional.of(new Product(1, "Диван дубовий сірий", null,
                new BigDecimal("22499.00"), Availability.OUT_OF_STOCK, List.of(), List.of(), null)))
                .when(this.productsClient).findProduct(1);
        var requestBuilder = MockMvcRequestBuilders.get("/catalogue/products/1");

        // when
        this.mockMvc.perform(requestBuilder)
                // then
                .andDo(print())
                .andExpectAll(
                        status().isOk(),
                        content().string(containsString("badge badge--muted")),
                        content().string(containsString("Немає в наявності")),
                        content().string(not(containsString("class=\"specs\""))),
                        content().string(not(containsString("class=\"variants\""))),
                        content().string(not(containsString("class=\"description\""))),
                        content().string(not(containsString("class=\"product__category\"")))
                );
    }

    @Test
    void getProductPage_ProductDoesNotExist_ReturnsNotFoundPage() throws Exception {
        // given: the mock returns Optional.empty() by default
        var requestBuilder = MockMvcRequestBuilders.get("/catalogue/products/1");

        // when
        this.mockMvc.perform(requestBuilder)
                // then
                .andDo(print())
                .andExpectAll(
                        status().isNotFound(),
                        view().name("errors/404"),
                        content().string(containsString("Товар не знайдено"))
                );
    }

    @Test
    void getProductPage_CatalogueIsUnavailable_ReturnsServiceUnavailablePage() throws Exception {
        // given
        doThrow(new ResourceAccessException("Connection refused")).when(this.productsClient).findProduct(1);
        var requestBuilder = MockMvcRequestBuilders.get("/catalogue/products/1");

        // when
        this.mockMvc.perform(requestBuilder)
                // then
                .andDo(print())
                .andExpectAll(
                        status().isServiceUnavailable(),
                        view().name("errors/503"),
                        content().string(containsString("Каталог тимчасово недоступний"))
                );
    }
}
