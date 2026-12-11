package br.ufscar.pescd.controller;

import br.ufscar.pescd.dto.ApiErrorResponse;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.multipart.MaxUploadSizeExceededException;

import java.time.LocalDateTime;

/**
 * Arquivo acima do limite do servidor (10 MB). O Spring recusa o envio antes de
 * escolher o controller, por isso este tratamento não fica no ApiExceptionHandler,
 * que só vale para os @RestController.
 */
@RestControllerAdvice
@Order(Ordered.HIGHEST_PRECEDENCE)
public class UploadLimitExceptionHandler {

    static final String MESSAGE = "O arquivo deve ter no máximo 5 MB.";

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResponseEntity<ApiErrorResponse> handleMaxUploadSize(
            MaxUploadSizeExceededException ex,
            HttpServletRequest request
    ) throws MaxUploadSizeExceededException {
        if (!request.getRequestURI().startsWith("/api/")) {
            // Telas Thymeleaf continuam com o tratamento padrão do Spring.
            throw ex;
        }
        HttpStatus status = HttpStatus.PAYLOAD_TOO_LARGE;
        return ResponseEntity.status(status).body(new ApiErrorResponse(
                LocalDateTime.now(),
                status.value(),
                status.getReasonPhrase(),
                MESSAGE,
                request.getRequestURI(),
                null
        ));
    }
}
