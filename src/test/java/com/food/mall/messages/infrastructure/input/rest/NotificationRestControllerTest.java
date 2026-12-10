package com.food.mall.messages.infrastructure.input.rest;

import com.food.mall.messages.application.dto.builder.request.NotificationRequestDtoTestBuilder;
import com.food.mall.messages.application.dto.request.NotificationRequestDto;
import com.food.mall.messages.application.handler.INotificationHandler;
import com.food.mall.messages.infrastructure.configuration.security.SecurityConfig;
import com.food.mall.messages.infrastructure.exceptionhandler.SecurityErrorHandler;
import com.food.mall.messages.infrastructure.out.sms.exception.SmsDeliveryException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.oauth2.jwt.BadJwtException;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.test.context.support.WithAnonymousUser;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(NotificationRestController.class)
@Import({SecurityConfig.class, SecurityErrorHandler.class})
@WithMockUser
class NotificationRestControllerTest {

    private static final String NOTIFICATIONS_URL = "/api/v1/notifications";

    private static final String VALIDATION_ERROR_MESSAGE = "La solicitud tiene datos inválidos";
    private static final String MALFORMED_REQUEST_MESSAGE = "El cuerpo de la solicitud no es válido o tiene un formato incorrecto";
    private static final String INTERNAL_ERROR_MESSAGE = "Ocurrió un error inesperado";
    private static final String SMS_DELIVERY_ERROR_MESSAGE = "No se pudo enviar el SMS";
    private static final String PHONE_REQUIRED_MESSAGE = "El celular es obligatorio";
    private static final String PHONE_PATTERN_MESSAGE = "El celular debe tener máximo 13 caracteres: números y un + inicial opcional";
    private static final String PIN_REQUIRED_MESSAGE = "El PIN es obligatorio";
    private static final String UNAUTHORIZED_MESSAGE = "Debes iniciar sesión para acceder a este recurso";

    // Token values: the JwtDecoder is mocked, so the text itself is never verified
    private static final String INVALID_TOKEN = "invalid.jwt.token";
    private static final String BEARER_PREFIX = "Bearer ";

    private static final String VALID_JSON = NotificationRequestDtoTestBuilder.aNotificationRequest().toJson();

    @Autowired
    private MockMvc mockMvc;
    @MockitoBean
    private INotificationHandler notificationHandler;
    @MockitoBean
    private JwtDecoder jwtDecoder;

    @Test
    void sendNotificationShouldReturnNoContentAndCallHandlerWithTheRequest() throws Exception {
        perform(VALID_JSON)
                .andExpect(status().isNoContent())
                .andExpect(content().string(""));

        // @Captor is not initialized in @WebMvcTest (no MockitoExtension), so it is created here
        ArgumentCaptor<NotificationRequestDto> requestCaptor = ArgumentCaptor.forClass(NotificationRequestDto.class);
        verify(notificationHandler).sendNotification(requestCaptor.capture());
        assertThat(requestCaptor.getValue())
                .usingRecursiveComparison()
                .isEqualTo(NotificationRequestDtoTestBuilder.aNotificationRequest().build());
    }

    @Test
    @WithAnonymousUser
    void sendNotificationShouldReturnUnauthorizedWithoutToken() throws Exception {
        perform(VALID_JSON)
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.message").value(UNAUTHORIZED_MESSAGE));

        verify(notificationHandler, never()).sendNotification(any());
    }

    @Test
    @WithAnonymousUser
    void sendNotificationShouldReturnUnauthorizedWhenTokenIsInvalid() throws Exception {
        when(jwtDecoder.decode(INVALID_TOKEN)).thenThrow(new BadJwtException("invalid signature"));

        mockMvc.perform(post(NOTIFICATIONS_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_JSON)
                        .header(HttpHeaders.AUTHORIZATION, BEARER_PREFIX + INVALID_TOKEN))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value(UNAUTHORIZED_MESSAGE));

