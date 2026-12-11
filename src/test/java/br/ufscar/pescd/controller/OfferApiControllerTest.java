package br.ufscar.pescd.controller;

import br.ufscar.pescd.dto.OfferView;
import br.ufscar.pescd.service.OfferService;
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
class OfferApiControllerTest {

    @Mock
    private OfferService offerService;

    @InjectMocks
    private OfferApiController controller;

    @Test
    void listaAsOfertasPublicas() {
        List<OfferView> ofertas = List.of(new OfferView(
                "Desenvolvimento Web I", "2026/1",
                LocalDate.of(2026, 3, 1), LocalDate.of(2026, 7, 15),
                "André Takeshi Endo", 3L));
        when(offerService.findPublicOffers()).thenReturn(ofertas);

        assertThat(controller.listPublicOffers()).isEqualTo(ofertas);
    }
}
