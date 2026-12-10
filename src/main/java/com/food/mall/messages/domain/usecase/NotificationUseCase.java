package com.food.mall.messages.domain.usecase;

import com.food.mall.messages.domain.api.INotificationServicePort;
import com.food.mall.messages.domain.model.NotificationModel;
import com.food.mall.messages.domain.spi.smi.ISmsSenderPort;

public class NotificationUseCase implements INotificationServicePort {

    private static final String ORDER_READY_MESSAGE = "Tu pedido está listo. Tu PIN para reclamarlo es %s";

    private final ISmsSenderPort smsSender;

    public NotificationUseCase(ISmsSenderPort smsSender) {
        this.smsSender = smsSender;
    }

    @Override
    public void sendOrderReadyNotification(String phoneNumber, String pin) {
        NotificationModel notification = NotificationModel.builder()
                .phoneNumber(phoneNumber)
                .message(ORDER_READY_MESSAGE.formatted(pin))
                .build();
        smsSender.sendSms(notification);
    }
}