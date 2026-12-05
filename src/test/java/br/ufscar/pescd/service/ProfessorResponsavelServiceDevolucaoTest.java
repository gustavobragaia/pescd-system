package br.ufscar.pescd.service;

import br.ufscar.pescd.dto.ReturnDocumentationFormDTO;
import br.ufscar.pescd.entity.Documentation;
import br.ufscar.pescd.entity.Offer;
import br.ufscar.pescd.entity.OfferStudent;
import br.ufscar.pescd.entity.StatusChangeLog;
import br.ufscar.pescd.entity.User;
import br.ufscar.pescd.enums.StudentOfferStatus;
import br.ufscar.pescd.repository.DocumentationRepository;
import br.ufscar.pescd.repository.OfferStudentRepository;
import br.ufscar.pescd.repository.StatusChangeLogRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProfessorResponsavelServiceDevolucaoTest {

    private static final Long OFFER_ID = 2L;
    private static final Long STUDENT_ID = 7L;

    @Mock
    private OfferStudentRepository offerStudentRepository;

    @Mock
    private DocumentationRepository documentationRepository;

    @Mock
    private StatusChangeLogRepository statusChangeLogRepository;

    @Mock
    private OfferApiMapper offerApiMapper;

    @InjectMocks
    private ProfessorResponsavelService service;

    private User responsavel;
    private OfferStudent enrollment;
    private Documentation documentation;

    @BeforeEach
    void setUp() {
        responsavel = new User();
        responsavel.setId(4L);

        Offer offer = new Offer();
        offer.setId(OFFER_ID);
        offer.setResponsibleProfessor(responsavel);

        enrollment = new OfferStudent();
        enrollment.setOffer(offer);
        enrollment.setStatus(StudentOfferStatus.DOCUMENTACAO_ENVIADA);

        documentation = new Documentation();
        documentation.setOfferStudent(enrollment);

        when(offerStudentRepository.findByOffer_IdAndStudent_Id(OFFER_ID, STUDENT_ID))
                .thenReturn(Optional.of(enrollment));
    }

    @Test
    void devolverDocumentacaoSalvaOParecerEMudaOStatus() {
        when(documentationRepository.findByOfferStudent(enrollment)).thenReturn(Optional.of(documentation));

        service.returnDocumentation(OFFER_ID, STUDENT_ID, responsavel, form("Falta a assinatura da coordenação."));

        assertThat(documentation.getResponsavelParecer()).isEqualTo("Falta a assinatura da coordenação.");
        assertThat(enrollment.getStatus()).isEqualTo(StudentOfferStatus.DOCUMENTACAO_DEVOLVIDA);
        verify(documentationRepository).save(documentation);
        verify(offerStudentRepository).save(enrollment);
    }

    @Test
    void devolverDocumentacaoRegistraNoLogDeStatus() {
        when(documentationRepository.findByOfferStudent(enrollment)).thenReturn(Optional.of(documentation));

        service.returnDocumentation(OFFER_ID, STUDENT_ID, responsavel, form("Documento ilegível."));

        ArgumentCaptor<StatusChangeLog> captor = ArgumentCaptor.forClass(StatusChangeLog.class);
        verify(statusChangeLogRepository).save(captor.capture());
        assertThat(captor.getValue().getPreviousStatus()).isEqualTo(StudentOfferStatus.DOCUMENTACAO_ENVIADA);
        assertThat(captor.getValue().getNewStatus()).isEqualTo(StudentOfferStatus.DOCUMENTACAO_DEVOLVIDA);
        assertThat(captor.getValue().getDescription()).isEqualTo("Documentação devolvida pelo professor responsável");
    }

    @Test
    void devolverComStatusErradoLancaExcecao() {
        enrollment.setStatus(StudentOfferStatus.CONCLUIDO_RESPONSAVEL);

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> service.returnDocumentation(OFFER_ID, STUDENT_ID, responsavel, form("Parecer")));

        assertThat(ex.getMessage()).isEqualTo("Ação indisponível: o status atual é \"Concluído pelo responsável\".");
        verify(documentationRepository, never()).save(any());
    }

    @Test
    void professorQueNaoEhOResponsavelNaoPodeDevolver() {
        User outroProfessor = new User();
        outroProfessor.setId(99L);

        assertThrows(AccessDeniedException.class,
                () -> service.returnDocumentation(OFFER_ID, STUDENT_ID, outroProfessor, form("Parecer")));

        assertThat(enrollment.getStatus()).isEqualTo(StudentOfferStatus.DOCUMENTACAO_ENVIADA);
    }

    @Test
    void devolverPelaApiRetornaOResumoDoAluno() {
        when(documentationRepository.findByOfferStudent(enrollment)).thenReturn(Optional.of(documentation));

        service.returnDocumentationForApi(OFFER_ID, STUDENT_ID, responsavel, form("Parecer"));

        verify(offerApiMapper).toOfferStudentSummary(enrollment);
    }

    private static ReturnDocumentationFormDTO form(String parecer) {
        ReturnDocumentationFormDTO form = new ReturnDocumentationFormDTO();
        form.setParecer(parecer);
        return form;
    }
}
