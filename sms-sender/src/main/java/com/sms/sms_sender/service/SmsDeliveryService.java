package com.sms.sms_sender.service;

import com.sms.sms_sender.exception.PhoneNumberBlockedException;
import com.sms.sms_sender.exception.SmsDeliveryException;
import com.sms.sms_sender.exception.ThirdPartyServiceException;
import com.sms.sms_sender.models.SmsRequest;
import com.sms.sms_sender.models.ThirdPartyResponse;
import com.sms.sms_sender.repository.BlocklistRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.util.Map;

@Service
public class SmsDeliveryService {

    private static final Logger log = LoggerFactory.getLogger(SmsDeliveryService.class);
    private static final String SUCCESS_STATUS = "Success";

    private final BlocklistRepository blocklistRepository;
    private final RestTemplate restTemplate;

    @Value("${sms.third-party.url}")
    private String thirdPartyServiceUrl;

    public SmsDeliveryService(BlocklistRepository blocklistRepository, RestTemplate restTemplate) {
        this.blocklistRepository = blocklistRepository;
        this.restTemplate = restTemplate;
    }

    /**
     * Sends SMS to the third-party service.
     * 
     * @throws PhoneNumberBlockedException if the phone number is blocked
     * @throws SmsDeliveryException        if 3rd party returns failure
     * @throws ThirdPartyServiceException  if there's a connection/communication
     *                                     error
     */
    public void sendSms(SmsRequest request) {
        String phoneNumber = request.getPhoneNumber();
        String message = request.getMessage();

        log.info("Processing SMS request for phone: {}", phoneNumber);

        validateNotBlocked(phoneNumber);
        sendToThirdParty(phoneNumber, message);
    }

    private void validateNotBlocked(String phoneNumber) {
        if (blocklistRepository.isBlocked(phoneNumber)) {
            log.warn("Phone number {} is blocked", phoneNumber);
            throw new PhoneNumberBlockedException(phoneNumber);
        }
    }

    private void sendToThirdParty(String phoneNumber, String message) {
        Map<String, String> payload = Map.of("phoneNumber", phoneNumber, "message", message);

        try {
            log.debug("Calling 3rd party service: {}", thirdPartyServiceUrl);
            ResponseEntity<ThirdPartyResponse> responseEntity = restTemplate.postForEntity(
                    thirdPartyServiceUrl, payload, ThirdPartyResponse.class);
            ThirdPartyResponse response = responseEntity.getBody();

            if (response != null && SUCCESS_STATUS.equals(response.getStatus())) {
                log.info("SMS sent successfully to {}", phoneNumber);
            } else {
                String reason = response != null ? response.getStatus() : "No response body";
                log.error("SMS delivery failed for {}: {}", phoneNumber, reason);
                throw new SmsDeliveryException(phoneNumber, reason);
            }
        } catch (SmsDeliveryException ex) {
            throw ex;
        } catch (ResourceAccessException ex) {
            log.error("Connection error: {}", ex.getMessage());
            throw new ThirdPartyServiceException("Unable to connect to SMS service", ex);
        } catch (RestClientException ex) {
            log.error("Client error: {}", ex.getMessage());
            throw new ThirdPartyServiceException("Error communicating with SMS service", ex);
        } catch (Exception ex) {
            log.error("Unexpected error: {}", ex.getMessage());
            throw new ThirdPartyServiceException("Unexpected error", ex);
        }
    }
}