        verify(notificationHandler, never()).sendNotification(any());
    }

    @ParameterizedTest
    @ValueSource(strings = {"3005698325", "+573005698325", "1"})
    void sendNotificationShouldAcceptPhoneNumbersThatMatchThePattern(String phoneNumber) throws Exception {
        String json = NotificationRequestDtoTestBuilder.aNotificationRequest().withPhoneNumber(phoneNumber).toJson();

        perform(json).andExpect(status().isNoContent());
    }

    @ParameterizedTest
    @ValueSource(strings = {"300-569-8325", "+57 3005698325", "57300569832512", "++573005698325", "abc"})
    void sendNotificationShouldReturnBadRequestWhenPhoneNumberDoesNotMatchThePattern(String phoneNumber) throws Exception {
        String json = NotificationRequestDtoTestBuilder.aNotificationRequest().withPhoneNumber(phoneNumber).toJson();

        perform(json)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value(VALIDATION_ERROR_MESSAGE))
                .andExpect(jsonPath("$.errors.phoneNumber").value(PHONE_PATTERN_MESSAGE));

        verify(notificationHandler, never()).sendNotification(any());
    }

    @Test
    void sendNotificationShouldReturnBadRequestWhenPhoneNumberIsNull() throws Exception {
        String json = NotificationRequestDtoTestBuilder.aNotificationRequest().withPhoneNumber(null).toJson();

        perform(json)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.phoneNumber").value(PHONE_REQUIRED_MESSAGE));

        verify(notificationHandler, never()).sendNotification(any());
    }

    @Test
    void sendNotificationShouldReturnBadRequestWhenPhoneNumberIsBlank() throws Exception {
        String json = NotificationRequestDtoTestBuilder.aNotificationRequest().withPhoneNumber(" ").toJson();

        perform(json)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.phoneNumber").exists());

        verify(notificationHandler, never()).sendNotification(any());
    }

    @ParameterizedTest
    @ValueSource(strings = {"", " "})
    void sendNotificationShouldReturnBadRequestWhenPinIsBlank(String pin) throws Exception {
        String json = NotificationRequestDtoTestBuilder.aNotificationRequest().withPin(pin).toJson();

        perform(json)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value(VALIDATION_ERROR_MESSAGE))
                .andExpect(jsonPath("$.errors.pin").value(PIN_REQUIRED_MESSAGE));

        verify(notificationHandler, never()).sendNotification(any());
    }

    @Test
    void sendNotificationShouldReturnBadRequestWhenPinIsNull() throws Exception {
        String json = NotificationRequestDtoTestBuilder.aNotificationRequest().withPin(null).toJson();

        perform(json)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.pin").value(PIN_REQUIRED_MESSAGE));

        verify(notificationHandler, never()).sendNotification(any());
    }

    @Test
    void sendNotificationShouldReturnBadRequestWhenJsonIsMalformed() throws Exception {
        perform("{\"phoneNumber\": \"+573005698325\", \"pin\": ")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value(MALFORMED_REQUEST_MESSAGE))
                .andExpect(jsonPath("$.errors").isEmpty());

        verify(notificationHandler, never()).sendNotification(any());
    }

    @Test
    void sendNotificationShouldReturnServiceUnavailableWhenSmsCannotBeSent() throws Exception {
        doThrow(new SmsDeliveryException(SMS_DELIVERY_ERROR_MESSAGE, new RuntimeException("aws error")))
                .when(notificationHandler).sendNotification(any());

        perform(VALID_JSON)
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.status").value(503))
                .andExpect(jsonPath("$.message").value(SMS_DELIVERY_ERROR_MESSAGE))
                .andExpect(jsonPath("$.errors").isEmpty())
                .andExpect(jsonPath("$.timestamp").exists());
    }

    @Test
    void sendNotificationShouldReturnInternalServerErrorWithoutDetailsWhenUnexpectedErrorOccurs() throws Exception {
        doThrow(new IllegalStateException("internal detail")).when(notificationHandler).sendNotification(any());

        perform(VALID_JSON)
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.status").value(500))
                .andExpect(jsonPath("$.message").value(INTERNAL_ERROR_MESSAGE));
    }

    private ResultActions perform(String json) throws Exception {
        return mockMvc.perform(post(NOTIFICATIONS_URL)
                .contentType(MediaType.APPLICATION_JSON)
                .content(json));
    }
}
