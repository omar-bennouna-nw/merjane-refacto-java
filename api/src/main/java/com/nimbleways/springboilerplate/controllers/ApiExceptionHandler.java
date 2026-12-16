package com.nimbleways.springboilerplate.controllers;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.nimbleways.springboilerplate.dto.error.ErrorResponse;
import com.nimbleways.springboilerplate.services.exceptions.OrderNotFoundException;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@RestControllerAdvice
public class ApiExceptionHandler {

    @ExceptionHandler(OrderNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ErrorResponse handleOrderNotFound(OrderNotFoundException exception) {
        log.warn("Request rejected: {}", exception.getMessage());
        return new ErrorResponse(exception.getMessage());
    }
}
