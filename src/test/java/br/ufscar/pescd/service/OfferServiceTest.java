package br.ufscar.pescd.service;

import br.ufscar.pescd.dto.OfferView;
import br.ufscar.pescd.entity.Offer;
import br.ufscar.pescd.entity.User;
import br.ufscar.pescd.repository.OfferRepository;
import br.ufscar.pescd.repository.OfferStudentRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OfferServiceTest {

    @Mock
    private OfferRepository offerRepository;

    @Mock
    private OfferStudentRepository offerStudentRepository;

    @InjectMocks
    private OfferService service;

    // V.01

    @Test
    void ofertaPublicaTrazTodasAsInformacoesExigidas() {
        User professor = new User();
        professor.setFullName("André Takeshi Endo");
        Offer offer = offer("Desenvolvimento Web I", "2026/1", professor);
        when(offerRepository.findAllByOrderBySemesterDesc()).thenReturn(List.of(offer));
        when(offerStudentRepository.countByOffer(offer)).thenReturn(3L);

        List<OfferView> ofertas = service.findPublicOffers();

        assertThat(ofertas).containsExactly(new OfferView(
                "Desenvolvimento Web I",
                "2026/1",
                LocalDate.of(2026, 3, 1),
                LocalDate.of(2026, 7, 15),
                "André Takeshi Endo",
                3L
        ));
    }

    @Test
    void ofertaSemProfessorResponsavelMostraNaoDefinido() {
        Offer offer = offer("Oferta PESCD 2026/1", "2026/1", null);
        when(offerRepository.findAllByOrderBySemesterDesc()).thenReturn(List.of(offer));

        List<OfferView> ofertas = service.findPublicOffers();

        assertThat(ofertas.get(0).responsibleProfessor()).isEqualTo("Não definido");
        assertThat(ofertas.get(0).enrolledStudents()).isZero();
    }

    @Test
    void ofertasPublicasMantemAOrdemDecrescenteDeSemestreDoRepositorio() {
        Offer recente = offer("B", "2026/1", null);
        Offer antiga = offer("A", "2025/2", null);
        when(offerRepository.findAllByOrderBySemesterDesc()).thenReturn(List.of(recente, antiga));

        assertThat(service.findPublicOffers())
                .extracting(OfferView::semester)
                .containsExactly("2026/1", "2025/2");
    }

    @Test
    void semOfertasRetornaListaVazia() {
        when(offerRepository.findAllByOrderBySemesterDesc()).thenReturn(List.of());

        assertThat(service.findPublicOffers()).isEmpty();
    }

    private static Offer offer(String name, String semester, User professor) {
        Offer offer = new Offer();
        offer.setName(name);
        offer.setSemester(semester);
        offer.setStartDate(LocalDate.of(2026, 3, 1));
        offer.setEndDate(LocalDate.of(2026, 7, 15));
        offer.setResponsibleProfessor(professor);
        return offer;
    }
}
