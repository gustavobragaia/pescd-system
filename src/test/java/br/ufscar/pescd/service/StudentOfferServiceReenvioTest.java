package br.ufscar.pescd.service;

import br.ufscar.pescd.dto.DocumentationForm;
import br.ufscar.pescd.entity.Documentation;
import br.ufscar.pescd.entity.Offer;
import br.ufscar.pescd.entity.OfferStudent;
import br.ufscar.pescd.entity.User;
import br.ufscar.pescd.enums.OfferStatus;
import br.ufscar.pescd.enums.StudentOfferStatus;
import br.ufscar.pescd.repository.DocumentationRepository;
import br.ufscar.pescd.repository.OfferStudentRepository;
import br.ufscar.pescd.repository.StatusChangeLogRepository;
import br.ufscar.pescd.storage.SeaweedFsStorageService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class StudentOfferServiceReenvioTest {

    @Mock
    private OfferStudentRepository offerStudentRepository;

    @Mock
    private DocumentationRepository documentationRepository;

    @Mock
    private StatusChangeLogRepository statusChangeLogRepository;

    @Mock
    private SeaweedFsStorageService storageService;

    @InjectMocks
    private StudentOfferService service;

    private OfferStudent enrollment;

    @BeforeEach
    void setUp() {
        User aluno = new User();
        aluno.setUsername("jlima");

        Offer offer = new Offer();
        offer.setStatus(OfferStatus.EM_ANDAMENTO);

        enrollment = new OfferStudent();
        enrollment.setStudent(aluno);
        enrollment.setOffer(offer);

        when(offerStudentRepository.findById(50L)).thenReturn(Optional.of(enrollment));
    }

    @Test
    void reenviarDocumentacaoDevolvidaAtualizaADocumentacaoEVoltaParaEnviada() {
        enrollment.setStatus(StudentOfferStatus.DOCUMENTACAO_DEVOLVIDA);
        Documentation devolvida = new Documentation();
        devolvida.setResponsavelParecer("Falta a assinatura da coordenação.");
        when(documentationRepository.findByOfferStudent(enrollment)).thenReturn(Optional.of(devolvida));

        service.submitDocumentation(50L, "jlima", form());

        verify(documentationRepository).save(devolvida);
        assertThat(devolvida.getInstitutionName()).isEqualTo("UFSCar");
        assertThat(devolvida.getResponsavelParecer()).isNull();
        assertThat(enrollment.getStatus()).isEqualTo(StudentOfferStatus.DOCUMENTACAO_ENVIADA);
    }

    @Test
    void enviarDocumentacaoComOutroStatusContinuaBloqueado() {
        enrollment.setStatus(StudentOfferStatus.DOCUMENTACAO_ENVIADA);

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> service.submitDocumentation(50L, "jlima", form()));

        assertThat(ex.getMessage()).isEqualTo("Ação indisponível: o status atual é \"Documentação enviada\".");
    }

    private static DocumentationForm form() {
        DocumentationForm form = new DocumentationForm();
        form.setInstitutionName("UFSCar");
        form.setDisciplineName("Aprendizado de Máquina I");
        form.setDisciplineCourse("Ciência da Computação");
        form.setWorkloadHours(60);
        form.setFile(new MockMultipartFile("file", "documentacao.pdf", "application/pdf", "%PDF-1.4".getBytes()));
        return form;
    }
}
