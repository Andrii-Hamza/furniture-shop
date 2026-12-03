package com.furnitureshop.catalogue.controller;

import com.furnitureshop.catalogue.controller.payload.NewColorPayload;
import com.furnitureshop.catalogue.entity.Color;
import com.furnitureshop.catalogue.service.ColorService;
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
class ColorsRestControllerTest {

    @Mock
    ColorService colorService;

    @Mock
    MessageSource messageSource;

    @InjectMocks
    ColorsRestController controller;

    @Test
    void createColor_ReturnsCreatedColor() {
        // given
        var color = new Color(1, "Сірий", "#808080");
        doReturn(color).when(this.colorService).createColor("Сірий", "#808080");

        // when
        var result = this.controller.createColor(new NewColorPayload("Сірий", "#808080"));

        // then
        assertEquals(HttpStatus.CREATED, result.getStatusCode());
        assertEquals(color, result.getBody());

        verify(this.colorService).createColor("Сірий", "#808080");
        verifyNoMoreInteractions(this.colorService);
        verifyNoInteractions(this.messageSource);
    }

    @Test
    void handleDataIntegrityViolationException_ReturnsConflict() {
        // given
        var locale = Locale.of("uk");
        doReturn("Колір з такою назвою вже існує").when(this.messageSource)
                .getMessage("catalogue.errors.color.name_already_exists", new Object[0],
                        "catalogue.errors.color.name_already_exists", locale);

        // when
        var result = this.controller.handleDataIntegrityViolationException(locale);

        // then
        assertEquals(HttpStatus.CONFLICT, result.getStatusCode());
        assertNotNull(result.getBody());
        assertEquals("Колір з такою назвою вже існує", result.getBody().getDetail());

        verify(this.messageSource).getMessage("catalogue.errors.color.name_already_exists", new Object[0],
                "catalogue.errors.color.name_already_exists", locale);
        verifyNoMoreInteractions(this.messageSource);
        verifyNoInteractions(this.colorService);
    }
}
