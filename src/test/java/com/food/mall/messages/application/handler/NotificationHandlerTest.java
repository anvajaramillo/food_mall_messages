package com.food.mall.messages.application.handler;

import com.food.mall.messages.application.dto.builder.request.NotificationRequestDtoTestBuilder;
import com.food.mall.messages.application.dto.request.NotificationRequestDto;
import com.food.mall.messages.application.handler.impl.NotificationHandler;
import com.food.mall.messages.domain.api.INotificationServicePort;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static com.food.mall.messages.application.dto.builder.request.NotificationRequestDtoTestBuilder.PHONE_NUMBER;
import static com.food.mall.messages.application.dto.builder.request.NotificationRequestDtoTestBuilder.PIN;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;

@ExtendWith(MockitoExtension.class)
class NotificationHandlerTest {

    @Mock
    private INotificationServicePort notificationService;
    @InjectMocks
    private NotificationHandler notificationHandler;

    private static final NotificationRequestDto notificationRequest =
            NotificationRequestDtoTestBuilder.aNotificationRequest().build();

    @Test
    void sendNotificationShouldPassPhoneNumberAndPinToTheService() {
        notificationHandler.sendNotification(notificationRequest);

        verify(notificationService).sendNotification(PHONE_NUMBER, PIN);
        verifyNoMoreInteractions(notificationService);
    }

    @Test
    void sendNotificationShouldPropagateExceptionWhenServiceFails() {
        RuntimeException serviceError = new RuntimeException("service error");
        doThrow(serviceError).when(notificationService).sendNotification(any(), any());

        RuntimeException thrown = assertThrows(RuntimeException.class,
                () -> notificationHandler.sendNotification(notificationRequest));

        assertSame(serviceError, thrown);
    }
}
