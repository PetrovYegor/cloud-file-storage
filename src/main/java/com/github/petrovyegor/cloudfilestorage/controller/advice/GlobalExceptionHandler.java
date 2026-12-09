package com.github.petrovyegor.cloudfilestorage.controller.advice;

import com.github.petrovyegor.cloudfilestorage.exception.ResourceConflictException;
import com.github.petrovyegor.cloudfilestorage.exception.UserNameAlreadyExistsException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.validation.FieldError;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {
    //400 HttpStatus.BAD_REQUEST неверный JSON, ошибка в синтаксисе или не хватает/лишнее поле
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Map<String, String>> handleInvalidJson(HttpMessageNotReadableException ex) {
        log.warn("Invalid JSON format: {}", ex.getMessage(), ex);
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("message", "Invalid JSON format"));
    }

    //400 HttpStatus.BAD_REQUEST валидация полей не прошла
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> handleValidationExceptions(MethodArgumentNotValidException ex) {
        Map<String, String> fieldErrors = new HashMap<>();
        for (FieldError error : ex.getBindingResult().getFieldErrors()) {
            fieldErrors.put(error.getField(), error.getDefaultMessage());
        }
        log.warn("Validation failed: {}", fieldErrors);

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("message", fieldErrors));
    }

    //401 HttpStatus.UNAUTHORIZED логин не существует, либо пароль не подходит
    @ExceptionHandler(BadCredentialsException.class)//Сервис UserDetailsServiceImpl бросает UsernameNotFoundException, но оно оборачивается в BadCredentialsException
    public ResponseEntity<Map<String, Object>> handleUsernameNotFoundExceptions(BadCredentialsException ex) {
        log.warn("Login does not exist: {}", ex.getMessage(), ex);
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("message", "Incorrect username or password"));
    }

    //404 HttpStatus.NOT_FOUND  Ресурс не найден в базе данных. NoResourceFoundException
    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<Map<String, String>> handleInvalidJson(NoResourceFoundException ex) {
        log.warn("Resource not found: {}", ex.getMessage(), ex);
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("message", "Resource not found"));
    }

    //405 HttpStatus.METHOD_NOT_ALLOWED Когда гет запрос посылается вместо пост запрос на такой же адрес, но для гет запроса нет обработчика
    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<Map<String, String>> handleMethodNotSupported(HttpRequestMethodNotSupportedException ex) {
        log.warn("Method not supported: {}", ex.getMessage());
        return ResponseEntity.status(HttpStatus.METHOD_NOT_ALLOWED)
                .body(Map.of("message", "HTTP method not supported for this endpoint"));
    }

    //409 HttpStatus.CONFLICT пользователь существует
    @ExceptionHandler(UserNameAlreadyExistsException.class)
    public ResponseEntity<Map<String, String>> handleUsernameExists(UserNameAlreadyExistsException ex) {
        log.warn("Login error: {}", ex.getMessage(), ex);
        return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("message", "Username already taken"));
    }

    //500 HttpStatus.INTERNAL_SERVER_ERROR непредвиденная ошибка
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, String>> handleGenericException(Exception ex) {
        log.warn("Unexpected error", ex);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of("message", "Unexpected error. We're sorry, but an unexpected error has occurred. Please try again later"));
    }
    //Для случая, когда осуществляется вход по неправильному логину или паролю ГПТ сказал лучше оставить стандартный жсон, который формируется СС конфигом "message": "Unauthorized"

    //-----------------------------------Ресурсы----------------------
    //409 HttpStatus.CONFLICT пользователь существует
    @ExceptionHandler(ResourceConflictException.class)
    public ResponseEntity<Map<String, String>> handleUsernameExists(ResourceConflictException ex) {
        log.warn("Upload error: {}", ex.getMessage(), ex);
        return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("message", "Upload error. " + ex.getMessage()));
    }
}