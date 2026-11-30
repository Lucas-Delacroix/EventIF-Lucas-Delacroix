package br.edu.ifce.eventif.service;

import br.edu.ifce.eventif.model.Evento;
import br.edu.ifce.eventif.repository.EventoRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class EventoServiceTest {

    @Mock
    private EventoRepository eventoRepository;

    @Mock
    private CategoriaService categoriaService;

    @Mock
    private UsuarioService usuarioService;

    @InjectMocks
    private EventoService eventoService;

    @Test
    void naoPermiteDataDeFimAntesDoInicio() {
        Evento evento = new Evento();
        evento.setDataInicio(LocalDate.of(2026, 12, 10));
        evento.setDataFim(LocalDate.of(2026, 12, 9));

        assertThrows(RegraNegocioException.class,
                () -> eventoService.salvar(evento, "organizador@eventif.com"));
        verify(eventoRepository, never()).save(any());
    }
}
