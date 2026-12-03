package com.furnitureshop.catalogue.controller;

import com.furnitureshop.catalogue.controller.payload.NewColorPayload;
import com.furnitureshop.catalogue.entity.Color;
import com.furnitureshop.catalogue.service.ColorService;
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

/**
 * Dictionary of colours. Validation errors are handled by ProblemDetailsControllerAdvice.
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("catalogue-api/colors")
public class ColorsRestController {

    private final ColorService colorService;

    private final MessageSource messageSource;

    /**
     * 201 Created + the colour in the body. No Location header: there is no "GET one colour" endpoint yet.
     */
    @PostMapping
    public ResponseEntity<Color> createColor(@Valid @RequestBody NewColorPayload payload) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(this.colorService.createColor(payload.name(), payload.hex()));
    }

    /**
     * The only constraint a valid payload can break is the unique colour name -> 409 Conflict.
     */
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ProblemDetail> handleDataIntegrityViolationException(Locale locale) {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT,
                        this.messageSource.getMessage("catalogue.errors.color.name_already_exists", new Object[0],
                                "catalogue.errors.color.name_already_exists", locale)));
    }
}
