package com.sms.sms_sender.models;

import java.util.Date;

import com.fasterxml.jackson.annotation.JsonFormat;

public class KafkaEvent {

    public enum Status {
        SUCCESS,
        FAILED
    }

    private String phoneNumber;
    private String message;
    private Status status;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss.SSSXXX", timezone = "UTC")
    private Date createdAt;

    public KafkaEvent() {
    }

    public KafkaEvent(String phoneNumber, String message, Status status) {
        this.phoneNumber = phoneNumber;
        this.message = message;
        this.status = status;
        this.createdAt = new Date();
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public Status getStatus() {
        return status;
    }

    public void setStatus(Status status) {
        this.status = status;
    }

    public Date getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Date createdAt) {
        this.createdAt = createdAt;
    }

    @Override
    public String toString() {
        return "SmsEvent [phoneNumber=" + phoneNumber + ", message=" + message + ", status=" + status
                + ", createdAt="
                + createdAt + "]";
    }
}
