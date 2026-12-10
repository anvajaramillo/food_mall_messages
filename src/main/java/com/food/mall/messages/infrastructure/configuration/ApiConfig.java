package com.food.mall.messages.infrastructure.configuration;

import com.food.mall.messages.domain.api.INotificationServicePort;
import com.food.mall.messages.domain.spi.smi.ISmsSenderPort;
import com.food.mall.messages.domain.usecase.NotificationUseCase;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ApiConfig {

    @Bean
    public INotificationServicePort notificationUseCase(ISmsSenderPort smsSender) {
        return new NotificationUseCase(smsSender);
    }
}
