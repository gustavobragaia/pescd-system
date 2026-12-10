package br.ufscar.pescd.dto;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

class ReturnDocumentationFormDTOTest {

    private final Validator validator = Validation.buildDefaultValidatorFactory().getValidator();

    @Test
    void devolverSemParecerEhRecusado() {
        ReturnDocumentationFormDTO form = new ReturnDocumentationFormDTO();
        form.setParecer("   ");

        Set<ConstraintViolation<ReturnDocumentationFormDTO>> erros = validator.validate(form);

        assertThat(erros).hasSize(1);
        assertThat(erros.iterator().next().getMessage()).isEqualTo("O parecer é obrigatório.");
    }

    @Test
    void devolverComParecerEhAceito() {
        ReturnDocumentationFormDTO form = new ReturnDocumentationFormDTO();
        form.setParecer("Falta a assinatura da coordenação.");

        assertThat(validator.validate(form)).isEmpty();
    }
}
