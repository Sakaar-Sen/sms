package com.sms.sms_sender.models;

/**
 * Response from the third-party SMS service.
 */
public class ThirdPartyResponse {

    private String status;
    private String message;

    public ThirdPartyResponse() {
    }

    public ThirdPartyResponse(String status) {
        this.status = status;
    }

    public ThirdPartyResponse(String status, String message) {
        this.status = status;
        this.message = message;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}
