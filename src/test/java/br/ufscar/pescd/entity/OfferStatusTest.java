package br.ufscar.pescd.entity;

import br.ufscar.pescd.enums.OfferStatus;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

class OfferStatusTest {

    @Test
    void retornaEmAtrasoQuandoDataAtualPassouDaDataDeFim() {
        Offer offer = offer(OfferStatus.EM_ANDAMENTO, LocalDate.of(2024, 12, 31));

        OfferStatus status = offer.getEffectiveStatus(LocalDate.of(2026, 12, 10));

        assertThat(status).isEqualTo(OfferStatus.EM_ATRASO);
    }

    @Test
    void permaneceEmAndamentoNaDataDeFim() {
        Offer offer = offer(OfferStatus.EM_ANDAMENTO, LocalDate.of(2026, 12, 10));

        OfferStatus status = offer.getEffectiveStatus(LocalDate.of(2026, 12, 10));

        assertThat(status).isEqualTo(OfferStatus.EM_ANDAMENTO);
    }

    @Test
    void preservaOfertaConcluidaMesmoDepoisDaDataDeFim() {
        Offer offer = offer(OfferStatus.CONCLUIDA, LocalDate.of(2024, 12, 31));

        OfferStatus status = offer.getEffectiveStatus(LocalDate.of(2026, 12, 10));

        assertThat(status).isEqualTo(OfferStatus.CONCLUIDA);
    }

    @Test
    void preservaOfertaAguardandoEncerramentoMesmoDepoisDaDataDeFim() {
        Offer offer = offer(OfferStatus.AGUARDANDO_ENCERRAMENTO_SECRETARIO,
                LocalDate.of(2024, 12, 31));

        OfferStatus status = offer.getEffectiveStatus(LocalDate.of(2026, 12, 10));

        assertThat(status).isEqualTo(OfferStatus.AGUARDANDO_ENCERRAMENTO_SECRETARIO);
    }

    private Offer offer(OfferStatus status, LocalDate endDate) {
        Offer offer = new Offer();
        offer.setStatus(status);
        offer.setEndDate(endDate);
        return offer;
    }
}
