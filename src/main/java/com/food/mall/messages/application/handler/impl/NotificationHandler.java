package com.food.mall.messages.application.handler.impl;

import com.food.mall.messages.application.dto.request.OrderReadyNotificationRequestDto;
import com.food.mall.messages.application.handler.INotificationHandler;
import com.food.mall.messages.domain.api.INotificationServicePort;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@AllArgsConstructor
public class NotificationHandler implements INotificationHandler {

    private final INotificationServicePort notificationService;

    @Override
    public void sendOrderReadyNotification(OrderReadyNotificationRequestDto orderReadyNotification) {
        notificationService.sendOrderReadyNotification(orderReadyNotification.phoneNumber(),
                orderReadyNotification.pin());
    }
}