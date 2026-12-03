package com.furnitureshop.catalogue.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.context.MessageSource;
import org.springframework.context.support.DefaultMessageSourceResolvable;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

/**
 * Error handling shared by all controllers.
 * <p>
 * ResponseEntityExceptionHandler turns every standard Spring MVC exception (unknown path, malformed JSON,
 * wrong method...) into a ProblemDetail. Boot registers its own subclass only when the application has none
 * ({@code @ConditionalOnMissingBean}), so this class replaces it and changes one case: validation errors.
 */
@ControllerAdvice
@RequiredArgsConstructor
public class ProblemDetailsControllerAdvice extends ResponseEntityExceptionHandler {

    private final MessageSource messageSource;

    /**
     * {@code @Valid} failed -> 400 ProblemDetail with all messages in the "errors" property.
     * The messages are already translated: Boot resolves "{key}" of the annotations from messages.properties.
     */
    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(MethodArgumentNotValidException exception,
                                                                  HttpHeaders headers, HttpStatusCode status,
                                                                  WebRequest request) {
        var problemDetail = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST,
                this.messageSource.getMessage("catalogue.errors.request_is_invalid", new Object[0],
                        "catalogue.errors.request_is_invalid", request.getLocale()));
        problemDetail.setProperty("errors", exception.getAllErrors().stream()
                .map(DefaultMessageSourceResolvable::getDefaultMessage)
                .toList());
        return ResponseEntity.badRequest().body(problemDetail);
    }
}
