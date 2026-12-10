package com.food.mall.messages.infrastructure.out.sms.adapter;

import com.food.mall.messages.domain.model.NotificationModel;
import com.food.mall.messages.domain.spi.smi.ISmsSenderPort;
import com.food.mall.messages.infrastructure.configuration.properties.AwsProperties;
import com.food.mall.messages.infrastructure.out.sms.exception.SmsDeliveryException;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import software.amazon.awssdk.core.exception.SdkException;
import software.amazon.awssdk.services.sns.SnsClient;
import software.amazon.awssdk.services.sns.model.MessageAttributeValue;
import software.amazon.awssdk.services.sns.model.PublishRequest;
import software.amazon.awssdk.services.sns.model.PublishResponse;

import java.util.Map;

@Slf4j
@Component
@AllArgsConstructor
public class SnsSmsSenderAdapter implements ISmsSenderPort {

    private static final String SMS_DELIVERY_ERROR_MESSAGE = "No se pudo enviar el SMS";

    private final SnsClient snsClient;
    private final AwsProperties awsProperties;

    @Override
    public void sendSms(NotificationModel notification) {
        // publishes straight to the phone number
        PublishRequest request = PublishRequest.builder()
                .phoneNumber(notification.getPhoneNumber())
                .message(notification.getMessage())
                .messageAttributes(Map.of(awsProperties.sns().smsAttributeType(), MessageAttributeValue.builder()
                        .dataType(awsProperties.sns().smsDataType())
                        .stringValue(awsProperties.sns().smsType())
                        .build()))
                .build();
        try {
            PublishResponse response = snsClient.publish(request);
            // the message is not logged because it contains the PIN
            log.info("SMS enviado, messageId={}", response.messageId());
        } catch (SdkException ex) {
            // covers AWS errors (e.g. unverified number in sandbox) and client errors
            // (e.g. expired SSO session, no network)
            throw new SmsDeliveryException(SMS_DELIVERY_ERROR_MESSAGE, ex);
        }
    }
}
