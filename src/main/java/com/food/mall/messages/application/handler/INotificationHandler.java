package com.food.mall.messages.application.handler;

import com.food.mall.messages.application.dto.request.OrderReadyNotificationRequestDto;

public interface INotificationHandler {

    void sendOrderReadyNotification(OrderReadyNotificationRequestDto orderReadyNotification);
}