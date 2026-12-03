package com.furnitureshop.catalogue.controller;

import com.furnitureshop.catalogue.controller.payload.NewCategoryPayload;
import com.furnitureshop.catalogue.entity.Category;
import com.furnitureshop.catalogue.service.CategoryService;
import com.furnitureshop.catalogue.service.CategoryTooDeepException;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.context.MessageSource;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Locale;
import java.util.NoSuchElementException;

/**
 * Categories of products. Validation errors are handled by ProblemDetailsControllerAdvice.
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("catalogue-api/categories")
public class CategoriesRestController {

    private final CategoryService categoryService;

    private final MessageSource messageSource;

    /**
     * 201 Created + the category (with its parent) in the body. No Location header: there is no "GET one category" yet.
     */
    @PostMapping
    public ResponseEntity<Category> createCategory(@Valid @RequestBody NewCategoryPayload payload) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(this.categoryService.createCategory(payload.name(), payload.parentId()));
    }

    /**
     * The parent from the request body does not exist, or is a subcategory itself: the request is wrong -> 400.
     * Both exceptions carry a key of messages.properties.
     */
    @ExceptionHandler({NoSuchElementException.class, CategoryTooDeepException.class})
    public ResponseEntity<ProblemDetail> handleBadParent(RuntimeException exception, Locale locale) {
        return ResponseEntity.badRequest()
                .body(ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST,
                        this.messageSource.getMessage(exception.getMessage(), new Object[0],
                                exception.getMessage(), locale)));
    }

    /**
     * The only constraint a valid request can break is the unique name within the parent -> 409 Conflict.
     */
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ProblemDetail> handleDataIntegrityViolationException(Locale locale) {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT,
                        this.messageSource.getMessage("catalogue.errors.category.name_already_exists", new Object[0],
                                "catalogue.errors.category.name_already_exists", locale)));
    }
}
