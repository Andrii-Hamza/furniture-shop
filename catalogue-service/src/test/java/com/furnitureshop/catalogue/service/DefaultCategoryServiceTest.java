package com.furnitureshop.catalogue.service;

import com.furnitureshop.catalogue.entity.Category;
import com.furnitureshop.catalogue.repository.CategoryRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.NoSuchElementException;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;

@ExtendWith(MockitoExtension.class)
class DefaultCategoryServiceTest {

    @Mock
    CategoryRepository categoryRepository;

    @InjectMocks
    DefaultCategoryService service;

    @Test
    void createCategory_NoParent_SavesTopLevelCategoryWithStrippedName() {
        // given
        var savedCategory = new Category(1, "Дивани", null);
        doReturn(savedCategory).when(this.categoryRepository).save(any(Category.class));

        // when
        var result = this.service.createCategory("  Дивани  ", null);

        // then
        assertEquals(savedCategory, result);

        var captor = ArgumentCaptor.forClass(Category.class);
        verify(this.categoryRepository).save(captor.capture());
        verifyNoMoreInteractions(this.categoryRepository);

        var categoryToSave = captor.getValue();
        assertNull(categoryToSave.getId());
        assertEquals("Дивани", categoryToSave.getName());
        assertNull(categoryToSave.getParent());
    }

    @Test
    void createCategory_ParentIsTopLevel_SavesSubcategory() {
        // given
        var parent = new Category(1, "Дивани", null);
        doReturn(Optional.of(parent)).when(this.categoryRepository).findById(1);
        var savedCategory = new Category(2, "Кутові дивани", parent);
        doReturn(savedCategory).when(this.categoryRepository).save(any(Category.class));

        // when
        var result = this.service.createCategory("Кутові дивани", 1);

        // then
        assertEquals(savedCategory, result);

        var captor = ArgumentCaptor.forClass(Category.class);
        verify(this.categoryRepository).findById(1);
        verify(this.categoryRepository).save(captor.capture());
        verifyNoMoreInteractions(this.categoryRepository);

        assertEquals(parent, captor.getValue().getParent());
    }

    @Test
    void createCategory_ParentDoesNotExist_ThrowsNoSuchElementException() {
        // given: the mock returns Optional.empty() by default

        // when
        var exception = assertThrows(NoSuchElementException.class,
                () -> this.service.createCategory("Кутові дивани", 999));

        // then
        assertEquals("catalogue.errors.category.not_found", exception.getMessage());

        verify(this.categoryRepository).findById(999);
        verifyNoMoreInteractions(this.categoryRepository);
    }

    @Test
    void createCategory_ParentIsSubcategory_ThrowsCategoryTooDeepException() {
        // given
        var subcategory = new Category(2, "Кутові дивани", new Category(1, "Дивани", null));
        doReturn(Optional.of(subcategory)).when(this.categoryRepository).findById(2);

        // when
        var exception = assertThrows(CategoryTooDeepException.class,
                () -> this.service.createCategory("Модульні", 2));

        // then
        assertEquals("catalogue.errors.category.too_deep", exception.getMessage());

        verify(this.categoryRepository).findById(2);
        verifyNoMoreInteractions(this.categoryRepository);
    }
}
