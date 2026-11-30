package br.edu.ifce.eventif.service;

import br.edu.ifce.eventif.model.Atividade;
import br.edu.ifce.eventif.model.Evento;
import br.edu.ifce.eventif.model.Inscricao;
import br.edu.ifce.eventif.model.StatusEvento;
import br.edu.ifce.eventif.model.Usuario;
import br.edu.ifce.eventif.repository.InscricaoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class InscricaoServiceTest {

    private static final String EMAIL = "participante@eventif.com";

    @Mock
    private InscricaoRepository inscricaoRepository;

    @Mock
    private AtividadeService atividadeService;

    @Mock
    private UsuarioService usuarioService;

    @InjectMocks
    private InscricaoService inscricaoService;

    private Usuario usuario;
    private Evento evento;
    private Atividade atividade;

    @BeforeEach
    void prepararDados() {
        usuario = new Usuario();
        usuario.setEmail(EMAIL);

        evento = new Evento();
        evento.setStatus(StatusEvento.PUBLICADO);

        atividade = new Atividade();
        atividade.setId(1L);
        atividade.setEvento(evento);
        atividade.setVagas(1);
        atividade.setInicio(LocalDateTime.now().plusDays(1));
        atividade.setFim(LocalDateTime.now().plusDays(1).plusHours(2));
    }

    @Test
    void naoPermiteInscricaoEmEventoNaoPublicado() {
        evento.setStatus(StatusEvento.RASCUNHO);
        when(usuarioService.buscarPorEmail(EMAIL)).thenReturn(usuario);
        when(atividadeService.buscarPorId(1L)).thenReturn(atividade);

        assertThrows(RegraNegocioException.class, () -> inscricaoService.inscrever(1L, EMAIL));
        verify(inscricaoRepository, never()).save(any());
    }

    @Test
    void naoPermiteInscricaoDuplicadaNaMesmaAtividade() {
        when(usuarioService.buscarPorEmail(EMAIL)).thenReturn(usuario);
        when(atividadeService.buscarPorId(1L)).thenReturn(atividade);
        when(inscricaoRepository.existsByUsuarioAndAtividade(usuario, atividade)).thenReturn(true);

        assertThrows(RegraNegocioException.class, () -> inscricaoService.inscrever(1L, EMAIL));
        verify(inscricaoRepository, never()).save(any());
    }

    @Test
    void naoPermiteInscricaoEmHorarioSobreposto() {
        when(usuarioService.buscarPorEmail(EMAIL)).thenReturn(usuario);
        when(atividadeService.buscarPorId(1L)).thenReturn(atividade);
        when(inscricaoRepository.existsByUsuarioAndAtividadeInicioLessThanAndAtividadeFimGreaterThan(
                usuario, atividade.getFim(), atividade.getInicio())).thenReturn(true);

        assertThrows(RegraNegocioException.class, () -> inscricaoService.inscrever(1L, EMAIL));
        verify(inscricaoRepository, never()).save(any());
    }

    @Test
    void inscricaoComVagaFicaConfirmada() {
        when(usuarioService.buscarPorEmail(EMAIL)).thenReturn(usuario);
        when(atividadeService.buscarPorId(1L)).thenReturn(atividade);
        when(inscricaoRepository.save(any(Inscricao.class))).thenAnswer(chamada -> chamada.getArgument(0));

        Inscricao inscricao = inscricaoService.inscrever(1L, EMAIL);

        assertFalse(inscricao.isListaEspera());
    }

    @Test
    void inscricaoSemVagaEntraNaListaDeEspera() {
        Inscricao outraInscricao = new Inscricao();
        outraInscricao.setUsuario(new Usuario());
        outraInscricao.setAtividade(atividade);
        atividade.getInscricoes().add(outraInscricao);

        when(usuarioService.buscarPorEmail(EMAIL)).thenReturn(usuario);
        when(atividadeService.buscarPorId(1L)).thenReturn(atividade);
        when(inscricaoRepository.save(any(Inscricao.class))).thenAnswer(chamada -> chamada.getArgument(0));

        Inscricao inscricao = inscricaoService.inscrever(1L, EMAIL);

        assertTrue(inscricao.isListaEspera());
    }

    @Test
    void naoPermiteCancelarDepoisDoInicioDaAtividade() {
        atividade.setInicio(LocalDateTime.now().minusHours(1));
        Inscricao inscricao = new Inscricao();
        inscricao.setUsuario(usuario);
        inscricao.setAtividade(atividade);
        when(inscricaoRepository.findById(10L)).thenReturn(Optional.of(inscricao));

        assertThrows(RegraNegocioException.class, () -> inscricaoService.cancelar(10L, EMAIL));
        verify(inscricaoRepository, never()).delete(any());
    }
}
