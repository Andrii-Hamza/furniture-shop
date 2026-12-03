package com.furnitureshop.catalogue.controller;

import com.furnitureshop.catalogue.controller.payload.NewCategoryPayload;
import com.furnitureshop.catalogue.entity.Category;
import com.furnitureshop.catalogue.service.CategoryService;
import com.furnitureshop.catalogue.service.CategoryTooDeepException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.MessageSource;
import org.springframework.http.HttpStatus;

import java.util.Locale;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verifyNoMoreInteractions;

@ExtendWith(MockitoExtension.class)
class CategoriesRestControllerTest {

    @Mock
    CategoryService categoryService;

    @Mock
    MessageSource messageSource;

    @InjectMocks
    CategoriesRestController controller;

    @Test
    void createCategory_ReturnsCreatedCategory() {
        // given
        var category = new Category(2, "Кутові дивани", new Category(1, "Дивани", null));
        doReturn(category).when(this.categoryService).createCategory("Кутові дивани", 1);

        // when
        var result = this.controller.createCategory(new NewCategoryPayload("Кутові дивани", 1));

        // then
        assertEquals(HttpStatus.CREATED, result.getStatusCode());
        assertEquals(category, result.getBody());

        verify(this.categoryService).createCategory("Кутові дивани", 1);
        verifyNoMoreInteractions(this.categoryService);
        verifyNoInteractions(this.messageSource);
    }

    @Test
    void handleBadParent_ReturnsBadRequest() {
        // given
        var locale = Locale.of("uk");
        doReturn("Підкатегорію можна створити лише в категорії верхнього рівня").when(this.messageSource)
                .getMessage("catalogue.errors.category.too_deep", new Object[0],
                        "catalogue.errors.category.too_deep", locale);

        // when
        var result = this.controller.handleBadParent(new CategoryTooDeepException(), locale);

        // then
        assertEquals(HttpStatus.BAD_REQUEST, result.getStatusCode());
        assertNotNull(result.getBody());
        assertEquals("Підкатегорію можна створити лише в категорії верхнього рівня", result.getBody().getDetail());

        verify(this.messageSource).getMessage("catalogue.errors.category.too_deep", new Object[0],
                "catalogue.errors.category.too_deep", locale);
        verifyNoMoreInteractions(this.messageSource);
        verifyNoInteractions(this.categoryService);
    }

    @Test
    void handleDataIntegrityViolationException_ReturnsConflict() {
        // given
        var locale = Locale.of("uk");
        doReturn("Категорія з такою назвою вже існує в цьому розділі").when(this.messageSource)
                .getMessage("catalogue.errors.category.name_already_exists", new Object[0],
                        "catalogue.errors.category.name_already_exists", locale);

        // when
        var result = this.controller.handleDataIntegrityViolationException(locale);

        // then
        assertEquals(HttpStatus.CONFLICT, result.getStatusCode());
        assertNotNull(result.getBody());
        assertEquals("Категорія з такою назвою вже існує в цьому розділі", result.getBody().getDetail());

        verify(this.messageSource).getMessage("catalogue.errors.category.name_already_exists", new Object[0],
                "catalogue.errors.category.name_already_exists", locale);
        verifyNoMoreInteractions(this.messageSource);
        verifyNoInteractions(this.categoryService);
    }
}
