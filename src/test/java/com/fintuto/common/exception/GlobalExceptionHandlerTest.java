package com.fintuto.common.exception;

import com.fintuto.common.dto.ErrorResponse;
import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.mock.http.MockHttpInputMessage;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.core.MethodParameter;

import static org.assertj.core.api.Assertions.assertThat;

class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    @Test
    void manejaFinTuToException() {
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/v1/test");
        ResourceNotFoundException ex = new ResourceNotFoundException("Usuario", 10);

        ResponseEntity<ErrorResponse> response = handler.handleFinTuToException(ex, request);

        assertThat(response.getStatusCode().value()).isEqualTo(404);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getErrorCode()).isEqualTo("RESOURCE_NOT_FOUND");
        assertThat(response.getBody().getMessage()).contains("Usuario");
        assertThat(response.getBody().getPath()).isEqualTo("/api/v1/test");
        assertThat(response.getBody().getTimestamp()).isNotNull();
    }

    @Test
    void manejaValidationConErroresPorCampo() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest("POST", "/api/v1/auth/register");
        BeanPropertyBindingResult bindingResult = new BeanPropertyBindingResult(new Object(), "req");
        bindingResult.addError(new FieldError("req", "correo", "El correo es obligatorio"));
        bindingResult.addError(new FieldError("req", "password", "La contraseña es obligatoria"));

        MethodParameter param = new MethodParameter(this.getClass().getDeclaredMethod("dummy", String.class), 0);
        MethodArgumentNotValidException ex = new MethodArgumentNotValidException(param, bindingResult);

        ResponseEntity<ErrorResponse> response = handler.handleValidation(ex, request);

        assertThat(response.getStatusCode().value()).isEqualTo(400);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getErrorCode()).isEqualTo("VALIDATION_ERROR");
        assertThat(response.getBody().getValidationErrors())
                .containsEntry("correo", "El correo es obligatorio")
                .containsEntry("password", "La contraseña es obligatoria");
        assertThat(response.getBody().getPath()).isEqualTo("/api/v1/auth/register");
    }

    @Test
    void manejaMensajeNoLegible() {
        MockHttpServletRequest request = new MockHttpServletRequest("POST", "/api/v1/test");
        HttpMessageNotReadableException ex = new HttpMessageNotReadableException("bad", new MockHttpInputMessage(new byte[0]));

        ResponseEntity<ErrorResponse> response = handler.handleUnreadable(ex, request);

        assertThat(response.getStatusCode().value()).isEqualTo(400);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getErrorCode()).isEqualTo("MALFORMED_REQUEST");
    }

    @Test
    void manejaErrorGenerico() {
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/v1/test");

        ResponseEntity<ErrorResponse> response = handler.handleGeneric(new RuntimeException("boom"), request);

        assertThat(response.getStatusCode().value()).isEqualTo(500);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getErrorCode()).isEqualTo("INTERNAL_SERVER_ERROR");
        assertThat(response.getBody().getMessage()).isEqualTo("Ocurrio un error interno inesperado.");
    }

    @SuppressWarnings("unused")
    private void dummy(String value) { }
}
