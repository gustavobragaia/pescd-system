package br.ufscar.pescd.config;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.config.YamlPropertiesFactoryBean;
import org.springframework.core.io.ClassPathResource;
import org.springframework.util.unit.DataSize;

import java.util.Properties;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Bugs #74 e #75: o limite do multipart do Spring não pode barrar o envio
 * antes do StudentOfferService validar a regra de 5 MB (AL.02 RN-3 e RNG-2).
 */
class UploadLimitTest {

    private static final long LIMITE_DO_PDF = DataSize.ofMegabytes(5).toBytes();

    private final Properties config = loadApplicationYaml();

    @Test
    void requisicaoComUmPdfDeExatamente5MbCabeNoLimiteDoMultipart() {
        // A requisição leva o arquivo e mais os outros campos do formulário.
        assertThat(limit("spring.servlet.multipart.max-request-size")).isGreaterThan(LIMITE_DO_PDF);
    }

    @Test
    void arquivoAcimaDe5MbChegaAoServicoParaReceberAMensagemDaRegra() {
        assertThat(limit("spring.servlet.multipart.max-file-size")).isGreaterThan(LIMITE_DO_PDF);
    }

    private long limit(String key) {
        return DataSize.parse(config.getProperty(key)).toBytes();
    }

    private static Properties loadApplicationYaml() {
        YamlPropertiesFactoryBean yaml = new YamlPropertiesFactoryBean();
        yaml.setResources(new ClassPathResource("application.yaml"));
        return yaml.getObject();
    }
}
