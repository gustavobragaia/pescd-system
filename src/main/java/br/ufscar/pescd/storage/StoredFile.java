package br.ufscar.pescd.storage;

/**
 * Arquivo enviado pelo aluno e guardado no SeaweedFS
 * (plano de trabalho, documentação ou relatório final).
 */
public interface StoredFile {

    String getFileName();

    String getFileFid();
}
