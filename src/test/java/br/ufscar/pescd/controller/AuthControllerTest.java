package br.ufscar.pescd.controller;

import br.ufscar.pescd.security.RoleRedirectService;
import br.ufscar.pescd.service.OfferService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.Authentication;
import org.springframework.ui.Model;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthControllerTest {

    @Mock
    private OfferService offerService;

    @Mock
    private RoleRedirectService roleRedirectService;

    @InjectMocks
    private AuthController controller;

    @Test
    void loginRetornaTemplateDeLogin() {
        assertThat(controller.login()).isEqualTo("login");
    }

    @Test
    void accessDeniedRetornaTemplateCorrespondente() {
        assertThat(controller.accessDenied()).isEqualTo("access-denied");
    }

    @Test
    void homeIncluiOfertasPublicas() {
        Model model = org.mockito.Mockito.mock(Model.class);
        when(offerService.findPublicOffers()).thenReturn(List.of());

        assertThat(controller.home(model)).isEqualTo("index");
        verify(model).addAttribute("offers", List.of());
    }

    @Test
    void dashboardSemAutenticacaoRedirecionaParaLogin() {
        assertThat(controller.dashboard(null)).isEqualTo("redirect:/login");
    }

    @Test
    void dashboardComAutenticacaoRedirecionaPorPerfil() {
        Authentication authentication = org.mockito.Mockito.mock(Authentication.class);
        when(authentication.isAuthenticated()).thenReturn(true);
        when(authentication.getAuthorities()).thenReturn(List.of());
        when(roleRedirectService.resolveRedirectPath(authentication.getAuthorities())).thenReturn("/admin/users");

        assertThat(controller.dashboard(authentication)).isEqualTo("redirect:/admin/users");
    }
}
