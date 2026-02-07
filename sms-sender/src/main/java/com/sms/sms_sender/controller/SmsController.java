package com.sms.sms_sender.controller;

import com.sms.sms_sender.models.KafkaEvent;
import com.sms.sms_sender.models.SmsRequest;
import com.sms.sms_sender.models.SmsResponse;
import com.sms.sms_sender.service.SmsDeliveryService;
import com.sms.sms_sender.service.SmsEventPublisher;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/v1/sms")
public class SmsController {

    private final SmsDeliveryService smsDeliveryService;
    private final SmsEventPublisher smsEventPublisher;

    public SmsController(SmsDeliveryService smsDeliveryService, SmsEventPublisher smsEventPublisher) {
        this.smsDeliveryService = smsDeliveryService;
        this.smsEventPublisher = smsEventPublisher;
    }

    @PostMapping("/send")
    public ResponseEntity<SmsResponse> sendSms(@Valid @RequestBody SmsRequest request) {
        String phoneNumber = request.getPhoneNumber();
        String message = request.getMessage();

        boolean success = false;
        try {
            smsDeliveryService.sendSms(request);
            success = true;
            return ResponseEntity.ok(SmsResponse.success());
        } finally {
            KafkaEvent.Status status = success ? KafkaEvent.Status.SUCCESS : KafkaEvent.Status.FAILED;
            smsEventPublisher.publish(phoneNumber, message, status);
        }
    }
}
