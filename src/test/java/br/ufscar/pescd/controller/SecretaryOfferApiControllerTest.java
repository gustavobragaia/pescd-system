package br.ufscar.pescd.controller;

import br.ufscar.pescd.dto.ImportStudentsResponse;
import br.ufscar.pescd.dto.OfferDetailsResponse;
import br.ufscar.pescd.dto.OfferForm;
import br.ufscar.pescd.dto.OfferStudentDetailsResponse;
import br.ufscar.pescd.dto.OfferSummaryResponse;
import br.ufscar.pescd.dto.SecretaryCloseOfferPreviewResponse;
import br.ufscar.pescd.dto.SecretaryCloseOfferRequest;
import br.ufscar.pescd.dto.StudentForm;
import br.ufscar.pescd.dto.UserSummaryResponse;
import br.ufscar.pescd.service.SecretaryOfferService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SecretaryOfferApiControllerTest {

    private static final Long OFFER_ID = 1L;

    @Mock
    private SecretaryOfferService secretaryOfferService;

    @InjectMocks
    private SecretaryOfferApiController controller;

    private final Authentication authentication =
            new UsernamePasswordAuthenticationToken("secretario", "123456");

    @Test
    void listaOfertas() {
        List<OfferSummaryResponse> ofertas = List.of(mock(OfferSummaryResponse.class));
        when(secretaryOfferService.listOffersForApi()).thenReturn(ofertas);

        assertThat(controller.listOffers()).isEqualTo(ofertas);
    }

    @Test
    void listaProfessores() {
        List<UserSummaryResponse> professores = List.of(new UserSummaryResponse(1L, "André", "a@ufscar.br", "aendo"));
        when(secretaryOfferService.listProfessorsForApi()).thenReturn(professores);

        assertThat(controller.listProfessors()).isEqualTo(professores);
    }

    @Test
    void criaOfertaEmNomeDoUsuarioAutenticado() {
        OfferForm form = new OfferForm();
        OfferSummaryResponse criada = mock(OfferSummaryResponse.class);
        when(secretaryOfferService.createOfferForApi(form, "secretario")).thenReturn(criada);

        assertThat(controller.createOffer(form, authentication)).isSameAs(criada);
    }

    @Test
    void detalhaOferta() {
        OfferDetailsResponse details = mock(OfferDetailsResponse.class);
        when(secretaryOfferService.getOfferDetailsForApi(OFFER_ID)).thenReturn(details);

        assertThat(controller.offerDetails(OFFER_ID)).isSameAs(details);
    }

    @Test
    void adicionaAluno() {
        StudentForm form = new StudentForm();
        OfferDetailsResponse details = mock(OfferDetailsResponse.class);
        when(secretaryOfferService.addStudentForApi(OFFER_ID, form)).thenReturn(details);

        assertThat(controller.addStudent(OFFER_ID, form)).isSameAs(details);
    }

    @Test
    void importaAlunosPorCsv() {
        MockMultipartFile file = new MockMultipartFile("file", new byte[]{1});
        ImportStudentsResponse response = new ImportStudentsResponse(2, mock(OfferDetailsResponse.class));
        when(secretaryOfferService.importStudentsFromCsvForApi(OFFER_ID, file)).thenReturn(response);

        assertThat(controller.importStudents(OFFER_ID, file)).isSameAs(response);
    }

    @Test
    void detalhaAlunoDaOferta() {
        OfferStudentDetailsResponse details = mock(OfferStudentDetailsResponse.class);
        when(secretaryOfferService.getStudentDetailsForApi(OFFER_ID, 5L)).thenReturn(details);

        assertThat(controller.studentDetails(OFFER_ID, 5L)).isSameAs(details);
    }

    @Test
    void mostraPreviaDoEncerramento() {
        SecretaryCloseOfferPreviewResponse preview =
                new SecretaryCloseOfferPreviewResponse(mock(OfferSummaryResponse.class), true, "Instruções");
        when(secretaryOfferService.getCloseOfferPreviewForApi(OFFER_ID)).thenReturn(preview);

        assertThat(controller.closePreview(OFFER_ID)).isSameAs(preview);
    }

    @Test
    void encerraOfertaEmNomeDoUsuarioAutenticado() {
        OfferSummaryResponse encerrada = mock(OfferSummaryResponse.class);
        when(secretaryOfferService.closeOfferForApi(OFFER_ID, "secretario")).thenReturn(encerrada);

        assertThat(controller.closeOffer(OFFER_ID, new SecretaryCloseOfferRequest(true), authentication))
                .isSameAs(encerrada);
    }
}
