package com.food.mall.messages.infrastructure.input.rest;

import com.food.mall.messages.application.dto.request.OrderReadyNotificationRequestDto;
import com.food.mall.messages.application.handler.INotificationHandler;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/notifications")
@AllArgsConstructor
@Tag(name = "Notificaciones", description = "Envío de notificaciones por SMS a los clientes")
public class NotificationRestController {

    private final INotificationHandler notificationHandler;

    @Operation(summary = "Notificar pedido listo",
            description = "Envía un SMS al cliente avisando que su pedido está listo, con el PIN para reclamarlo.")
    @ApiResponse(responseCode = "204", description = "SMS enviado")
    @ApiResponse(responseCode = "400", description = "Datos inválidos o celular con formato incorrecto")
    @ApiResponse(responseCode = "503", description = "No se pudo enviar el SMS")
    @PostMapping("/statuses/order-ready")
    public ResponseEntity<Void> sendOrderReadyNotification(
            @Valid @RequestBody OrderReadyNotificationRequestDto orderReadyNotificationRequestDto) {
        notificationHandler.sendOrderReadyNotification(orderReadyNotificationRequestDto);
        return ResponseEntity.noContent().build();
    }
}
