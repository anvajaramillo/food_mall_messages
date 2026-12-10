package com.food.mall.messages.infrastructure.configuration.properties;

import org.springframework.boot.context.properties.ConfigurationProperties;

// values come from the "aws" block of application.yml
@ConfigurationProperties(prefix = "aws")
public record AwsProperties(String region, String profile, Sns sns) {
    public record Sns(String smsType, String smsDataType, String smsAttributeType) {}
}
