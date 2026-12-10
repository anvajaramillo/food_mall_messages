package com.food.mall.messages.application.handler;

import com.food.mall.messages.application.dto.request.NotificationRequestDto;

public interface INotificationHandler {

    void sendNotification(NotificationRequestDto orderReadyNotification);
}