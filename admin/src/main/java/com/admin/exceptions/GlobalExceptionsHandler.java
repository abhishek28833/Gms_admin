package com.admin.exceptions;

import com.admin.controller.base.GlobalApiResponse;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.support.DefaultMessageSourceResolvable;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.oauth2.server.resource.InvalidBearerTokenException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionsHandler extends ResponseEntityExceptionHandler implements GlobalExceptionsHandlerInterface {

    @Autowired
    @Qualifier("errorCodeMessageSource")
    private YamlMessageSource yamlMessageSource;

    // Handle your custom GmsExceptionHandler
    @Override
    @ExceptionHandler(GmsExceptionHandler.class)
    public ResponseEntity<GlobalApiResponse> handleGmsException(GmsExceptionHandler ex, HttpServletRequest request) {

        // Load error details from yml
        LinkedHashMap<String, Object> errorDetails = yamlMessageSource
                .getMessages(ex.getErrorCode());

        Integer httpStatus = (Integer) errorDetails.get("http-status");

        // Use custom message if provided, else use yml message
        String message = ex.getMessage() != null && !ex.getMessage().isEmpty()
                ? ex.getMessage()
                : (String) errorDetails.get("message");

        log.error("GmsException at [{}] - Code: {} - Message: {}",
                request.getRequestURI(),
                ex.getErrorCode(),
                message);

        GlobalApiResponse response = GlobalApiResponse.builder()
                .statusCode(httpStatus)
                .status(false)
                .message(message)
                .data(ex.getData())
                .build();

        return ResponseEntity.status(httpStatus).body(response);
    }

    // Handle validation errors (@Valid)
    @Override
    public ResponseEntity<Object> handleMethodArgumentNotValid(MethodArgumentNotValidException ex, HttpHeaders headers, HttpStatus status, WebRequest request) {

        LinkedHashMap<String, Object> errorDetails = yamlMessageSource
                .getMessages("GMS-101");

        List<String> errors = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(DefaultMessageSourceResolvable::getDefaultMessage)
                .collect(Collectors.toList());

        log.error("Validation error: {}", errors);

        GlobalApiResponse response = GlobalApiResponse.builder()
                .statusCode(400)
                .status(false)
                .message((String) errorDetails.get("message"))
                .data(errors)
                .build();

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
    }

    //  Handle invalid/expired token from Spring Security
    @Override
    @ExceptionHandler(InvalidBearerTokenException.class)
    public ResponseEntity<GlobalApiResponse> handleInvalidToken(InvalidBearerTokenException ex, HttpServletRequest request) {

        LinkedHashMap<String, Object> errorDetails = yamlMessageSource
                .getMessages("GMS-102");

        log.error("Invalid token at [{}]: {}", request.getRequestURI(), ex.getMessage());

        GlobalApiResponse response = GlobalApiResponse.builder()
                .statusCode((Integer) errorDetails.get("http-status"))
                .status(false)
                .message((String) errorDetails.get("message"))
                .data(null)
                .build();

        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
    }

    // ✅ Handle access denied (wrong role)
    @Override
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<GlobalApiResponse> handleAccessDenied(AccessDeniedException ex, HttpServletRequest request) {

        LinkedHashMap<String, Object> errorDetails = yamlMessageSource
                .getMessages("GMS-108");

        log.error("Access denied at [{}]: {}", request.getRequestURI(), ex.getMessage());

        GlobalApiResponse response = GlobalApiResponse.builder()
                .statusCode((Integer) errorDetails.get("http-status"))
                .status(false)
                .message((String) errorDetails.get("message"))
                .data(null)
                .build();

        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(response);
    }

    // ✅ Handle all other unexpected errors
    @Override
    @ExceptionHandler(Exception.class)
    public ResponseEntity<GlobalApiResponse> handleGenericException(Exception ex, HttpServletRequest request) {

        LinkedHashMap<String, Object> errorDetails = yamlMessageSource
                .getMessages("default");

        log.error("Unexpected error at [{}]: {}", request.getRequestURI(), ex.getMessage(), ex);

        GlobalApiResponse response = GlobalApiResponse.builder()
                .statusCode((Integer) errorDetails.get("http-status"))
                .status(false)
                .message((String) errorDetails.get("message"))
                .data(null)
                .build();

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
    }
}