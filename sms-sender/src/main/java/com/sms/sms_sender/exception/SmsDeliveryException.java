package com.sms.sms_sender.exception;

/**
 * Exception thrown when the 3rd party SMS service fails to deliver the message.
 */
public class SmsDeliveryException extends RuntimeException {

    private final String phoneNumber;
    private final String reason;

    public SmsDeliveryException(String phoneNumber, String reason) {
        super("SMS delivery failed for " + phoneNumber + ": " + reason);
        this.phoneNumber = phoneNumber;
        this.reason = reason;
    }

    public SmsDeliveryException(String phoneNumber, String reason, Throwable cause) {
        super("SMS delivery failed for " + phoneNumber + ": " + reason, cause);
        this.phoneNumber = phoneNumber;
        this.reason = reason;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public String getReason() {
        return reason;
    }
}
