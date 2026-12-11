package br.ufscar.pescd.controller;

import br.ufscar.pescd.dto.OfferForm;
import br.ufscar.pescd.dto.StudentForm;
import br.ufscar.pescd.entity.Offer;
import br.ufscar.pescd.entity.OfferStudent;
import br.ufscar.pescd.entity.StatusChangeLog;
import br.ufscar.pescd.entity.User;
import br.ufscar.pescd.service.SecretaryOfferService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.ui.ExtendedModelMap;
import org.springframework.ui.Model;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.BindingResult;
import org.springframework.web.servlet.mvc.support.RedirectAttributesModelMap;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SecretaryOfferControllerTest {

    private static final Long OFFER_ID = 1L;

    @Mock
    private SecretaryOfferService secretaryOfferService;

    @InjectMocks
    private SecretaryOfferController controller;

    private final Model model = new ExtendedModelMap();
    private final RedirectAttributesModelMap redirect = new RedirectAttributesModelMap();
    private final Authentication authentication =
            new UsernamePasswordAuthenticationToken("secretario", "123456");

    @Test
    void listaOfertas() {
        List<Offer> ofertas = List.of(new Offer());
        when(secretaryOfferService.listOffers()).thenReturn(ofertas);

        String view = controller.listOffers(model);

        assertThat(view).isEqualTo("secretary/offers/list");
        assertThat(model.getAttribute("offers")).isEqualTo(ofertas);
    }

    @Test
    void formularioDeCriacaoTrazFormVazioEProfessores() {
        List<User> professores = List.of(new User());
        when(secretaryOfferService.listProfessors()).thenReturn(professores);

        String view = controller.createForm(model);

        assertThat(view).isEqualTo("secretary/offers/form");
        assertThat(model.getAttribute("offerForm")).isInstanceOf(OfferForm.class);
        assertThat(model.getAttribute("professors")).isEqualTo(professores);
    }

    @Test
    void criarOfertaValidaRedirecionaParaALista() {
        OfferForm form = offerForm(LocalDate.of(2026, 8, 1), LocalDate.of(2026, 12, 15));

        String view = controller.create(form, bindingResult(form), authentication, model, redirect);

        assertThat(view).isEqualTo("redirect:/secretary/offers");
        assertThat(redirect.getFlashAttributes().get("successMessage")).isEqualTo("Oferta criada com sucesso.");
        verify(secretaryOfferService).createOffer(form, "secretario");
    }

    @Test
    void criarOfertaComDataDeFimIgualAoInicioVoltaAoFormularioComErro() {
        LocalDate data = LocalDate.of(2026, 8, 1);
        OfferForm form = offerForm(data, data);
        BindingResult result = bindingResult(form);

        String view = controller.create(form, result, authentication, model, redirect);

        assertThat(view).isEqualTo("secretary/offers/form");
        assertThat(result.getFieldError("endDate").getDefaultMessage())
                .isEqualTo("A data de fim deve ser depois da data de início.");
        verify(secretaryOfferService).listProfessors();
        verify(secretaryOfferService, never()).createOffer(any(), any());
    }

    @Test
    void criarOfertaComOutroErroDeValidacaoVoltaAoFormulario() {
        OfferForm form = offerForm(null, LocalDate.of(2026, 12, 15));
        BindingResult result = bindingResult(form);
        result.rejectValue("startDate", "NotNull", "A data de início é obrigatória.");

        String view = controller.create(form, result, authentication, model, redirect);

        assertThat(view).isEqualTo("secretary/offers/form");
        assertThat(result.getFieldError("endDate")).isNull();
        verify(secretaryOfferService, never()).createOffer(any(), any());
    }

    @Test
    void criarOfertaSemDataDeFimNaoComparaAsDatas() {
        OfferForm form = offerForm(LocalDate.of(2026, 8, 1), null);
        BindingResult result = bindingResult(form);

        controller.create(form, result, authentication, model, redirect);

        assertThat(result.hasErrors()).isFalse();
        verify(secretaryOfferService).createOffer(form, "secretario");
    }

    @Test
    void detalhesDaOfertaTrazemOfertaEAlunos() {
        Offer offer = new Offer();
        List<OfferStudent> alunos = List.of(new OfferStudent());
        when(secretaryOfferService.getOffer(OFFER_ID)).thenReturn(offer);
        when(secretaryOfferService.getOfferStudents(OFFER_ID)).thenReturn(alunos);

        String view = controller.offerDetails(OFFER_ID, model);

        assertThat(view).isEqualTo("secretary/offers/details");
        assertThat(model.getAttribute("offer")).isSameAs(offer);
        assertThat(model.getAttribute("students")).isEqualTo(alunos);
    }

    @Test
    void telaDeAlunosCriaFormularioQuandoNaoExiste() {
        when(secretaryOfferService.getOffer(OFFER_ID)).thenReturn(new Offer());
        when(secretaryOfferService.getOfferStudents(OFFER_ID)).thenReturn(List.of());

        String view = controller.manageStudents(OFFER_ID, model);

        assertThat(view).isEqualTo("secretary/offers/students");
        assertThat(model.getAttribute("studentForm")).isInstanceOf(StudentForm.class);
    }

    @Test
    void telaDeAlunosMantemFormularioQueVeioDoRedirect() {
        StudentForm preenchido = new StudentForm();
        model.addAttribute("studentForm", preenchido);
        when(secretaryOfferService.getOffer(OFFER_ID)).thenReturn(new Offer());
        when(secretaryOfferService.getOfferStudents(OFFER_ID)).thenReturn(List.of());

        controller.manageStudents(OFFER_ID, model);

        assertThat(model.getAttribute("studentForm")).isSameAs(preenchido);
    }

    @Test
    void adicionarAlunoComSucessoMostraMensagem() {
        StudentForm form = new StudentForm();

        String view = controller.addStudent(OFFER_ID, form, bindingResult(form), model, redirect);

        assertThat(view).isEqualTo("redirect:/secretary/offers/1/students");
        assertThat(redirect.getFlashAttributes().get("successMessage")).isEqualTo("Aluno adicionado à oferta.");
        verify(secretaryOfferService).addStudent(OFFER_ID, form);
    }

    @Test
    void adicionarAlunoComErroDeRegraMostraAMensagemDoServico() {
        StudentForm form = new StudentForm();
        doThrow(new IllegalArgumentException("Este aluno já está inscrito nesta oferta."))
                .when(secretaryOfferService).addStudent(OFFER_ID, form);

        String view = controller.addStudent(OFFER_ID, form, bindingResult(form), model, redirect);

        assertThat(view).isEqualTo("redirect:/secretary/offers/1/students");
        assertThat(redirect.getFlashAttributes().get("errorMessage"))
                .isEqualTo("Este aluno já está inscrito nesta oferta.");
    }

    @Test
    void adicionarAlunoComFormularioInvalidoVoltaParaATela() {
        StudentForm form = new StudentForm();
        BindingResult result = bindingResult(form);
        result.rejectValue("email", "Email", "Informe um e-mail válido.");
        Offer offer = new Offer();
        when(secretaryOfferService.getOffer(OFFER_ID)).thenReturn(offer);
        when(secretaryOfferService.getOfferStudents(OFFER_ID)).thenReturn(List.of());

        String view = controller.addStudent(OFFER_ID, form, result, model, redirect);

        assertThat(view).isEqualTo("secretary/offers/students");
        assertThat(model.getAttribute("offer")).isSameAs(offer);
        verify(secretaryOfferService, never()).addStudent(any(), any());
    }

    @Test
    void importarCsvMostraQuantidadeDeAlunosInscritos() {
        MockMultipartFile file = new MockMultipartFile("file", "alunos.csv", "text/csv", new byte[]{1});
        when(secretaryOfferService.importStudentsFromCsv(OFFER_ID, file)).thenReturn(2);

        String view = controller.importStudents(OFFER_ID, file, redirect);

        assertThat(view).isEqualTo("redirect:/secretary/offers/1/students");
        assertThat(redirect.getFlashAttributes().get("successMessage"))
                .isEqualTo("2 aluno(s) adicionado(s) à oferta a partir do CSV.");
    }

    @Test
    void importarCsvInvalidoMostraAMensagemDoServico() {
        MockMultipartFile file = new MockMultipartFile("file", new byte[0]);
        when(secretaryOfferService.importStudentsFromCsv(OFFER_ID, file))
                .thenThrow(new IllegalArgumentException("Selecione um arquivo CSV."));

        controller.importStudents(OFFER_ID, file, redirect);

        assertThat(redirect.getFlashAttributes().get("errorMessage")).isEqualTo("Selecione um arquivo CSV.");
    }

    @Test
    void detalhesDoAlunoTrazemInscricaoELogs() {
        OfferStudent inscricao = new OfferStudent();
        List<StatusChangeLog> logs = List.of(new StatusChangeLog());
        when(secretaryOfferService.getOfferStudent(5L)).thenReturn(inscricao);
        when(secretaryOfferService.getStudentLogs(5L)).thenReturn(logs);

        String view = controller.studentDetails(OFFER_ID, 5L, model);

        assertThat(view).isEqualTo("secretary/offers/student-details");
        assertThat(model.getAttribute("offerStudent")).isSameAs(inscricao);
        assertThat(model.getAttribute("logs")).isEqualTo(logs);
    }

    @Test
    void encerrarOfertaComSucessoMostraMensagem() {
        String view = controller.closeOffer(OFFER_ID, redirect);

        assertThat(view).isEqualTo("redirect:/secretary/offers");
        assertThat(redirect.getFlashAttributes().get("successMessage")).isEqualTo("Oferta encerrada com sucesso.");
        verify(secretaryOfferService).closeOffer(OFFER_ID);
    }

    @Test
    void encerrarOfertaForaDoStatusMostraErro() {
        doThrow(new IllegalArgumentException("A oferta ainda não está aguardando encerramento do secretário."))
                .when(secretaryOfferService).closeOffer(OFFER_ID);

        controller.closeOffer(OFFER_ID, redirect);

        assertThat(redirect.getFlashAttributes().get("errorMessage"))
                .isEqualTo("A oferta ainda não está aguardando encerramento do secretário.");
    }

    private static OfferForm offerForm(LocalDate start, LocalDate end) {
        OfferForm form = new OfferForm();
        form.setSemester("2026/2");
        form.setStartDate(start);
        form.setEndDate(end);
        form.setResponsibleProfessorId(20L);
        return form;
    }

    private static BindingResult bindingResult(Object target) {
        return new BeanPropertyBindingResult(target, "form");
    }
}
