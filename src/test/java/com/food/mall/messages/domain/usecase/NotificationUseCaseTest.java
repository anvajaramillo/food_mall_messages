package com.food.mall.messages.domain.usecase;

import com.food.mall.messages.domain.model.NotificationModel;
import com.food.mall.messages.domain.spi.smi.ISmsSenderPort;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static com.food.mall.messages.domain.model.builder.NotificationModelTestBuilder.PHONE_NUMBER;
import static com.food.mall.messages.domain.model.builder.NotificationModelTestBuilder.PIN;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;

@ExtendWith(MockitoExtension.class)
class NotificationUseCaseTest {

    private static final String PIN_MESSAGE = "Tu pedido está listo. Tu PIN para reclamarlo es " + PIN;

    @Mock
    private ISmsSenderPort smsSender;
    @InjectMocks
    private NotificationUseCase notificationUseCase;
    @Captor
    private ArgumentCaptor<NotificationModel> notificationCaptor;

    @Test
    void sendNotificationShouldSendSmsWithPhoneNumberAndOrderReadyMessage() {
        notificationUseCase.sendNotification(PHONE_NUMBER, PIN);

        verify(smsSender).sendSms(notificationCaptor.capture());
        verifyNoMoreInteractions(smsSender);
        assertEquals(PIN_MESSAGE, notificationCaptor.getValue().getMessage());
        assertEquals(PHONE_NUMBER, notificationCaptor.getValue().getPhoneNumber());
    }

    @Test
    void sendNotificationShouldPropagateExceptionWhenSmsSenderFails() {
        RuntimeException senderError = new RuntimeException("sms error");
        doThrow(senderError).when(smsSender).sendSms(any());

        RuntimeException thrown = assertThrows(RuntimeException.class,
                () -> notificationUseCase.sendNotification(PHONE_NUMBER, PIN));

        assertSame(senderError, thrown);
    }
}
