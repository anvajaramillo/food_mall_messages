package com.food.mall.messages.infrastructure.out.sms.adapter;

import com.food.mall.messages.domain.model.NotificationModel;
import com.food.mall.messages.domain.model.builder.NotificationModelTestBuilder;
import com.food.mall.messages.infrastructure.configuration.properties.AwsProperties;
import com.food.mall.messages.infrastructure.out.sms.exception.SmsDeliveryException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import software.amazon.awssdk.core.exception.SdkClientException;
import software.amazon.awssdk.core.exception.SdkException;
import software.amazon.awssdk.services.sns.SnsClient;
import software.amazon.awssdk.services.sns.model.InvalidParameterException;
import software.amazon.awssdk.services.sns.model.MessageAttributeValue;
import software.amazon.awssdk.services.sns.model.PublishRequest;
import software.amazon.awssdk.services.sns.model.PublishResponse;

import java.util.Map;

import static com.food.mall.messages.domain.model.builder.NotificationModelTestBuilder.ORDER_READY_MESSAGE;
import static com.food.mall.messages.domain.model.builder.NotificationModelTestBuilder.PHONE_NUMBER;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SnsSmsSenderAdapterTest {

    private static final String SMS_TYPE = "Transactional";
    private static final String SMS_DATA_TYPE = "String";
    private static final String SMS_ATTRIBUTE_TYPE = "AWS.SNS.SMS.SMSType";
    private static final String MESSAGE_ID = "message-id-123";
    private static final String SMS_DELIVERY_ERROR_MESSAGE = "No se pudo enviar el SMS";


    private static final PublishResponse publishResponse = PublishResponse.builder().messageId(MESSAGE_ID).build();

    @Mock
    private SnsClient snsClient;
    @Spy
    private AwsProperties awsProperties = new AwsProperties("us-east-2", "food-mall",
            new AwsProperties.Sns(SMS_TYPE, SMS_DATA_TYPE, SMS_ATTRIBUTE_TYPE));
    @InjectMocks
    private SnsSmsSenderAdapter snsSmsSenderAdapter;

    @Captor
    private ArgumentCaptor<PublishRequest> requestCaptor;
    private static final NotificationModel notification = NotificationModelTestBuilder.anOrderReadyNotification().build();

    @Test
    void sendSmsShouldPublishToThePhoneNumberWithTheMessage() {
        when(snsClient.publish(any(PublishRequest.class))).thenReturn(publishResponse);

        snsSmsSenderAdapter.sendSms(notification);

        verify(snsClient).publish(requestCaptor.capture());
        PublishRequest request = requestCaptor.getValue();
        assertEquals(PHONE_NUMBER, request.phoneNumber());
        assertEquals(ORDER_READY_MESSAGE, request.message());
    }

    @Test
    void sendSmsShouldSendTheSmsTypeAttributeFromProperties() {
        when(snsClient.publish(any(PublishRequest.class))).thenReturn(publishResponse);

        snsSmsSenderAdapter.sendSms(notification);

        verify(snsClient).publish(requestCaptor.capture());
        Map<String, MessageAttributeValue> expectedAttributes = Map.of(SMS_ATTRIBUTE_TYPE,
                MessageAttributeValue.builder().dataType(SMS_DATA_TYPE).stringValue(SMS_TYPE).build());
        assertEquals(expectedAttributes, requestCaptor.getValue().messageAttributes());
    }

    @Test
    void sendSmsShouldThrowSmsDeliveryExceptionWhenAwsCannotBeReached() {
        // e.g. expired SSO session or no network
        SdkException clientError = SdkClientException.create("Unable to load credentials");
        when(snsClient.publish(any(PublishRequest.class))).thenThrow(clientError);

        SmsDeliveryException thrown = assertThrows(SmsDeliveryException.class,
                () -> snsSmsSenderAdapter.sendSms(notification));

        assertEquals(SMS_DELIVERY_ERROR_MESSAGE, thrown.getMessage());
        assertSame(clientError, thrown.getCause());
    }
}
