package com.food.mall.messages.application.dto.builder.request;

import com.food.mall.messages.application.dto.request.NotificationRequestDto;

public class NotificationRequestDtoTestBuilder {

    public static final String PHONE_NUMBER = "+573005698325";
    public static final String PIN = "4821";

    private String phoneNumber = PHONE_NUMBER;
    private String pin = PIN;

    private NotificationRequestDtoTestBuilder() {
    }

    public static NotificationRequestDtoTestBuilder aNotificationRequest() {
        return new NotificationRequestDtoTestBuilder();
    }

    public NotificationRequestDtoTestBuilder withPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
        return this;
    }

    public NotificationRequestDtoTestBuilder withPin(String pin) {
        this.pin = pin;
        return this;
    }

    public NotificationRequestDto build() {
        return new NotificationRequestDto(phoneNumber, pin);
    }

    // A null field is written as JSON null, to test the @NotBlank validations
    public String toJson() {
        return """
                {
                  "phoneNumber": %s,
                  "pin": %s
                }
                """.formatted(quote(phoneNumber), quote(pin));
    }

    private static String quote(String value) {
        return value == null ? "null" : "\"" + value + "\"";
    }
}
