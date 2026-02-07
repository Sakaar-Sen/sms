package com.sms.sms_sender.exception;

/**
 * Exception thrown when communication with the 3rd party SMS service fails.
 * This includes connection timeouts, network errors, and unexpected responses.
 */
public class ThirdPartyServiceException extends RuntimeException {

    public ThirdPartyServiceException(String message) {
        super(message);
    }

    public ThirdPartyServiceException(String message, Throwable cause) {
        super(message, cause);
    }
}
