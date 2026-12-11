package br.ufscar.pescd.service;

import br.ufscar.pescd.dto.ReportDetailsResponse;
import br.ufscar.pescd.entity.Report;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

// Mud3: os detalhes do relatório levam o parecer e a data da reprovação.
@ExtendWith(MockitoExtension.class)
class OfferApiMapperReprovacaoTest {

    @InjectMocks
    private OfferApiMapper mapper;

    @Test
    void detalhesDoRelatorioReprovadoTrazemOParecerEADataDaReprovacao() {
        LocalDateTime rejectedAt = LocalDateTime.of(2026, 12, 10, 14, 30);
        Report report = new Report();
        report.setSupervisorParecer("Faltou a análise das aulas de novembro.");
        report.setSupervisorRejectedAt(rejectedAt);

        ReportDetailsResponse details = mapper.toReportDetails(report);

        assertThat(details.supervisorParecer()).isEqualTo("Faltou a análise das aulas de novembro.");
        assertThat(details.supervisorRejectedAt()).isEqualTo(rejectedAt);
        assertThat(details.supervisorApprovedAt()).isNull();
    }
}
