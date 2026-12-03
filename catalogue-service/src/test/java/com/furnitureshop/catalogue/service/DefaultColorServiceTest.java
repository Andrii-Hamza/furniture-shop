package com.furnitureshop.catalogue.service;

import com.furnitureshop.catalogue.entity.Color;
import com.furnitureshop.catalogue.repository.ColorRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;

@ExtendWith(MockitoExtension.class)
class DefaultColorServiceTest {

    @Mock
    ColorRepository colorRepository;

    @InjectMocks
    DefaultColorService service;

    @Test
    void createColor_NameHasSurroundingSpaces_SavesStrippedNameAndReturnsSavedColor() {
        // given
        var savedColor = new Color(1, "Сірий", "#808080");
        doReturn(savedColor).when(this.colorRepository).save(any(Color.class));

        // when
        var result = this.service.createColor("  Сірий  ", "#808080");

        // then
        assertEquals(savedColor, result);

        var captor = ArgumentCaptor.forClass(Color.class);
        verify(this.colorRepository).save(captor.capture());
        verifyNoMoreInteractions(this.colorRepository);

        var colorToSave = captor.getValue();
        assertNull(colorToSave.getId());
        assertEquals("Сірий", colorToSave.getName());
        assertEquals("#808080", colorToSave.getHex());
    }
}
