package br.ufscar.pescd.storage;

import br.ufscar.pescd.entity.Documentation;
import br.ufscar.pescd.entity.Report;
import br.ufscar.pescd.entity.WorkPlan;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PdfDownloadTest {

    private static final byte[] CONTENT = {1, 2, 3};

    @Mock
    private SeaweedFsStorageService storageService;

    @InjectMocks
    private PdfDownload pdfDownload;

    @Test
    void retornaOPdfParaAbrirNoNavegador() {
        WorkPlan workPlan = new WorkPlan();
        workPlan.setFileName("plano.pdf");
        workPlan.setFileFid("3,01");
        when(storageService.read("3,01")).thenReturn(CONTENT);

        ResponseEntity<byte[]> response = pdfDownload.inline(workPlan);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getHeaders().getContentType()).isEqualTo(MediaType.APPLICATION_PDF);
        assertThat(response.getHeaders().getFirst(HttpHeaders.CONTENT_DISPOSITION))
                .isEqualTo("inline; filename=\"plano.pdf\"");
        assertThat(response.getBody()).isEqualTo(CONTENT);
    }

    @Test
    void funcionaParaQualquerArquivoGuardado() {
        Report report = new Report();
        report.setFileName("relatorio.pdf");
        report.setFileFid("5,01");
        when(storageService.read("5,01")).thenReturn(CONTENT);

        ResponseEntity<byte[]> response = pdfDownload.inline(report);

        assertThat(response.getHeaders().getFirst(HttpHeaders.CONTENT_DISPOSITION))
                .isEqualTo("inline; filename=\"relatorio.pdf\"");
        assertThat(response.getBody()).isEqualTo(CONTENT);
    }

    @Test
    void semNomeDeArquivoUsaONomePadrao() {
        Documentation documentation = new Documentation();
        documentation.setFileFid("4,01");
        when(storageService.read("4,01")).thenReturn(CONTENT);

        ResponseEntity<byte[]> response = pdfDownload.inline(documentation);

        assertThat(response.getHeaders().getFirst(HttpHeaders.CONTENT_DISPOSITION))
                .isEqualTo("inline; filename=\"" + PdfDownload.DEFAULT_FILE_NAME + "\"");
    }

    @Test
    void arquivoNaoEnviadoRetorna404SemLerOStorage() {
        ResponseEntity<byte[]> response = pdfDownload.inline(null);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        verify(storageService, never()).read(any());
    }
}
