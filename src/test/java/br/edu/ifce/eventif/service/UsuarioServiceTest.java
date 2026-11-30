package br.edu.ifce.eventif.service;

import br.edu.ifce.eventif.dto.CadastroForm;
import br.edu.ifce.eventif.repository.PerfilRepository;
import br.edu.ifce.eventif.repository.UsuarioRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UsuarioServiceTest {

    @Mock
    private UsuarioRepository usuarioRepository;

    @Mock
    private PerfilRepository perfilRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UsuarioService usuarioService;

    @Test
    void naoPermiteCadastrarEmailJaExistente() {
        CadastroForm form = new CadastroForm();
        form.setNome("Maria");
        form.setEmail("Maria@Email.com ");
        form.setSenha("123456");
        when(usuarioRepository.existsByEmail("maria@email.com")).thenReturn(true);

        assertThrows(RegraNegocioException.class, () -> usuarioService.cadastrar(form));
        verify(usuarioRepository, never()).save(any());
    }
}
