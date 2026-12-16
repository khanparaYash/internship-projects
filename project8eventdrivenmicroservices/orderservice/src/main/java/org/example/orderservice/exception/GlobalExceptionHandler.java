package org.example.orderservice.exception;


import feign.FeignException;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;

@RestControllerAdvice
/**
 * Converts application, validation, and downstream-client exceptions into API error responses.
 */
public class GlobalExceptionHandler {
    private ResponseEntity<ApiError> buildError(HttpStatus status, String message, String path) {
        ApiError apiError = new ApiError(LocalDateTime.now(), status.value(), message, path);
        return ResponseEntity.status(status).body(apiError);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    /**
     * Converts illegal arguments to HTTP 400 responses.
     *
     * @param ex illegal argument exception
     * @param request current HTTP request
     * @return standard bad-request error response
     */
    public ResponseEntity<ApiError> handleIllegalArgumentException(IllegalArgumentException ex, HttpServletRequest request) {
        return buildError(HttpStatus.BAD_REQUEST, ex.getMessage(), request.getRequestURI());
    }

    @ExceptionHandler(ResourceNotFoundException.class)
    /**
     * Converts missing resources to HTTP 404 responses.
     *
     * @param ex missing-resource exception
     * @param request current HTTP request
     * @return standard not-found error response
     */
    public ResponseEntity<ApiError> handleResourceNotFoundException(ResourceNotFoundException ex, HttpServletRequest request) {
        return buildError(HttpStatus.NOT_FOUND, ex.getMessage(), request.getRequestURI());
    }

    @ExceptionHandler(InsufficientStockException.class)
    /**
     * Converts insufficient stock failures to HTTP 400 responses.
     *
     * @param ex stock failure
     * @param request current HTTP request
     * @return standard bad-request error response
     */
    public ResponseEntity<ApiError> handleInsufficientStockException(InsufficientStockException ex, HttpServletRequest request) {
        return buildError(HttpStatus.BAD_REQUEST, ex.getMessage(), request.getRequestURI());
    }

    @ExceptionHandler(ServiceUnavailableException.class)
    /**
     * Converts downstream unavailability to HTTP 503 responses.
     *
     * @param ex unavailable-service exception
     * @param request current HTTP request
     * @return standard service-unavailable error response
     */
    public ResponseEntity<ApiError> handleServiceUnavailableException(ServiceUnavailableException ex, HttpServletRequest request) {
        return buildError(HttpStatus.SERVICE_UNAVAILABLE, ex.getMessage(), request.getRequestURI());
    }

    @ExceptionHandler(InvalidOperationException.class)
    /**
     * Converts invalid order operations to HTTP 400 responses.
     *
     * @param ex invalid-operation exception
     * @param request current HTTP request
     * @return standard bad-request error response
     */
    public ResponseEntity<ApiError> handleInvalidOperationException(InvalidOperationException ex, HttpServletRequest request) {
        return buildError(HttpStatus.BAD_REQUEST, ex.getMessage(), request.getRequestURI());
    }

    @ExceptionHandler(PaymentFailedException.class)
    /**
     * Converts payment failures to HTTP 402 responses.
     *
     * @param ex payment failure
     * @param request current HTTP request
     * @return standard payment-required error response
     */
    public ResponseEntity<ApiError> handlePaymentFailedException(PaymentFailedException ex, HttpServletRequest request) {
        return buildError(HttpStatus.PAYMENT_REQUIRED, ex.getMessage(), request.getRequestURI());
    }

    @ExceptionHandler(FeignException.BadRequest.class)
    /**
     * Converts downstream bad-request responses to HTTP 400 responses.
     *
     * @param ex Feign bad-request exception
     * @param request current HTTP request
     * @return standard bad-request error response
     */
    public ResponseEntity<ApiError> handleValidationException(FeignException.BadRequest ex, HttpServletRequest request) {
        return buildError(HttpStatus.BAD_REQUEST, ex.getMessage(), request.getRequestURI());
    }

    @ExceptionHandler(FeignException.NotFound.class)
    /**
     * Extracts a downstream not-found message and maps it to HTTP 404.
     *
     * @param ex Feign not-found exception
     * @param request current HTTP request
     * @return standard not-found error response
     */
    public ResponseEntity<ApiError> handleNotFoundException(FeignException.NotFound ex, HttpServletRequest request) {
        String error = ex.contentUTF8();
        return buildError(HttpStatus.NOT_FOUND, error.substring(error.indexOf("\"message\":\"") + 11, error.lastIndexOf("\",\"path\"")), request.getRequestURI());
    }

    @ExceptionHandler(FeignException.FeignClientException.class)
    /**
     * Extracts a downstream client error and maps it to HTTP 402.
     *
     * @param ex Feign client exception
     * @param request current HTTP request
     * @return standard payment-required error response
     */
    public ResponseEntity<ApiError> handleClientException(FeignException.FeignClientException ex, HttpServletRequest request) {
        String error = ex.contentUTF8();
        return buildError(HttpStatus.PAYMENT_REQUIRED, error.substring(error.indexOf("\"message\":\"") + 11, error.lastIndexOf("\",\"path\"")), request.getRequestURI());
    }

    @ExceptionHandler(FeignException.class)
    /**
     * Converts generic Feign failures to a catalog-service unavailable response.
     *
     * @param ex Feign exception
     * @param request current HTTP request
     * @return standard service-unavailable error response
     */
    public ResponseEntity<ApiError> handleFeignException(FeignException ex, HttpServletRequest request) {
        return buildError(HttpStatus.SERVICE_UNAVAILABLE, "Catalog Service is unavailable from global", request.getRequestURI());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    /**
     * Returns the first bean-validation field message as HTTP 400.
     *
     * @param ex validation exception
     * @param request current HTTP request
     * @return standard bad-request error response
     */
    public ResponseEntity<ApiError> handleValidationException(MethodArgumentNotValidException ex, HttpServletRequest request) {
        String message = ex.getBindingResult().getFieldErrors().stream().findFirst().map(FieldError::getDefaultMessage).orElse("Validation failed");
        return buildError(HttpStatus.BAD_REQUEST, message, request.getRequestURI());
    }

    @ExceptionHandler(Exception.class)
    /**
     * Converts uncategorized exceptions to a generic HTTP 500 response.
     *
     * @param ex unexpected exception
     * @param request current HTTP request
     * @return standard internal-server-error response
     */
    public ResponseEntity<ApiError> handleGenericException(Exception ex, HttpServletRequest request) {
        return buildError(HttpStatus.INTERNAL_SERVER_ERROR, "Something went wrong", request.getRequestURI());
    }
}
