package me.mason.management.infrastructure.adapter.in.web;

import me.mason.management.domain.exception.DuplicateLocationNameException;
import me.mason.management.domain.exception.InvalidExpiryDateException;
import me.mason.management.domain.exception.ExpiredStockException;
import me.mason.management.domain.exception.InvalidQuantityException;
import me.mason.management.domain.exception.LocationDoesNotExistException;
import me.mason.management.domain.exception.NotEnoughStockException;
import me.mason.management.domain.exception.NotFindStockException;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import jakarta.validation.ConstraintViolationException;

@RestControllerAdvice
public class GlobalExceptionHandler {

    public record ErrorResponse(String message) {
    }

    @ExceptionHandler(NotFindStockException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ErrorResponse notFound(RuntimeException e) {
        return new ErrorResponse(e.getMessage());
    }

    @ExceptionHandler(DuplicateLocationNameException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public ErrorResponse conflict(RuntimeException e) {
        return new ErrorResponse(e.getMessage());
    }

    @ExceptionHandler({
            LocationDoesNotExistException.class,
            NotEnoughStockException.class,
            ExpiredStockException.class,
            InvalidExpiryDateException.class,
            InvalidQuantityException.class,
            ConstraintViolationException.class
    })
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ErrorResponse badRequest(RuntimeException e) {
        return new ErrorResponse(e.getMessage());
    }
}
