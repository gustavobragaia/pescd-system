package br.ufscar.pescd.security;

import jakarta.servlet.ServletException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.core.Authentication;

import java.io.IOException;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RoleBasedAuthenticationSuccessHandlerTest {

    @Mock
    private RoleRedirectService roleRedirectService;

    @InjectMocks
    private RoleBasedAuthenticationSuccessHandler handler;

    @Test
    void loginComSucessoRedirecionaComContextPath() throws ServletException, IOException {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setContextPath("/pescd");
        MockHttpServletResponse response = new MockHttpServletResponse();
        Authentication authentication = org.mockito.Mockito.mock(Authentication.class);

        when(authentication.getAuthorities()).thenReturn(List.of());
        when(roleRedirectService.resolveRedirectPath(authentication.getAuthorities()))
                .thenReturn("/admin/users");

        handler.onAuthenticationSuccess(request, response, authentication);

        assertThat(response.getRedirectedUrl()).isEqualTo("/pescd/admin/users");
    }
}
