package com.sms.sms_sender.exception;

/**
 * Exception thrown when attempting to send SMS to a blocked phone number.
 */
public class PhoneNumberBlockedException extends RuntimeException {

    private final String phoneNumber;

    public PhoneNumberBlockedException(String phoneNumber) {
        super("Phone number is blocked: " + phoneNumber);
        this.phoneNumber = phoneNumber;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }
}
