package br.ufscar.pescd.controller;

import br.ufscar.pescd.dto.ApiErrorResponse;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.multipart.MaxUploadSizeExceededException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class UploadLimitExceptionHandlerTest {

    private final UploadLimitExceptionHandler handler = new UploadLimitExceptionHandler();
    private final MaxUploadSizeExceededException tooLarge = new MaxUploadSizeExceededException(10L * 1024 * 1024);

    @Test
    void envioPelaApiAcimaDoLimiteRetorna413ComMensagemClara() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest("POST", "/api/aluno/ofertas/1/plano");

        ResponseEntity<ApiErrorResponse> response = handler.handleMaxUploadSize(tooLarge, request);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.PAYLOAD_TOO_LARGE);
        assertThat(response.getBody().message()).isEqualTo("O arquivo deve ter no máximo 5 MB.");
        assertThat(response.getBody().path()).isEqualTo("/api/aluno/ofertas/1/plano");
    }

    @Test
    void envioPelasTelasThymeleafSegueOTratamentoPadrao() {
        MockHttpServletRequest request = new MockHttpServletRequest("POST", "/aluno/ofertas/1/plano");

        assertThatThrownBy(() -> handler.handleMaxUploadSize(tooLarge, request)).isSameAs(tooLarge);
    }
}
