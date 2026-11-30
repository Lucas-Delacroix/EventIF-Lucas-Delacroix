package br.edu.ifce.eventif.service;

import br.edu.ifce.eventif.model.Atividade;
import br.edu.ifce.eventif.model.Categoria;
import br.edu.ifce.eventif.model.Evento;
import br.edu.ifce.eventif.model.StatusEvento;
import br.edu.ifce.eventif.model.Usuario;
import br.edu.ifce.eventif.repository.EventoRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class EventoService {

    private static final int EVENTOS_POR_PAGINA = 6;

    private final EventoRepository eventoRepository;
    private final CategoriaService categoriaService;
    private final UsuarioService usuarioService;

    public EventoService(EventoRepository eventoRepository,
                         CategoriaService categoriaService,
                         UsuarioService usuarioService) {
        this.eventoRepository = eventoRepository;
        this.categoriaService = categoriaService;
        this.usuarioService = usuarioService;
    }

    public Evento buscarPorId(Long id) {
        return eventoRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Evento não encontrado."));
    }

    public Page<Evento> listarPublicados(Long categoriaId, int pagina) {
        Pageable pageable = PageRequest.of(Math.max(pagina, 0), EVENTOS_POR_PAGINA, Sort.by("dataInicio"));
        if (categoriaId == null) {
            return eventoRepository.findByStatus(StatusEvento.PUBLICADO, pageable);
        }
        return eventoRepository.findByStatusAndCategoriaId(StatusEvento.PUBLICADO, categoriaId, pageable);
    }

    public Evento buscarVisivelAoPublico(Long id) {
        Evento evento = buscarPorId(id);
        if (evento.getStatus() == StatusEvento.RASCUNHO) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Evento não encontrado.");
        }
        return evento;
    }

    public Evento buscarDoOrganizador(Long id, String emailOrganizador) {
        Evento evento = buscarPorId(id);
        if (!evento.getOrganizador().getEmail().equals(emailOrganizador)) {
            throw new AccessDeniedException("Este evento pertence a outro organizador.");
        }
        return evento;
    }

    public List<Evento> listarDoOrganizador(String emailOrganizador) {
        Usuario organizador = usuarioService.buscarPorEmail(emailOrganizador);
        return eventoRepository.findByOrganizadorOrderByDataInicioDesc(organizador);
    }

    @Transactional
    public Evento salvar(Evento dados, String emailOrganizador) {
        validarDatas(dados);
        if (dados.getCategoria() == null || dados.getCategoria().getId() == null) {
            throw new RegraNegocioException("Selecione uma categoria.");
        }
        Categoria categoria = categoriaService.buscarPorId(dados.getCategoria().getId());

        Evento evento;
        if (dados.getId() == null) {
            evento = new Evento();
            evento.setStatus(StatusEvento.RASCUNHO);
            evento.setOrganizador(usuarioService.buscarPorEmail(emailOrganizador));
        } else {
            evento = buscarDoOrganizador(dados.getId(), emailOrganizador);
            validarAtividadesNoPeriodo(evento, dados);
        }

        evento.setTitulo(dados.getTitulo());
        evento.setDescricao(dados.getDescricao());
        evento.setLocal(dados.getLocal());
        evento.setDataInicio(dados.getDataInicio());
        evento.setDataFim(dados.getDataFim());
        evento.setCategoria(categoria);
        return eventoRepository.save(evento);
    }

    @Transactional
    public void excluir(Long id, String emailOrganizador) {
        Evento evento = buscarDoOrganizador(id, emailOrganizador);
        eventoRepository.delete(evento);
    }

    @Transactional
    public void publicar(Long id, String emailOrganizador) {
        Evento evento = buscarDoOrganizador(id, emailOrganizador);
        if (evento.getStatus() != StatusEvento.RASCUNHO) {
            throw new RegraNegocioException("Somente eventos em rascunho podem ser publicados.");
        }
        evento.setStatus(StatusEvento.PUBLICADO);
    }

    @Transactional
    public void encerrar(Long id, String emailOrganizador) {
        Evento evento = buscarDoOrganizador(id, emailOrganizador);
        if (evento.getStatus() != StatusEvento.PUBLICADO) {
            throw new RegraNegocioException("Somente eventos publicados podem ser encerrados.");
        }
        evento.setStatus(StatusEvento.ENCERRADO);
    }

    private void validarDatas(Evento evento) {
        if (evento.getDataFim().isBefore(evento.getDataInicio())) {
            throw new RegraNegocioException("A data de fim deve ser igual ou posterior à data de início.");
        }
    }

    private void validarAtividadesNoPeriodo(Evento evento, Evento dados) {
        for (Atividade atividade : evento.getAtividades()) {
            boolean comecaAntes = atividade.getInicio().toLocalDate().isBefore(dados.getDataInicio());
            boolean terminaDepois = atividade.getFim().toLocalDate().isAfter(dados.getDataFim());
            if (comecaAntes || terminaDepois) {
                throw new RegraNegocioException("Existem atividades fora do novo período do evento.");
            }
        }
    }
}
