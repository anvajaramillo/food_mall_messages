package com.food.mall.messages.domain.model.builder;

import com.food.mall.messages.domain.model.NotificationModel;

public class NotificationModelTestBuilder {

    public static final String PHONE_NUMBER = "+573005698325";
    public static final String PIN = "4821";
    public static final String ORDER_READY_MESSAGE = "Tu pedido está listo. Tu PIN para reclamarlo es " + PIN;

    private String phoneNumber = PHONE_NUMBER;
    private String message = ORDER_READY_MESSAGE;

    private NotificationModelTestBuilder() {
    }

    public static NotificationModelTestBuilder anOrderReadyNotification() {
        return new NotificationModelTestBuilder();
    }

    public NotificationModelTestBuilder withPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
        return this;
    }

    public NotificationModelTestBuilder withMessage(String message) {
        this.message = message;
        return this;
    }

    public NotificationModel build() {
        return NotificationModel.builder()
                .phoneNumber(phoneNumber)
                .message(message)
                .build();
    }
}
