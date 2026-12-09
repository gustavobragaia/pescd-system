package br.ufscar.pescd.security;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import java.util.List;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;

class RoleRedirectServiceTest {

    private final RoleRedirectService service = new RoleRedirectService();

    @ParameterizedTest
    @MethodSource("redirectCases")
    void resolveRedirectPathPorPerfil(String authority, String expected) {
        assertThat(service.resolveRedirectPath(List.of(new SimpleGrantedAuthority(authority))))
                .isEqualTo(expected);
    }

    private static Stream<Arguments> redirectCases() {
        return Stream.of(
                Arguments.of("ROLE_ADMIN", "/admin/users"),
                Arguments.of("ROLE_SECRETARIO", "/secretary/offers"),
                Arguments.of("ROLE_PROFESSOR", "/dashboard/professor"),
                Arguments.of("ROLE_ALUNO", "/aluno/ofertas")
        );
    }

    @Test
    void resolveRedirectPathSemPerfilConhecidoRetornaDashboard() {
        assertThat(service.resolveRedirectPath(List.of(new SimpleGrantedAuthority("ROLE_VISITANTE"))))
                .isEqualTo("/dashboard");
    }

    @Test
    void resolveRedirectPathPriorizaAdministradorQuandoUsuarioTemMaisDeUmPerfil() {
        assertThat(service.resolveRedirectPath(List.of(
                new SimpleGrantedAuthority("ROLE_ALUNO"),
                new SimpleGrantedAuthority("ROLE_ADMIN")
        ))).isEqualTo("/admin/users");
    }
}
