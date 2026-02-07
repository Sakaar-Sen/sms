package com.sms.sms_sender.models;

public class SmsResponse {

    private String status;
    private String message;

    public SmsResponse() {
    }

    public SmsResponse(String status, String message) {
        this.status = status;
        this.message = message;
    }

    public static SmsResponse success() {
        return new SmsResponse("SUCCESS", "SMS sent successfully");
    }

    public static SmsResponse error(String message) {
        return new SmsResponse("FAILED", message);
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
