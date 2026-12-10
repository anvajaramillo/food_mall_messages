package com.food.mall.messages.application.handler.impl;

import com.food.mall.messages.application.dto.request.NotificationRequestDto;
import com.food.mall.messages.application.handler.INotificationHandler;
import com.food.mall.messages.domain.api.INotificationServicePort;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@AllArgsConstructor
public class NotificationHandler implements INotificationHandler {

    private final INotificationServicePort notificationService;

    @Override
    public void sendNotification(NotificationRequestDto notification) {
        notificationService.sendNotification(notification.phoneNumber(),
                notification.pin());
    }
}