package br.ufscar.pescd.storage;

import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;

/**
 * Monta a resposta que abre no navegador um PDF guardado no SeaweedFS.
 * Usada pelos controllers do aluno, que antes repetiam essa lógica.
 */
@Component
public class PdfDownload {

    static final String DEFAULT_FILE_NAME = "arquivo.pdf";

    private final SeaweedFsStorageService storageService;

    public PdfDownload(SeaweedFsStorageService storageService) {
        this.storageService = storageService;
    }

    /** Retorna o PDF para exibição, ou 404 quando o arquivo ainda não foi enviado. */
    public ResponseEntity<byte[]> inline(StoredFile file) {
        if (file == null) {
            return ResponseEntity.notFound().build();
        }
        String fileName = file.getFileName() != null ? file.getFileName() : DEFAULT_FILE_NAME;
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + fileName + "\"")
                .body(storageService.read(file.getFileFid()));
    }
}
