package br.ufscar.pescd.controller;

import br.ufscar.pescd.dto.ApiErrorResponse;
import br.ufscar.pescd.exception.DuplicateResourceException;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class ApiExceptionHandlerTest {

    private final ApiExceptionHandler handler = new ApiExceptionHandler();

    @Test
    void validacaoDoEncerramentoRetornaConfirmacaoEspecifica() {
        MockHttpServletRequest request =
                new MockHttpServletRequest("POST", "/api/secretary/offers/1/close");

        MethodArgumentNotValidException exception = mock(MethodArgumentNotValidException.class);
        BindingResult bindingResult = mock(BindingResult.class);
        FieldError fieldError = new FieldError(
                "secretaryCloseOfferRequest",
                "confirm",
                "A confirmação de encerramento é obrigatória."
        );

        when(exception.getBindingResult()).thenReturn(bindingResult);
        when(bindingResult.getFieldErrors()).thenReturn(List.of(fieldError));

        ResponseEntity<ApiErrorResponse> response = handler.handleValidation(exception, request);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().message())
                .isEqualTo("A confirmação de encerramento é obrigatória.");
        assertThat(response.getBody().validationErrors())
                .containsEntry("confirm", "A confirmação de encerramento é obrigatória.");
        assertThat(response.getBody().path())
                .isEqualTo("/api/secretary/offers/1/close");
    }

    @Test
    void validacaoSemErrosDeCampoRetornaMensagemGenericaAmigavel() {
        MockHttpServletRequest request =
                new MockHttpServletRequest("POST", "/api/secretary/offers/1/close");

        MethodArgumentNotValidException exception = mock(MethodArgumentNotValidException.class);
        BindingResult bindingResult = mock(BindingResult.class);

        when(exception.getBindingResult()).thenReturn(bindingResult);
        when(bindingResult.getFieldErrors()).thenReturn(List.of());

        ResponseEntity<ApiErrorResponse> response = handler.handleValidation(exception, request);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().message()).isEqualTo("Dados inválidos na requisição.");
        assertThat(response.getBody().validationErrors()).isEmpty();
    }

    @Test
    void recursoDuplicadoRetorna409ComMensagemDeNegocio() {
        MockHttpServletRequest request =
                new MockHttpServletRequest("POST", "/api/admin/users");

        ResponseEntity<ApiErrorResponse> response = handler.handleDuplicate(
                new DuplicateResourceException("Já existe um usuário com este e-mail."),
                request
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().message())
                .isEqualTo("Já existe um usuário com este e-mail.");
        assertThat(response.getBody().path()).isEqualTo("/api/admin/users");
    }
}
