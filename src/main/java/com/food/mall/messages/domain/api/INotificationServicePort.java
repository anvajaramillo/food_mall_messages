package com.food.mall.messages.domain.api;

public interface INotificationServicePort {

    // sends the SMS telling the client that the order is ready, with the PIN to claim it
    void sendOrderReadyNotification(String phoneNumber, String pin);
}