package com.food.mall.messages.domain.model;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Builder
public class NotificationModel {

    // destination number in E.164 format (e.g. +573005698325)
    private String phoneNumber;
    // final SMS text, already built by the use case (includes the PIN)
    private String message;

}