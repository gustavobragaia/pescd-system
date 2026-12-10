package br.ufscar.pescd.controller;

import br.ufscar.pescd.dto.DocumentationForm;
import br.ufscar.pescd.dto.ReportForm;
import br.ufscar.pescd.dto.WorkPlanForm;
import br.ufscar.pescd.entity.Documentation;
import br.ufscar.pescd.entity.OfferStudent;
import br.ufscar.pescd.entity.Report;
import br.ufscar.pescd.entity.StatusChangeLog;
import br.ufscar.pescd.entity.User;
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
import org.springframework.ui.ExtendedModelMap;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.servlet.mvc.support.RedirectAttributesModelMap;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class StudentOfferControllerTest {

    private static final Long ID = 100L;
    private static final String USERNAME = "jlima";
    private static final byte[] CONTENT = {1, 2, 3};

    @Mock
    private StudentOfferService studentOfferService;

    @Mock
    private SeaweedFsStorageService storageService;

    @Mock
    private BindingResult bindingResult;

    private StudentOfferController controller;

    private final Authentication authentication = new TestingAuthenticationToken(USERNAME, null);
    private final Model model = new ExtendedModelMap();
    private final RedirectAttributesModelMap redirectAttributes = new RedirectAttributesModelMap();
    private final OfferStudent enrollment = new OfferStudent();
    private final WorkPlan workPlan = new WorkPlan();
    private final List<StatusChangeLog> logs = List.of(new StatusChangeLog());
    private final List<User> professors = List.of(new User());

    @BeforeEach
    void setUp() {
        controller = new StudentOfferController(studentOfferService, new PdfDownload(storageService));
        enrollment.setId(ID);
    }

    // AL.01

    @Test
    void listaAsInscricoesDoAluno() {
        when(studentOfferService.findStudentEnrollments(USERNAME)).thenReturn(List.of(enrollment));

        String view = controller.listEnrollments(authentication, model);

        assertThat(view).isEqualTo("aluno/offers/list");
        assertThat(model.getAttribute("enrollments")).isEqualTo(List.of(enrollment));
    }

    @Test
    void detalhesDaInscricaoMostramDocumentosEnviadosEHistorico() {
        Documentation documentation = new Documentation();
        Report report = new Report();
        givenEnrollment();
        when(studentOfferService.getWorkPlan(enrollment)).thenReturn(workPlan);
        when(studentOfferService.getDocumentation(enrollment)).thenReturn(documentation);
        when(studentOfferService.getReport(enrollment)).thenReturn(report);
        when(studentOfferService.getStatusLogs(enrollment)).thenReturn(logs);

        String view = controller.enrollmentDetails(ID, authentication, model);

        assertThat(view).isEqualTo("aluno/offers/details");
        assertThat(model.getAttribute("enrollment")).isSameAs(enrollment);
        assertThat(model.getAttribute("workPlan")).isSameAs(workPlan);
        assertThat(model.getAttribute("documentation")).isSameAs(documentation);
        assertThat(model.getAttribute("report")).isSameAs(report);
        assertThat(model.getAttribute("logs")).isSameAs(logs);
    }

    // AL.02

    @Test
    void formularioDoPlanoTrazOsProfessoresEUmFormularioVazio() {
        givenEnrollment();
        when(studentOfferService.listProfessors()).thenReturn(professors);

        String view = controller.workPlanForm(ID, authentication, model);

        assertThat(view).isEqualTo("aluno/offers/plano");
        assertThat(model.getAttribute("enrollment")).isSameAs(enrollment);
        assertThat(model.getAttribute("professors")).isSameAs(professors);
        assertThat(model.getAttribute("workPlanForm")).isInstanceOf(WorkPlanForm.class);
    }

    @Test
    void formularioDoPlanoMantemOFormularioJaPreenchido() {
        WorkPlanForm filled = new WorkPlanForm();
        model.addAttribute("workPlanForm", filled);
        givenEnrollment();
        when(studentOfferService.listProfessors()).thenReturn(professors);

        controller.workPlanForm(ID, authentication, model);

        assertThat(model.getAttribute("workPlanForm")).isSameAs(filled);
    }

    @Test
    void enviarPlanoValidoRedirecionaParaOsDetalhesComMensagem() {
        WorkPlanForm form = new WorkPlanForm();
        when(bindingResult.hasErrors()).thenReturn(false);

        String view = controller.submitWorkPlan(ID, form, bindingResult, authentication, model, redirectAttributes);

        assertThat(view).isEqualTo("redirect:/aluno/ofertas/" + ID);
        verify(studentOfferService).submitWorkPlan(ID, USERNAME, form);
        assertThat(redirectAttributes.getFlashAttributes().get("successMessage"))
                .isEqualTo("Plano de trabalho enviado com sucesso.");
    }

    @Test
    void enviarPlanoComErroDeValidacaoVoltaParaOFormularioSemChamarOServico() {
        when(bindingResult.hasErrors()).thenReturn(true);
        givenEnrollment();
        when(studentOfferService.listProfessors()).thenReturn(professors);

        String view = controller.submitWorkPlan(ID, new WorkPlanForm(), bindingResult, authentication, model,
                redirectAttributes);

        assertThat(view).isEqualTo("aluno/offers/plano");
        assertThat(model.getAttribute("professors")).isSameAs(professors);
        verify(studentOfferService, never()).submitWorkPlan(any(), any(), any());
    }

    @Test
    void enviarPlanoRecusadoPeloServicoMostraAMensagemDeErro() {
        WorkPlanForm form = new WorkPlanForm();
        when(bindingResult.hasErrors()).thenReturn(false);
        doThrow(new IllegalArgumentException("O arquivo deve estar no formato PDF."))
                .when(studentOfferService).submitWorkPlan(ID, USERNAME, form);
        givenEnrollment();
        when(studentOfferService.listProfessors()).thenReturn(professors);

        String view = controller.submitWorkPlan(ID, form, bindingResult, authentication, model, redirectAttributes);

        assertThat(view).isEqualTo("aluno/offers/plano");
        assertThat(model.getAttribute("errorMessage")).isEqualTo("O arquivo deve estar no formato PDF.");
        assertThat(model.getAttribute("enrollment")).isSameAs(enrollment);
    }

    // AL.03

    @Test
    void formularioDaDocumentacaoTrazUmFormularioVazio() {
        givenEnrollment();

        String view = controller.documentationForm(ID, authentication, model);

        assertThat(view).isEqualTo("aluno/offers/documentacao");
        assertThat(model.getAttribute("enrollment")).isSameAs(enrollment);
        assertThat(model.getAttribute("documentationForm")).isInstanceOf(DocumentationForm.class);
    }

    @Test
    void formularioDaDocumentacaoMantemOFormularioJaPreenchido() {
        DocumentationForm filled = new DocumentationForm();
        model.addAttribute("documentationForm", filled);
        givenEnrollment();

        controller.documentationForm(ID, authentication, model);

        assertThat(model.getAttribute("documentationForm")).isSameAs(filled);
    }

    @Test
    void enviarDocumentacaoValidaRedirecionaParaOsDetalhesComMensagem() {
        DocumentationForm form = new DocumentationForm();
        when(bindingResult.hasErrors()).thenReturn(false);

        String view = controller.submitDocumentation(ID, form, bindingResult, authentication, model,
                redirectAttributes);

        assertThat(view).isEqualTo("redirect:/aluno/ofertas/" + ID);
        verify(studentOfferService).submitDocumentation(ID, USERNAME, form);
        assertThat(redirectAttributes.getFlashAttributes().get("successMessage"))
                .isEqualTo("Documentação enviada com sucesso.");
    }

    @Test
    void enviarDocumentacaoComErroDeValidacaoVoltaParaOFormularioSemChamarOServico() {
        when(bindingResult.hasErrors()).thenReturn(true);
        givenEnrollment();

        String view = controller.submitDocumentation(ID, new DocumentationForm(), bindingResult, authentication,
                model, redirectAttributes);

        assertThat(view).isEqualTo("aluno/offers/documentacao");
        assertThat(model.getAttribute("enrollment")).isSameAs(enrollment);
        verify(studentOfferService, never()).submitDocumentation(any(), any(), any());
    }

    @Test
    void enviarDocumentacaoRecusadaPeloServicoMostraAMensagemDeErro() {
        DocumentationForm form = new DocumentationForm();
        when(bindingResult.hasErrors()).thenReturn(false);
        doThrow(new IllegalArgumentException("O arquivo deve ter no máximo 5 MB."))
                .when(studentOfferService).submitDocumentation(ID, USERNAME, form);
        givenEnrollment();

        String view = controller.submitDocumentation(ID, form, bindingResult, authentication, model,
                redirectAttributes);

        assertThat(view).isEqualTo("aluno/offers/documentacao");
        assertThat(model.getAttribute("errorMessage")).isEqualTo("O arquivo deve ter no máximo 5 MB.");
    }

    // AL.04

    @Test
    void formularioDoRelatorioTrazOPlanoOHistoricoEUmFormularioVazio() {
        givenEnrollment();
        when(studentOfferService.getWorkPlan(enrollment)).thenReturn(workPlan);
        when(studentOfferService.getStatusLogs(enrollment)).thenReturn(logs);

        String view = controller.reportForm(ID, authentication, model);

        assertThat(view).isEqualTo("aluno/offers/relatorio");
        assertThat(model.getAttribute("workPlan")).isSameAs(workPlan);
        assertThat(model.getAttribute("logs")).isSameAs(logs);
        assertThat(model.getAttribute("reportForm")).isInstanceOf(ReportForm.class);
    }

    @Test
    void formularioDoRelatorioMantemOFormularioJaPreenchido() {
        ReportForm filled = new ReportForm();
        model.addAttribute("reportForm", filled);
        givenEnrollment();

        controller.reportForm(ID, authentication, model);

        assertThat(model.getAttribute("reportForm")).isSameAs(filled);
    }

    @Test
    void enviarRelatorioValidoRedirecionaParaOsDetalhesComMensagem() {
        ReportForm form = new ReportForm();
        when(bindingResult.hasErrors()).thenReturn(false);

        String view = controller.submitReport(ID, form, bindingResult, authentication, model, redirectAttributes);

        assertThat(view).isEqualTo("redirect:/aluno/ofertas/" + ID);
        verify(studentOfferService).submitReport(ID, USERNAME, form);
        assertThat(redirectAttributes.getFlashAttributes().get("successMessage"))
                .isEqualTo("Relatório final enviado com sucesso.");
    }

    @Test
    void enviarRelatorioComErroDeValidacaoVoltaParaOFormularioSemChamarOServico() {
        when(bindingResult.hasErrors()).thenReturn(true);
        givenEnrollment();
        when(studentOfferService.getWorkPlan(enrollment)).thenReturn(workPlan);
        when(studentOfferService.getStatusLogs(enrollment)).thenReturn(logs);

        String view = controller.submitReport(ID, new ReportForm(), bindingResult, authentication, model,
                redirectAttributes);

        assertThat(view).isEqualTo("aluno/offers/relatorio");
        assertThat(model.getAttribute("workPlan")).isSameAs(workPlan);
        verify(studentOfferService, never()).submitReport(any(), any(), any());
    }

    @Test
    void enviarRelatorioRecusadoPeloServicoMostraAMensagemDeErro() {
        ReportForm form = new ReportForm();
        when(bindingResult.hasErrors()).thenReturn(false);
        doThrow(new IllegalArgumentException("Esta ação só é permitida em ofertas em andamento."))
                .when(studentOfferService).submitReport(ID, USERNAME, form);
        givenEnrollment();

        String view = controller.submitReport(ID, form, bindingResult, authentication, model, redirectAttributes);

        assertThat(view).isEqualTo("aluno/offers/relatorio");
        assertThat(model.getAttribute("errorMessage"))
                .isEqualTo("Esta ação só é permitida em ofertas em andamento.");
    }

    // Download dos arquivos

    @Test
    void baixarPlanoRetornaOPdf() {
        workPlan.setFileName("plano.pdf");
        workPlan.setFileFid("3,01");
        givenEnrollment();
        when(studentOfferService.getWorkPlan(enrollment)).thenReturn(workPlan);
        when(storageService.read("3,01")).thenReturn(CONTENT);

        assertPdf(controller.downloadWorkPlan(ID, authentication), "plano.pdf");
    }

    @Test
    void baixarPlanoNaoEnviadoRetorna404() {
        givenEnrollment();
        when(studentOfferService.getWorkPlan(enrollment)).thenReturn(null);

        assertThat(controller.downloadWorkPlan(ID, authentication).getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }

    @Test
    void baixarDocumentacaoSemNomeDeArquivoUsaNomePadrao() {
        Documentation documentation = new Documentation();
        documentation.setFileFid("4,01");
        givenEnrollment();
        when(studentOfferService.getDocumentation(enrollment)).thenReturn(documentation);
        when(storageService.read("4,01")).thenReturn(CONTENT);

        assertPdf(controller.downloadDocumentation(ID, authentication), "arquivo.pdf");
    }

    @Test
    void baixarDocumentacaoNaoEnviadaRetorna404() {
        givenEnrollment();
        when(studentOfferService.getDocumentation(enrollment)).thenReturn(null);

        assertThat(controller.downloadDocumentation(ID, authentication).getStatusCode())
                .isEqualTo(HttpStatus.NOT_FOUND);
    }

    @Test
    void baixarRelatorioRetornaOPdf() {
        Report report = new Report();
        report.setFileName("relatorio.pdf");
        report.setFileFid("5,01");
        givenEnrollment();
        when(studentOfferService.getReport(enrollment)).thenReturn(report);
        when(storageService.read("5,01")).thenReturn(CONTENT);

        assertPdf(controller.downloadReport(ID, authentication), "relatorio.pdf");
    }

    @Test
    void baixarRelatorioNaoEnviadoRetorna404() {
        givenEnrollment();
        when(studentOfferService.getReport(enrollment)).thenReturn(null);

        assertThat(controller.downloadReport(ID, authentication).getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }

    private void givenEnrollment() {
        when(studentOfferService.getEnrollment(ID, USERNAME)).thenReturn(enrollment);
    }

    private static void assertPdf(ResponseEntity<byte[]> response, String fileName) {
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getHeaders().getContentType()).isEqualTo(MediaType.APPLICATION_PDF);
        assertThat(response.getHeaders().getFirst(HttpHeaders.CONTENT_DISPOSITION))
                .isEqualTo("inline; filename=\"" + fileName + "\"");
        assertThat(response.getBody()).isEqualTo(CONTENT);
    }
}
