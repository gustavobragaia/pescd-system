package br.ufscar.pescd.storage;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.web.client.HttpServerErrorException;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

class SeaweedFsStorageServiceTest {

    private HttpServer server;
    private String address;
    private final Map<String, Response> responses = new HashMap<>();
    private final List<String> requests = new ArrayList<>();
    private final Map<String, String> requestBodies = new HashMap<>();

    private SeaweedFsStorageService service;

    @BeforeEach
    void setUp() throws IOException {
        server = HttpServer.create(new InetSocketAddress("localhost", 0), 0);
        server.createContext("/", this::handle);
        server.start();
        address = "localhost:" + server.getAddress().getPort();
        service = new SeaweedFsStorageService("http://" + address);
    }

    @AfterEach
    void tearDown() {
        server.stop(0);
    }

    // store

    @Test
    void storeReservaUmFidGravaOArquivoNoVolumeERetornaOFid() {
        givenAssign("3,01ab");
        respond("POST /3,01ab", 201, "application/json", "{\"size\":3}");

        String fid = service.store("pdf".getBytes(StandardCharsets.UTF_8), "plano.pdf", "application/pdf");

        assertThat(fid).isEqualTo("3,01ab");
        assertThat(requests).containsExactly("GET /dir/assign", "POST /3,01ab");
        assertThat(requestBodies.get("POST /3,01ab"))
                .contains("filename=\"plano.pdf\"")
                .contains("pdf");
    }

    @Test
    void storeSemNomeDeArquivoUsaOFidComoNome() {
        givenAssign("3,01ab");
        respond("POST /3,01ab", 201, "application/json", "{}");

        service.store(new byte[1], "  ", "application/pdf");

        assertThat(requestBodies.get("POST /3,01ab")).contains("filename=\"3,01ab\"");
    }

    @Test
    void storeComNomeNuloUsaOFidComoNome() {
        givenAssign("3,01ab");
        respond("POST /3,01ab", 201, "application/json", "{}");

        service.store(new byte[1], null, "application/pdf");

        assertThat(requestBodies.get("POST /3,01ab")).contains("filename=\"3,01ab\"");
    }

    @Test
    void storeAceitaUrlDoMasterTerminadaEmBarra() {
        service = new SeaweedFsStorageService("http://" + address + "/");
        givenAssign("3,01ab");
        respond("POST /3,01ab", 201, "application/json", "{}");

        assertThat(service.store(new byte[1], "plano.pdf", "application/pdf")).isEqualTo("3,01ab");
        assertThat(requests).first().isEqualTo("GET /dir/assign");
    }

    @Test
    void storeSemRespostaDoAssignLancaExcecao() {
        respond("GET /dir/assign", 200, "application/json", "");

        IllegalStateException ex = assertThrows(IllegalStateException.class,
                () -> service.store(new byte[1], "plano.pdf", "application/pdf"));

        assertThat(ex.getMessage()).isEqualTo("SeaweedFS não retornou um fid válido em /dir/assign.");
    }

    @Test
    void storeComAssignSemFidLancaExcecao() {
        respond("GET /dir/assign", 200, "application/json", "{\"url\":\"" + address + "\"}");

        assertThrows(IllegalStateException.class,
                () -> service.store(new byte[1], "plano.pdf", "application/pdf"));
        assertThat(requests).containsExactly("GET /dir/assign");
    }

    @Test
    void storeComAssignSemUrlDoVolumeLancaExcecao() {
        respond("GET /dir/assign", 200, "application/json", "{\"fid\":\"3,01ab\"}");

        assertThrows(IllegalStateException.class,
                () -> service.store(new byte[1], "plano.pdf", "application/pdf"));
        assertThat(requests).containsExactly("GET /dir/assign");
    }

    @Test
    void storeComFalhaNoVolumePropagaOErro() {
        givenAssign("3,01ab");
        respond("POST /3,01ab", 500, "text/plain", "erro");

        assertThrows(HttpServerErrorException.class,
                () -> service.store(new byte[1], "plano.pdf", "application/pdf"));
    }

    // read

    @Test
    void readLocalizaOVolumeERetornaOConteudo() {
        givenLookup("3");
        respond("GET /3,01ab", 200, "application/pdf", "conteudo");

        byte[] content = service.read("3,01ab");

        assertThat(new String(content, StandardCharsets.UTF_8)).isEqualTo("conteudo");
        assertThat(requests).containsExactly("GET /dir/lookup?volumeId=3", "GET /3,01ab");
    }

