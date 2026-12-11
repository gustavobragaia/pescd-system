package br.ufscar.pescd.service;

import br.ufscar.pescd.dto.DocumentationDetailsResponse;
import br.ufscar.pescd.dto.OfferStudentSummaryResponse;
import br.ufscar.pescd.dto.OfferSummaryResponse;
import br.ufscar.pescd.dto.ReportDetailsResponse;
import br.ufscar.pescd.dto.ResponsibleCloseOfferSummaryResponse;
import br.ufscar.pescd.dto.StatusLogResponse;
import br.ufscar.pescd.dto.UserSummaryResponse;
import br.ufscar.pescd.dto.WorkPlanDetailsResponse;
import br.ufscar.pescd.entity.Documentation;
import br.ufscar.pescd.entity.Offer;
import br.ufscar.pescd.entity.OfferStudent;
import br.ufscar.pescd.entity.Report;
import br.ufscar.pescd.entity.StatusChangeLog;
import br.ufscar.pescd.entity.User;
import br.ufscar.pescd.entity.WorkPlan;
import br.ufscar.pescd.enums.GradeOption;
import br.ufscar.pescd.enums.OfferStatus;
import br.ufscar.pescd.enums.StudentOfferStatus;
import br.ufscar.pescd.repository.DocumentationRepository;
import br.ufscar.pescd.repository.OfferStudentRepository;
import br.ufscar.pescd.repository.ReportRepository;
import br.ufscar.pescd.repository.StatusChangeLogRepository;
import br.ufscar.pescd.repository.WorkPlanRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OfferApiMapperTest {

    @Mock
    private OfferStudentRepository offerStudentRepository;
    @Mock
    private WorkPlanRepository workPlanRepository;
    @Mock
    private DocumentationRepository documentationRepository;
    @Mock
    private ReportRepository reportRepository;
    @Mock
    private StatusChangeLogRepository statusChangeLogRepository;

    private OfferApiMapper mapper;

    @BeforeEach
    void setUp() {
        mapper = new OfferApiMapper(
                offerStudentRepository,
                workPlanRepository,
                documentationRepository,
                reportRepository,
                statusChangeLogRepository
        );
    }

    @Test
    void toUserSummaryRetornaNullParaUsuarioNulo() {
        assertThat(mapper.toUserSummary(null)).isNull();
    }

    @Test
    void toUserSummaryMapeiaDadosPublicosDoUsuario() {
        User user = user(10L, "Lucas Ferreira", "lucas@ufscar.br", "lferreira");

        UserSummaryResponse response = mapper.toUserSummary(user);

        assertThat(response.id()).isEqualTo(10L);
        assertThat(response.fullName()).isEqualTo("Lucas Ferreira");
        assertThat(response.email()).isEqualTo("lucas@ufscar.br");
        assertThat(response.username()).isEqualTo("lferreira");
    }

    @Test
    void toOfferSummaryMapeiaOfertaEContaInscritos() {
        Offer offer = offer(3L, "Processamento Digital de Imagens");
        when(offerStudentRepository.countByOffer(offer)).thenReturn(4L);

        OfferSummaryResponse response = mapper.toOfferSummary(offer);

        assertThat(response.id()).isEqualTo(3L);
        assertThat(response.name()).isEqualTo("Processamento Digital de Imagens");
        assertThat(response.status()).isEqualTo(OfferStatus.EM_ANDAMENTO);
        assertThat(response.statusLabel()).isEqualTo("Em andamento");
        assertThat(response.responsibleProfessor().fullName()).isEqualTo("Professor Responsável");
        assertThat(response.enrolledStudents()).isEqualTo(4L);
    }

    @Test
    void toOfferSummaryMarcaOfertaVencidaQuandoDataDeFimJaPassou() {
        Offer offer = offer(3L, "Oferta vencida");
        offer.setEndDate(LocalDate.now().minusDays(1));
        when(offerStudentRepository.countByOffer(offer)).thenReturn(0L);

        OfferSummaryResponse response = mapper.toOfferSummary(offer);

        assertThat(response.status()).isEqualTo(OfferStatus.EM_ATRASO);
        assertThat(response.statusLabel()).isEqualTo("Em atraso");
    }

    @Test
    void toOfferSummaryPreservaOfertaConcluidaDepoisDaDataDeFim() {
        Offer offer = offer(3L, "Oferta concluída");
        offer.setEndDate(LocalDate.now().minusDays(1));
        offer.setStatus(OfferStatus.CONCLUIDA);
        when(offerStudentRepository.countByOffer(offer)).thenReturn(0L);

        OfferSummaryResponse response = mapper.toOfferSummary(offer);

        assertThat(response.status()).isEqualTo(OfferStatus.CONCLUIDA);
        assertThat(response.statusLabel()).isEqualTo("Concluída");
    }

    @Test
    void toOfferStudentSummaryPriorizaReportComoConclusaoFinal() {
        OfferStudent enrollment = enrollment();
        Report report = new Report();
        report.setResponsavelFrequencia(95);
        report.setResponsavelNota(GradeOption.A);
        report.setResponsavelApprovedAt(LocalDateTime.of(2026, 12, 9, 14, 30));

        WorkPlan plan = new WorkPlan();
        when(workPlanRepository.findByOfferStudent(enrollment)).thenReturn(Optional.of(plan));
        when(documentationRepository.findByOfferStudent(enrollment)).thenReturn(Optional.of(new Documentation()));
        when(reportRepository.findByOfferStudent(enrollment)).thenReturn(Optional.of(report));

        OfferStudentSummaryResponse response = mapper.toOfferStudentSummary(enrollment);

        assertThat(response.enrollmentId()).isEqualTo(20L);
        assertThat(response.status()).isEqualTo(StudentOfferStatus.CONCLUIDO_RESPONSAVEL);
        assertThat(response.statusLabel()).isEqualTo("Concluído pelo responsável");
        assertThat(response.hasWorkPlan()).isTrue();
        assertThat(response.hasDocumentation()).isTrue();
        assertThat(response.hasReport()).isTrue();
        assertThat(response.completionSource()).isEqualTo("REPORT");
        assertThat(response.finalFrequency()).isEqualTo(95);
        assertThat(response.finalGrade()).isEqualTo(GradeOption.A);
        assertThat(response.finalGradeLabel()).isEqualTo("A — Excelente");
    }

    @Test
    void toOfferStudentSummaryUsaDocumentacaoQuandoNaoHaReport() {
        OfferStudent enrollment = enrollment();
        Documentation documentation = new Documentation();
        documentation.setResponsavelFrequencia(88);
        documentation.setResponsavelNota(GradeOption.B);
        documentation.setResponsavelApprovedAt(LocalDateTime.of(2026, 12, 9, 15, 0));

        when(workPlanRepository.findByOfferStudent(enrollment)).thenReturn(Optional.empty());
        when(documentationRepository.findByOfferStudent(enrollment)).thenReturn(Optional.of(documentation));
        when(reportRepository.findByOfferStudent(enrollment)).thenReturn(Optional.empty());

        OfferStudentSummaryResponse response = mapper.toOfferStudentSummary(enrollment);

        assertThat(response.hasWorkPlan()).isFalse();
        assertThat(response.hasDocumentation()).isTrue();
        assertThat(response.hasReport()).isFalse();
        assertThat(response.completionSource()).isEqualTo("DOCUMENTATION");
        assertThat(response.finalFrequency()).isEqualTo(88);
        assertThat(response.finalGrade()).isEqualTo(GradeOption.B);
    }

    @Test
    void toResponsibleCloseSummaryCalculaMediaNotasEFonteDeConclusao() {
        Offer offer = offer(3L, "Processamento Digital de Imagens");
        OfferStudent enrollment1 = enrollment();
        OfferStudent enrollment2 = enrollment();
        enrollment2.setId(21L);

        Report report = new Report();
        report.setResponsavelFrequencia(100);
        report.setResponsavelNota(GradeOption.A);
        report.setResponsavelApprovedAt(LocalDateTime.now());

        Documentation documentation = new Documentation();
        documentation.setResponsavelFrequencia(80);
        documentation.setResponsavelNota(GradeOption.B);
        documentation.setResponsavelApprovedAt(LocalDateTime.now());

        when(workPlanRepository.findByOfferStudent(enrollment1)).thenReturn(Optional.empty());
        when(workPlanRepository.findByOfferStudent(enrollment2)).thenReturn(Optional.empty());
        when(documentationRepository.findByOfferStudent(enrollment1)).thenReturn(Optional.empty());
        when(documentationRepository.findByOfferStudent(enrollment2)).thenReturn(Optional.of(documentation));
        when(reportRepository.findByOfferStudent(enrollment1)).thenReturn(Optional.of(report));
        when(reportRepository.findByOfferStudent(enrollment2)).thenReturn(Optional.empty());
        when(offerStudentRepository.countByOffer(offer)).thenReturn(2L);

        ResponsibleCloseOfferSummaryResponse response =
                mapper.toResponsibleCloseSummary(offer, List.of(enrollment1, enrollment2), true);

        assertThat(response.averageFrequency()).isEqualByComparingTo("90.00");
        assertThat(response.reportCompletions()).isEqualTo(1L);
        assertThat(response.documentationCompletions()).isEqualTo(1L);
        assertThat(response.gradeDistribution()).containsEntry("A", 1L);
        assertThat(response.gradeDistribution()).containsEntry("B", 1L);
        assertThat(response.canClose()).isTrue();
    }

    @Test
    void toResponsibleCloseSummarySemNotasDeixaMediaENotasNulas() {
        Offer offer = offer(3L, "Processamento Digital de Imagens");
        OfferStudent enrollment = enrollment();

        when(workPlanRepository.findByOfferStudent(enrollment)).thenReturn(Optional.empty());
        when(documentationRepository.findByOfferStudent(enrollment)).thenReturn(Optional.empty());
        when(reportRepository.findByOfferStudent(enrollment)).thenReturn(Optional.empty());
        when(offerStudentRepository.countByOffer(offer)).thenReturn(1L);

        ResponsibleCloseOfferSummaryResponse response =
                mapper.toResponsibleCloseSummary(offer, List.of(enrollment), false);

        assertThat(response.averageFrequency()).isNull();
        assertThat(response.gradeDistribution()).isEmpty();
        assertThat(response.reportCompletions()).isZero();
        assertThat(response.documentationCompletions()).isZero();
        assertThat(response.canClose()).isFalse();
    }

    @Test
    void toStatusLogIncluiLabelsDeStatusAnteriorENovo() {
        StatusChangeLog log = new StatusChangeLog();
        log.setId(1L);
        log.setPreviousStatus(StudentOfferStatus.PLANO_ENVIADO);
        log.setNewStatus(StudentOfferStatus.PLANO_APROVADO);
        log.setDescription("Plano aprovado");
        log.setChangedAt(LocalDateTime.of(2026, 12, 9, 16, 0));

        StatusLogResponse response = mapper.toStatusLog(log);

        assertThat(response.previousStatusLabel()).isEqualTo("Plano enviado");
        assertThat(response.newStatusLabel()).isEqualTo("Plano aprovado");
        assertThat(response.description()).isEqualTo("Plano aprovado");
    }

    @Test
    void toStatusLogComStatusAnteriorNuloNaoCriaLabelAnterior() {
        StatusChangeLog log = new StatusChangeLog();
        log.setPreviousStatus(null);
        log.setNewStatus(StudentOfferStatus.NAO_ENVIADO);

        StatusLogResponse response = mapper.toStatusLog(log);

        assertThat(response.previousStatus()).isNull();
        assertThat(response.previousStatusLabel()).isNull();
        assertThat(response.newStatusLabel()).isEqualTo("Não enviado");
    }

    @Test
    void toWorkPlanDetailsMapeiaDadosDoPlano() {
        WorkPlan plan = new WorkPlan();
        plan.setId(1L);
        plan.setDisciplineCode("1000123");
        plan.setDisciplineName("Estruturas de Dados");
        plan.setDisciplineCourse("BCC");
        plan.setFileName("plano.pdf");
        plan.setContentType("application/pdf");

        WorkPlanDetailsResponse response = mapper.toWorkPlanDetails(plan);

        assertThat(response.disciplineCode()).isEqualTo("1000123");
        assertThat(response.disciplineName()).isEqualTo("Estruturas de Dados");
        assertThat(response.fileName()).isEqualTo("plano.pdf");
    }

    @Test
    void toReportDetailsIncluiNotasDoSupervisorEDoResponsavel() {
        Report report = new Report();
        report.setId(2L);
        report.setFrequency(85);
        report.setSupervisorFrequencia(90);
        report.setSupervisorNotaSugestao(GradeOption.B);
        report.setResponsavelFrequencia(95);
        report.setResponsavelNota(GradeOption.A);

        ReportDetailsResponse response = mapper.toReportDetails(report);

        assertThat(response.frequency()).isEqualTo(85);
        assertThat(response.supervisorFrequencia()).isEqualTo(90);
        assertThat(response.supervisorNotaSugestaoLabel()).isEqualTo("B — Bom");
        assertThat(response.responsavelFrequencia()).isEqualTo(95);
        assertThat(response.responsavelNotaLabel()).isEqualTo("A — Excelente");
    }

    @Test
    void toDocumentationDetailsIncluiNotaResponsavel() {
        Documentation documentation = new Documentation();
        documentation.setId(3L);
        documentation.setInstitutionName("UFSCar");
        documentation.setWorkloadHours(60);
        documentation.setResponsavelFrequencia(92);
        documentation.setResponsavelNota(GradeOption.B);

        DocumentationDetailsResponse response = mapper.toDocumentationDetails(documentation);

        assertThat(response.institutionName()).isEqualTo("UFSCar");
        assertThat(response.workloadHours()).isEqualTo(60);
        assertThat(response.responsavelFrequencia()).isEqualTo(92);
        assertThat(response.responsavelNotaLabel()).isEqualTo("B — Bom");
    }

    private static Offer offer(Long id, String name) {
        Offer offer = new Offer();
        offer.setId(id);
        offer.setName(name);
        offer.setSemester("2026/1");
        offer.setStartDate(LocalDate.of(2026, 3, 3));
        offer.setEndDate(LocalDate.of(2099, 7, 10));
        offer.setStatus(OfferStatus.EM_ANDAMENTO);
        offer.setResponsibleProfessor(user(30L, "Professor Responsável", "responsavel@ufscar.br", "responsavel"));
        return offer;
    }

    private static OfferStudent enrollment() {
        OfferStudent enrollment = new OfferStudent();
        enrollment.setId(20L);
        enrollment.setOffer(offer(3L, "Processamento Digital de Imagens"));
        enrollment.setStudent(user(10L, "Lucas Ferreira", "lucas@ufscar.br", "lferreira"));
        enrollment.setSupervisor(user(11L, "Alexandre Levada", "levada@ufscar.br", "alevada"));
        enrollment.setStatus(StudentOfferStatus.CONCLUIDO_RESPONSAVEL);
        enrollment.setCreatedAt(LocalDateTime.of(2026, 3, 5, 10, 0));
        return enrollment;
    }

    private static User user(Long id, String fullName, String email, String username) {
        User user = new User();
        user.setId(id);
        user.setFullName(fullName);
        user.setEmail(email);
        user.setUsername(username);
        user.setRole(br.ufscar.pescd.enums.UserRole.PROFESSOR);
        user.setEnabled(true);
        return user;
    }
}
