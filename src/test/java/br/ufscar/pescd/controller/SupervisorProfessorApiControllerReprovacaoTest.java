package br.ufscar.pescd.controller;

import br.ufscar.pescd.dto.OfferStudentSummaryResponse;
import br.ufscar.pescd.dto.RejectReportFormDTO;
import br.ufscar.pescd.entity.User;
import br.ufscar.pescd.repository.UserRepository;
import br.ufscar.pescd.service.SupervisorProfessorService;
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

// PS.03 (Mud3): reprovação do relatório pela API do supervisor.
@ExtendWith(MockitoExtension.class)
class SupervisorProfessorApiControllerReprovacaoTest {

    @Mock
    private SupervisorProfessorService supervisorProfessorService;

    @Mock
    private UserRepository userRepository;

    @Mock
    private SeaweedFsStorageService storageService;

    @InjectMocks
    private SupervisorProfessorApiController controller;

    @Test
    void reprovaORelatorioEmNomeDoProfessorAutenticado() {
        User supervisor = new User();
        supervisor.setUsername("alevada");
        when(userRepository.findByUsername("alevada")).thenReturn(Optional.of(supervisor));
        RejectReportFormDTO form = new RejectReportFormDTO();
        form.setParecer("Faltou a análise das aulas de novembro.");
        OfferStudentSummaryResponse summary = mock(OfferStudentSummaryResponse.class);
        when(supervisorProfessorService.rejectReportForApi(2L, 7L, supervisor, form)).thenReturn(summary);

        OfferStudentSummaryResponse response = controller.rejectReport(
                2L, 7L, form, new UsernamePasswordAuthenticationToken("alevada", "123456"));

        assertThat(response).isSameAs(summary);
    }
}
