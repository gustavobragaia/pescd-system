package br.ufscar.pescd.controller;

import br.ufscar.pescd.dto.DocumentationForm;
import br.ufscar.pescd.dto.ReportForm;
import br.ufscar.pescd.dto.StudentEnrollmentDetailsResponse;
import br.ufscar.pescd.dto.StudentOfferSummaryResponse;
import br.ufscar.pescd.dto.UserSummaryResponse;
import br.ufscar.pescd.dto.WorkPlanForm;
import br.ufscar.pescd.entity.Documentation;
import br.ufscar.pescd.entity.OfferStudent;
import br.ufscar.pescd.entity.Report;
import br.ufscar.pescd.entity.WorkPlan;
import br.ufscar.pescd.service.StudentOfferService;
import br.ufscar.pescd.storage.PdfDownload;
import br.ufscar.pescd.storage.SeaweedFsStorageService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.TestingAuthenticationToken;
import org.springframework.security.core.Authentication;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class StudentOfferApiControllerTest {

    private static final Long ID = 100L;
    private static final String USERNAME = "jlima";
    private static final byte[] CONTENT = {1, 2, 3};

    @Mock
    private StudentOfferService studentOfferService;

    @Mock
    private SeaweedFsStorageService storageService;

    private StudentOfferApiController controller;

    private final Authentication authentication = new TestingAuthenticationToken(USERNAME, null);
    private final OfferStudent enrollment = new OfferStudent();
    private final StudentEnrollmentDetailsResponse details = mock(StudentEnrollmentDetailsResponse.class);

    @BeforeEach
    void setUp() {
        controller = new StudentOfferApiController(studentOfferService, new PdfDownload(storageService));
        enrollment.setId(ID);
    }

    @Test
    void listaAsInscricoesDoAlunoAutenticado() {
        StudentOfferSummaryResponse summary = mock(StudentOfferSummaryResponse.class);
        when(studentOfferService.listEnrollmentsForApi(USERNAME)).thenReturn(List.of(summary));

        assertThat(controller.listEnrollments(authentication)).containsExactly(summary);
    }

    @Test
    void detalhaAInscricaoDoAlunoAutenticado() {
        when(studentOfferService.getEnrollmentDetailsForApi(ID, USERNAME)).thenReturn(details);

        assertThat(controller.enrollmentDetails(ID, authentication)).isSameAs(details);
    }

    @Test
    void listaOsProfessores() {
        UserSummaryResponse professor = mock(UserSummaryResponse.class);
        when(studentOfferService.listProfessorsForApi()).thenReturn(List.of(professor));

        assertThat(controller.listProfessors()).containsExactly(professor);
    }

    @Test
    void enviaOPlanoEmNomeDoAlunoAutenticado() {
        WorkPlanForm form = new WorkPlanForm();
        when(studentOfferService.submitWorkPlanForApi(ID, USERNAME, form)).thenReturn(details);

        assertThat(controller.submitWorkPlan(ID, form, authentication)).isSameAs(details);
    }

    @Test
    void enviaADocumentacaoEmNomeDoAlunoAutenticado() {
        DocumentationForm form = new DocumentationForm();
        when(studentOfferService.submitDocumentationForApi(ID, USERNAME, form)).thenReturn(details);

        assertThat(controller.submitDocumentation(ID, form, authentication)).isSameAs(details);
    }

    @Test
    void enviaORelatorioEmNomeDoAlunoAutenticado() {
        ReportForm form = new ReportForm();
        when(studentOfferService.submitReportForApi(ID, USERNAME, form)).thenReturn(details);

        assertThat(controller.submitReport(ID, form, authentication)).isSameAs(details);
    }

    @Test
    void baixarPlanoRetornaOPdfComONomeDoArquivo() {
        WorkPlan plan = new WorkPlan();
        plan.setFileName("plano.pdf");
        plan.setFileFid("3,01");
        when(studentOfferService.getEnrollment(ID, USERNAME)).thenReturn(enrollment);
        when(studentOfferService.getWorkPlan(enrollment)).thenReturn(plan);
        when(storageService.read("3,01")).thenReturn(CONTENT);

        ResponseEntity<byte[]> response = controller.downloadWorkPlan(ID, authentication);

        assertPdf(response, "plano.pdf");
    }

    @Test
    void baixarPlanoNaoEnviadoRetorna404() {
        when(studentOfferService.getEnrollment(ID, USERNAME)).thenReturn(enrollment);
        when(studentOfferService.getWorkPlan(enrollment)).thenReturn(null);

        assertThat(controller.downloadWorkPlan(ID, authentication).getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        verify(storageService, never()).read(any());
    }

    @Test
    void baixarDocumentacaoSemNomeDeArquivoUsaNomePadrao() {
        Documentation documentation = new Documentation();
        documentation.setFileFid("4,01");
        when(studentOfferService.getEnrollment(ID, USERNAME)).thenReturn(enrollment);
        when(studentOfferService.getDocumentation(enrollment)).thenReturn(documentation);
        when(storageService.read("4,01")).thenReturn(CONTENT);

        ResponseEntity<byte[]> response = controller.downloadDocumentation(ID, authentication);

        assertPdf(response, "arquivo.pdf");
    }

    @Test
    void baixarDocumentacaoNaoEnviadaRetorna404() {
        when(studentOfferService.getEnrollment(ID, USERNAME)).thenReturn(enrollment);
        when(studentOfferService.getDocumentation(enrollment)).thenReturn(null);

        assertThat(controller.downloadDocumentation(ID, authentication).getStatusCode())
                .isEqualTo(HttpStatus.NOT_FOUND);
    }

    @Test
    void baixarRelatorioRetornaOPdf() {
        Report report = new Report();
        report.setFileName("relatorio.pdf");
        report.setFileFid("5,01");
        when(studentOfferService.getEnrollment(ID, USERNAME)).thenReturn(enrollment);
        when(studentOfferService.getReport(enrollment)).thenReturn(report);
        when(storageService.read("5,01")).thenReturn(CONTENT);

        assertPdf(controller.downloadReport(ID, authentication), "relatorio.pdf");
    }

    @Test
    void baixarRelatorioNaoEnviadoRetorna404() {
        when(studentOfferService.getEnrollment(ID, USERNAME)).thenReturn(enrollment);
        when(studentOfferService.getReport(enrollment)).thenReturn(null);

        assertThat(controller.downloadReport(ID, authentication).getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }

    private static void assertPdf(ResponseEntity<byte[]> response, String fileName) {
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getHeaders().getContentType()).isEqualTo(MediaType.APPLICATION_PDF);
        assertThat(response.getHeaders().getFirst(HttpHeaders.CONTENT_DISPOSITION))
                .isEqualTo("inline; filename=\"" + fileName + "\"");
        assertThat(response.getBody()).isEqualTo(CONTENT);
    }
}
