package com.food.mall.messages.infrastructure.out.sms.exception;

public class SmsDeliveryException extends RuntimeException {

    public SmsDeliveryException(String message, Throwable cause) {
        super(message, cause);
    }
}
