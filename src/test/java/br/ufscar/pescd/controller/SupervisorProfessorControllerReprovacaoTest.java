package br.ufscar.pescd.controller;

import br.ufscar.pescd.dto.ApproveReportFormDTO;
import br.ufscar.pescd.dto.RejectReportFormDTO;
import br.ufscar.pescd.entity.OfferStudent;
import br.ufscar.pescd.entity.Report;
import br.ufscar.pescd.entity.StatusChangeLog;
import br.ufscar.pescd.entity.User;
import br.ufscar.pescd.entity.WorkPlan;
import br.ufscar.pescd.repository.UserRepository;
import br.ufscar.pescd.service.SupervisorProfessorService;
import br.ufscar.pescd.storage.SeaweedFsStorageService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.ui.ExtendedModelMap;
import org.springframework.validation.BindingResult;
import org.springframework.web.servlet.mvc.support.RedirectAttributesModelMap;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

// PS.03 (Mud3): reprovação do relatório pela tela do supervisor.
@ExtendWith(MockitoExtension.class)
class SupervisorProfessorControllerReprovacaoTest {

    private static final Long OFFER_ID = 2L;
    private static final Long STUDENT_ID = 7L;

    @Mock
    private SupervisorProfessorService supervisorProfessorService;

    @Mock
    private UserRepository userRepository;

    @Mock
    private SeaweedFsStorageService storageService;

    @Mock
    private BindingResult bindingResult;

    @InjectMocks
    private SupervisorProfessorController controller;

    private final Authentication authentication = new UsernamePasswordAuthenticationToken("alevada", "123456");
    private final User professor = new User();
    private final ExtendedModelMap model = new ExtendedModelMap();
    private final RedirectAttributesModelMap redirectAttributes = new RedirectAttributesModelMap();

    @BeforeEach
    void setUp() {
        professor.setUsername("alevada");
        when(userRepository.findByUsername("alevada")).thenReturn(Optional.of(professor));
    }

    @Test
    void reprovarComParecerChamaOServicoEVoltaParaOPainelComMensagem() {
        RejectReportFormDTO form = new RejectReportFormDTO();
        form.setParecer("Faltou a análise das aulas de novembro.");
        when(bindingResult.hasErrors()).thenReturn(false);

        String view = controller.rejectReport(OFFER_ID, STUDENT_ID, form, bindingResult, model,
                authentication, redirectAttributes);

        assertThat(view).isEqualTo("redirect:/professor/supervisor/dashboard");
        verify(supervisorProfessorService).rejectReport(OFFER_ID, STUDENT_ID, professor,
                "Faltou a análise das aulas de novembro.");
        assertThat(redirectAttributes.getFlashAttributes().get("successMessage"))
                .isEqualTo("Relatório reprovado. O aluno poderá enviar um novo relatório.");
    }

    @Test
    void reprovarSemParecerVoltaParaATelaComErroENaoReprova() {
        OfferStudent enrollment = new OfferStudent();
        WorkPlan workPlan = new WorkPlan();
        Report report = new Report();
        report.setFrequency(80);
        List<StatusChangeLog> logs = List.of(new StatusChangeLog());
        when(bindingResult.hasErrors()).thenReturn(true);
        when(supervisorProfessorService.getEnrollmentForSupervisor(OFFER_ID, STUDENT_ID, professor))
                .thenReturn(enrollment);
        when(supervisorProfessorService.getReport(enrollment)).thenReturn(report);
        when(supervisorProfessorService.getWorkPlan(enrollment)).thenReturn(workPlan);
        when(supervisorProfessorService.getStatusLogs(enrollment)).thenReturn(logs);

        String view = controller.rejectReport(OFFER_ID, STUDENT_ID, new RejectReportFormDTO(), bindingResult,
                model, authentication, redirectAttributes);

        assertThat(view).isEqualTo("professor/supervisor/approve-report");
        assertThat(model.getAttribute("rejectError")).isEqualTo("Informe o parecer para reprovar o relatório.");
        assertThat(model.getAttribute("offerStudent")).isSameAs(enrollment);
        assertThat(model.getAttribute("workPlan")).isSameAs(workPlan);
        assertThat(model.getAttribute("report")).isSameAs(report);
        assertThat(model.getAttribute("statusLogs")).isSameAs(logs);
        assertThat(((ApproveReportFormDTO) model.getAttribute("form")).getFrequencia()).isEqualTo(80);
        verify(supervisorProfessorService, never()).rejectReport(anyLong(), anyLong(), any(), anyString());
    }
}
