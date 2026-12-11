package br.ufscar.pescd.controller;

import br.ufscar.pescd.dto.UserForm;
import br.ufscar.pescd.enums.UserRole;
import br.ufscar.pescd.service.UserService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.Authentication;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AdminUserControllerTest {

    @Mock
    private UserService userService;

    @InjectMocks
    private AdminUserController controller;

    @Test
    void rolesRetornaPerfisPermitidosParaCadastro() {
        assertThat(controller.roles()).containsExactly(
                UserRole.ADMIN,
                UserRole.SECRETARIO,
                UserRole.PROFESSOR
        );
    }

    @Test
    void listIncluiUsuariosEUsuarioLogado() {
        Model model = org.mockito.Mockito.mock(Model.class);
        Authentication authentication = org.mockito.Mockito.mock(Authentication.class);
        when(authentication.getName()).thenReturn("admin");
        when(userService.findAll()).thenReturn(List.of());

        assertThat(controller.list(model, authentication)).isEqualTo("admin/users/list");
        verify(model).addAttribute("users", List.of());
        verify(model).addAttribute("loggedUsername", "admin");
    }

    @Test
    void createComDadosValidosCriaUsuarioERedireciona() {
        UserForm form = new UserForm();
        BindingResult bindingResult = org.mockito.Mockito.mock(BindingResult.class);
        Model model = org.mockito.Mockito.mock(Model.class);
        RedirectAttributes redirectAttributes = org.mockito.Mockito.mock(RedirectAttributes.class);
        when(userService.validateBusinessRules(form, bindingResult, false)).thenReturn(true);

        assertThat(controller.create(form, bindingResult, model, redirectAttributes))
                .isEqualTo("redirect:/admin/users");
        verify(userService).create(form);
        verify(redirectAttributes).addFlashAttribute("successMessage", "Usuário cadastrado com sucesso.");
    }

    @Test
    void createComErroDeRegraRetornaFormulario() {
        UserForm form = new UserForm();
        BindingResult bindingResult = org.mockito.Mockito.mock(BindingResult.class);
        Model model = org.mockito.Mockito.mock(Model.class);
        RedirectAttributes redirectAttributes = org.mockito.Mockito.mock(RedirectAttributes.class);
        when(userService.validateBusinessRules(form, bindingResult, false)).thenReturn(false);

        assertThat(controller.create(form, bindingResult, model, redirectAttributes))
                .isEqualTo("admin/users/form");
        verify(model).addAttribute("isEdit", false);
        verify(userService, never()).create(form);
    }

    @Test
    void deleteDoProprioUsuarioExibeErroSemRemover() {
        Authentication authentication = org.mockito.Mockito.mock(Authentication.class);
        RedirectAttributes redirectAttributes = org.mockito.Mockito.mock(RedirectAttributes.class);
        when(authentication.getName()).thenReturn("admin");
        org.mockito.Mockito.doThrow(new IllegalArgumentException("Você não pode remover seu próprio usuário."))
                .when(userService).delete(1L, "admin");

        assertThat(controller.delete(1L, authentication, redirectAttributes))
                .isEqualTo("redirect:/admin/users");
        verify(redirectAttributes).addFlashAttribute(
                "errorMessage",
                "Você não pode remover seu próprio usuário."
        );
    }
}
