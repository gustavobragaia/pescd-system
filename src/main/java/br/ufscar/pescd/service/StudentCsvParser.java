package br.ufscar.pescd.service;

import org.springframework.web.multipart.MultipartFile;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/**
 * S.02 RN-3 - leitura do CSV de alunos no formato RA,NOME_COMPLETO,EMAIL,
 * com uma linha de cabeçalho.
 */
class StudentCsvParser {

    record StudentCsvRow(String ra, String fullName, String email) {
    }

    List<StudentCsvRow> parse(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("Selecione um arquivo CSV.");
        }

        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(file.getInputStream(), StandardCharsets.UTF_8))) {

            String line = reader.readLine();
            if (line == null) {
                throw new IllegalArgumentException("O arquivo CSV está vazio.");
            }

            List<StudentCsvRow> rows = new ArrayList<>();
            int lineNumber = 1;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                if (!line.isBlank()) {
                    rows.add(parseLine(line, lineNumber));
                }
            }
            return rows;
        } catch (IOException ex) {
            throw new IllegalArgumentException("Não foi possível ler o arquivo CSV.", ex);
        }
    }

    private StudentCsvRow parseLine(String line, int lineNumber) {
        String[] columns = line.split(",", -1);
        if (columns.length < 3) {
            throw new IllegalArgumentException(
                    "Linha " + lineNumber + " inválida: esperado RA,NOME_COMPLETO,EMAIL.");
        }

        String ra = columns[0].trim();
        String fullName = columns[1].trim();
        String email = columns[2].trim();

        if (ra.isEmpty() || fullName.isEmpty() || email.isEmpty()) {
            throw new IllegalArgumentException(
                    "Linha " + lineNumber + " possui campos vazios.");
        }

        return new StudentCsvRow(ra, fullName, email);
    }
}
