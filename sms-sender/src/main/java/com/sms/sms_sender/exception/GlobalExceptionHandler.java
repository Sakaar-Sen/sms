package com.sms.sms_sender.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import com.sms.sms_sender.models.SmsResponse;

import java.util.stream.Collectors;

/**
 * Global exception handler that intercepts all exceptions thrown by controllers
 * and converts them into consistent, structured error responses.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * Handles validation errors from @Valid annotation.
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<SmsResponse> handleValidationErrors(MethodArgumentNotValidException ex) {
        String errorMessage = ex.getBindingResult().getFieldErrors().stream()
                .map(FieldError::getDefaultMessage)
                .collect(Collectors.joining(", "));

        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(SmsResponse.error(errorMessage));
    }

    /**
     * Handles PhoneNumberBlockedException when a blocked number attempts to receive
     * SMS.
     */
    @ExceptionHandler(PhoneNumberBlockedException.class)
    public ResponseEntity<SmsResponse> handlePhoneNumberBlocked(PhoneNumberBlockedException ex) {
        return ResponseEntity
                .status(HttpStatus.FORBIDDEN)
                .body(SmsResponse.error(ex.getMessage()));
    }

    /**
     * Handles SmsDeliveryException when the 3rd party service fails to deliver SMS.
     */
    @ExceptionHandler(SmsDeliveryException.class)
    public ResponseEntity<SmsResponse> handleSmsDeliveryFailure(SmsDeliveryException ex) {
        return ResponseEntity
                .status(HttpStatus.BAD_GATEWAY)
                .body(SmsResponse.error(ex.getMessage()));
    }

    /**
     * Handles ThirdPartyServiceException when communication with 3rd party fails.
     */
    @ExceptionHandler(ThirdPartyServiceException.class)
    public ResponseEntity<SmsResponse> handleThirdPartyServiceError(ThirdPartyServiceException ex) {
        return ResponseEntity
                .status(HttpStatus.SERVICE_UNAVAILABLE)
                .body(SmsResponse.error(ex.getMessage()));
    }

    /**
     * Catch-all handler for any unhandled exceptions.
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<SmsResponse> handleGenericException(Exception ex) {
        ex.printStackTrace();
        return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(SmsResponse.error("An unexpected error occurred. Please try again later."));
    }
}
