package com.subsphere.subsphere.exception;

import jakarta.persistence.FieldResult;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(PlanNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public String handlePlanNotFound(
            PlanNotFoundException ex) {

        return ex.getMessage();
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Map<String, String> handleValidation(
            MethodArgumentNotValidException ex) {

        Map<String, String> errors = new HashMap<>();

        for (FieldError error :
                ex.getBindingResult().getFieldErrors()) {

            errors.put(
                    error.getField(),
                    error.getDefaultMessage()
            );
        }

        return errors;
    }

    @ExceptionHandler(DuplicatePlanException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public String handleDuplicatePlanException(DuplicatePlanException ex){
        return  ex.getMessage();

    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public String handleDataIntegrityViolation(
            DataIntegrityViolationException ex) {

       return ex.getMessage();

    }
    @ExceptionHandler(IllegalArgumentException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public String handleIllegalArgument(
            IllegalArgumentException ex) {

        return ex.getMessage();
    }

    @ExceptionHandler(DuplicateEmailException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public String handleDuplicateEmail(
            DuplicateEmailException ex) {

        return ex.getMessage();

    }

    @ExceptionHandler(UserNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public String handleUserNotFound(UserNotFoundException ex) {
        return ex.getMessage();
    }

    @ExceptionHandler(BadCredentialsException.class)
    @ResponseStatus(HttpStatus.UNAUTHORIZED)
    public String handleBadCredential(BadCredentialsException ex){
        return "Invalid email or password";
    }

    @ExceptionHandler(DisabledException.class)
    @ResponseStatus(HttpStatus.UNAUTHORIZED)
    public String handleDisabledException(DisabledException ex){
        return "Invalid email or password";
    }

    @ExceptionHandler(InvalidRefreshTokenException.class)
    @ResponseStatus(HttpStatus.UNAUTHORIZED)
    public String handleInvalidRefreshToken(
            InvalidRefreshTokenException ex) {

        return ex.getMessage();
    }

    @ExceptionHandler(ActiveSubscriptionExistsException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public String handleActiveSubscriptionExists(
            ActiveSubscriptionExistsException ex) {

        return ex.getMessage();
    }

    @ExceptionHandler(InactivePlanException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public String handleInactivePlan(InactivePlanException ex){
        return ex.getMessage();
    }
    @ExceptionHandler(SubscriptionNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public String handleSubscriptionNotFound(
            SubscriptionNotFoundException ex) {

        return ex.getMessage();
    }

    @ExceptionHandler(InvalidSubscriptionStateException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public String handleInvalidSubscriptionState(
            InvalidSubscriptionStateException ex) {

        return ex.getMessage();
    }
}
