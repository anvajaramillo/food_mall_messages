package com.food.mall.messages.application.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

@Schema(description = "Datos para avisarle al cliente que su pedido está listo")
public record OrderReadyNotificationRequestDto(

        // same rule as the phone number in food_mall_users: up to 13 characters, optional leading +
        @Schema(example = "+573005698325")
        @NotBlank(message = "El celular es obligatorio")
        @Pattern(regexp = "^\\+?\\d{1,12}$", message = "El celular debe tener máximo 13 caracteres: números y un + inicial opcional")
        String phoneNumber,

        @Schema(example = "4821")
        @NotBlank(message = "El PIN es obligatorio")
        String pin
) {
}