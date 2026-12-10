package br.ufscar.pescd.controller;

import br.ufscar.pescd.dto.OfferStudentSummaryResponse;
import br.ufscar.pescd.dto.ReturnDocumentationFormDTO;
import br.ufscar.pescd.entity.User;
import br.ufscar.pescd.repository.UserRepository;
import br.ufscar.pescd.service.ProfessorResponsavelService;
import br.ufscar.pescd.storage.SeaweedFsStorageService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProfessorResponsavelApiControllerDevolucaoTest {

    @Mock
    private ProfessorResponsavelService professorResponsavelService;

    @Mock
    private UserRepository userRepository;

    @Mock
    private SeaweedFsStorageService storageService;

    @InjectMocks
    private ProfessorResponsavelApiController controller;

    @Test
    void devolveADocumentacaoEmNomeDoProfessorAutenticado() {
        User responsavel = new User();
        responsavel.setUsername("mnaldi");
        when(userRepository.findByUsername("mnaldi")).thenReturn(Optional.of(responsavel));
        ReturnDocumentationFormDTO form = new ReturnDocumentationFormDTO();
        form.setParecer("Falta a assinatura da coordenação.");
        OfferStudentSummaryResponse summary = mock(OfferStudentSummaryResponse.class);
        when(professorResponsavelService.returnDocumentationForApi(2L, 7L, responsavel, form)).thenReturn(summary);

        OfferStudentSummaryResponse response = controller.returnDocumentation(
                2L, 7L, form, new UsernamePasswordAuthenticationToken("mnaldi", "123456"));

        assertThat(response).isSameAs(summary);
    }
}
