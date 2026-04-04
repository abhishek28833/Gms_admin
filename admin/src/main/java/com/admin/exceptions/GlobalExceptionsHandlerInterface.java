package com.admin.exceptions;

import com.admin.controller.base.GlobalApiResponse;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.oauth2.server.resource.InvalidBearerTokenException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.context.request.WebRequest;

public interface GlobalExceptionsHandlerInterface  {
    public ResponseEntity<Object> handleMethodArgumentNotValid(MethodArgumentNotValidException ex, HttpHeaders headers, HttpStatus status, WebRequest request);
    public ResponseEntity<GlobalApiResponse> handleGmsException(GmsExceptionHandler ex, HttpServletRequest request);
    public ResponseEntity<GlobalApiResponse> handleInvalidToken(InvalidBearerTokenException ex, HttpServletRequest request);
    public ResponseEntity<GlobalApiResponse> handleAccessDenied(AccessDeniedException ex, HttpServletRequest request);
    public ResponseEntity<GlobalApiResponse> handleGenericException(Exception ex, HttpServletRequest request);
}
