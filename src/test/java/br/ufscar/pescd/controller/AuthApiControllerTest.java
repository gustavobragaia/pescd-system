package br.ufscar.pescd.controller;

import br.ufscar.pescd.dto.AuthLoginRequest;
import br.ufscar.pescd.dto.AuthResponse;
import br.ufscar.pescd.entity.User;
import br.ufscar.pescd.enums.UserRole;
import br.ufscar.pescd.repository.UserRepository;
import br.ufscar.pescd.security.RoleRedirectService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthApiControllerTest {

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private UserRepository userRepository;

    @Mock
    private RoleRedirectService roleRedirectService;

    @InjectMocks
    private AuthApiController controller;

    @Test
    void loginValidoCriaSessaoERetornaDadosDoUsuario() {
        MockHttpServletRequest request = new MockHttpServletRequest();
        Authentication authentication = authenticated("secretario", "ROLE_SECRETARIO");
        User user = user(2L, "Secretário", "secretario@pescd.com", "secretario", UserRole.SECRETARIO);

        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenReturn(authentication);
        when(userRepository.findByUsername("secretario")).thenReturn(Optional.of(user));
        when(roleRedirectService.resolveRedirectPath(authentication.getAuthorities()))
                .thenReturn("/secretary/offers");

        AuthResponse response = controller.login(
                new AuthLoginRequest("secretario", "123456"),
                request
        ).getBody();

        assertThat(request.getSession(false)).isNotNull();
        assertThat(request.getSession(false).getAttribute(
                "SPRING_SECURITY_CONTEXT"
        )).isNotNull();
        assertThat(response).isNotNull();
        assertThat(response.username()).isEqualTo("secretario");
        assertThat(response.role()).isEqualTo("SECRETARIO");
        assertThat(response.redirectPath()).isEqualTo("/secretary/offers");
    }

    @Test
    void meRetornaUsuarioDaAutenticacaoAtual() {
        Authentication authentication = authenticated("admin", "ROLE_ADMIN");
        User user = user(1L, "Administrador", "admin@pescd.com", "admin", UserRole.ADMIN);

        when(userRepository.findByUsername("admin")).thenReturn(Optional.of(user));
        when(roleRedirectService.resolveRedirectPath(authentication.getAuthorities()))
                .thenReturn("/admin/users");

        AuthResponse response = controller.me(authentication).getBody();

        assertThat(response).isNotNull();
        assertThat(response.username()).isEqualTo("admin");
        assertThat(response.role()).isEqualTo("ADMIN");
    }

    @Test
    void logoutInvalidaSessaoERetorna204() {
        MockHttpServletRequest request = new MockHttpServletRequest();
        MockHttpServletResponse response = new MockHttpServletResponse();
        Authentication authentication = mock(Authentication.class);

        assertThat(controller.logout(request, response, authentication).getStatusCode().value())
                .isEqualTo(204);
        assertThat(request.getSession(false)).isNull();
    }

    private static Authentication authenticated(String username, String authority) {
        Authentication authentication = mock(Authentication.class);
        List<GrantedAuthority> authorities = List.of(new SimpleGrantedAuthority(authority));
        when(authentication.getName()).thenReturn(username);
        when(authentication.getAuthorities()).thenAnswer(invocation -> authorities);
        return authentication;
    }

    private static User user(Long id, String fullName, String email, String username, UserRole role) {
        User user = new User();
        user.setId(id);
        user.setFullName(fullName);
        user.setEmail(email);
        user.setUsername(username);
        user.setRole(role);
        user.setEnabled(true);
        user.setPassword("hash");
        return user;
    }
}
