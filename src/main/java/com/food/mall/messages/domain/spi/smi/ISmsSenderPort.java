package com.food.mall.messages.domain.spi.smi;

import com.food.mall.messages.domain.model.NotificationModel;

public interface ISmsSenderPort {

    void sendSms(NotificationModel notification);
}