    @Test
    void readComFidSemVirgulaUsaOFidInteiroComoVolume() {
        givenLookup("7");
        respond("GET /7", 200, "application/pdf", "x");

        service.read("7");

        assertThat(requests).first().isEqualTo("GET /dir/lookup?volumeId=7");
    }

    @Test
    void readComFidNuloLancaExcecao() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> service.read(null));

        assertThat(ex.getMessage()).isEqualTo("Identificador de arquivo (fid) ausente.");
        assertThat(requests).isEmpty();
    }

    @Test
    void readComFidEmBrancoLancaExcecao() {
        assertThrows(IllegalArgumentException.class, () -> service.read(" "));
        assertThat(requests).isEmpty();
    }

    @Test
    void readQuandoOVolumeNaoTemLocalizacoesLancaExcecao() {
        respond("GET /dir/lookup?volumeId=3", 200, "application/json", "{\"volumeId\":\"3\",\"locations\":[]}");

        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> service.read("3,01ab"));

        assertThat(ex.getMessage()).isEqualTo("SeaweedFS não localizou o volume do arquivo 3,01ab.");
    }

    @Test
    void readQuandoOLookupNaoTrazLocalizacoesLancaExcecao() {
        respond("GET /dir/lookup?volumeId=3", 200, "application/json", "{\"volumeId\":\"3\"}");

        assertThrows(IllegalStateException.class, () -> service.read("3,01ab"));
    }

    @Test
    void readQuandoOLookupVemVazioLancaExcecao() {
        respond("GET /dir/lookup?volumeId=3", 200, "application/json", "");

        assertThrows(IllegalStateException.class, () -> service.read("3,01ab"));
    }

    // delete

    @Test
    void deleteLocalizaOVolumeERemoveOArquivo() {
        givenLookup("3");
        respond("DELETE /3,01ab", 202, "application/json", "{}");

        service.delete("3,01ab");

        assertThat(requests).containsExactly("GET /dir/lookup?volumeId=3", "DELETE /3,01ab");
    }

    @Test
    void deleteComFidNuloOuEmBrancoNaoFazNada() {
        service.delete(null);
        service.delete("");

        assertThat(requests).isEmpty();
    }

    @Test
    void deleteIgnoraFalhaDoSeaweedFs() {
        givenLookup("3");
        respond("DELETE /3,01ab", 500, "text/plain", "erro");

        assertDoesNotThrow(() -> service.delete("3,01ab"));
    }

    @Test
    void deleteIgnoraVolumeNaoEncontrado() {
        respond("GET /dir/lookup?volumeId=3", 404, "application/json", "{\"error\":\"not found\"}");

        assertDoesNotThrow(() -> service.delete("3,01ab"));
        assertThat(requests).containsExactly("GET /dir/lookup?volumeId=3");
    }

    private void givenAssign(String fid) {
        respond("GET /dir/assign", 200, "application/json",
                "{\"fid\":\"" + fid + "\",\"url\":\"" + address + "\",\"publicUrl\":\"" + address + "\"}");
    }

    private void givenLookup(String volumeId) {
        respond("GET /dir/lookup?volumeId=" + volumeId, 200, "application/json",
                "{\"volumeId\":\"" + volumeId + "\",\"locations\":[{\"url\":\"" + address
                        + "\",\"publicUrl\":\"" + address + "\"}]}");
    }

    private void respond(String request, int status, String contentType, String body) {
        responses.put(request, new Response(status, contentType, body));
    }

    private void handle(HttpExchange exchange) throws IOException {
        String query = exchange.getRequestURI().getRawQuery();
        String request = exchange.getRequestMethod() + " " + exchange.getRequestURI().getPath()
                + (query != null ? "?" + query : "");
        requests.add(request);
        requestBodies.put(request, new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8));

        Response response = responses.getOrDefault(request, new Response(404, "text/plain", ""));
        byte[] body = response.body().getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", response.contentType());
        exchange.sendResponseHeaders(response.status(), body.length == 0 ? -1 : body.length);
        if (body.length > 0) {
            exchange.getResponseBody().write(body);
        }
        exchange.close();
    }

    private record Response(int status, String contentType, String body) {
    }
}
