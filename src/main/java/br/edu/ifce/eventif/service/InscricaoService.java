package br.edu.ifce.eventif.service;

import br.edu.ifce.eventif.model.Atividade;
import br.edu.ifce.eventif.model.Inscricao;
import br.edu.ifce.eventif.model.StatusEvento;
import br.edu.ifce.eventif.model.Usuario;
import br.edu.ifce.eventif.repository.InscricaoRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class InscricaoService {

    private final InscricaoRepository inscricaoRepository;
    private final AtividadeService atividadeService;
    private final UsuarioService usuarioService;

    public InscricaoService(InscricaoRepository inscricaoRepository,
                            AtividadeService atividadeService,
                            UsuarioService usuarioService) {
        this.inscricaoRepository = inscricaoRepository;
        this.atividadeService = atividadeService;
        this.usuarioService = usuarioService;
    }

    @Transactional
    public Inscricao inscrever(Long atividadeId, String emailParticipante) {
        Usuario usuario = usuarioService.buscarPorEmail(emailParticipante);
        Atividade atividade = atividadeService.buscarPorId(atividadeId);

        if (atividade.getEvento().getStatus() != StatusEvento.PUBLICADO) {
            throw new RegraNegocioException("Só é possível se inscrever em atividades de eventos publicados.");
        }
        if (!LocalDateTime.now().isBefore(atividade.getInicio())) {
            throw new RegraNegocioException("As inscrições para esta atividade já foram encerradas.");
        }
        if (inscricaoRepository.existsByUsuarioAndAtividade(usuario, atividade)) {
            throw new RegraNegocioException("Você já está inscrito nesta atividade.");
        }
        if (inscricaoRepository.existsByUsuarioAndAtividadeInicioLessThanAndAtividadeFimGreaterThan(
                usuario, atividade.getFim(), atividade.getInicio())) {
            throw new RegraNegocioException("Você já está inscrito em outra atividade no mesmo horário.");
        }

        Inscricao inscricao = new Inscricao();
        inscricao.setUsuario(usuario);
        inscricao.setAtividade(atividade);
        inscricao.setDataHora(LocalDateTime.now());
        inscricao.setListaEspera(atividade.getVagasRestantes() <= 0);

        atividade.getInscricoes().add(inscricao);
        return inscricaoRepository.save(inscricao);
    }

    @Transactional
    public void cancelar(Long inscricaoId, String emailParticipante) {
        Inscricao inscricao = buscarPorId(inscricaoId);

        if (!inscricao.getUsuario().getEmail().equals(emailParticipante)) {
            throw new AccessDeniedException("Esta inscrição pertence a outro participante.");
        }
        Atividade atividade = inscricao.getAtividade();
        if (!LocalDateTime.now().isBefore(atividade.getInicio())) {
            throw new RegraNegocioException("O cancelamento só é permitido antes do início da atividade.");
        }

        boolean liberouVaga = !inscricao.isListaEspera();
        atividade.getInscricoes().remove(inscricao);
        inscricaoRepository.delete(inscricao);

        if (liberouVaga) {
            promoverPrimeiroDaListaEspera(atividade);
        }
    }

    public List<Inscricao> listarDoParticipante(String emailParticipante) {
        Usuario usuario = usuarioService.buscarPorEmail(emailParticipante);
        return inscricaoRepository.findByUsuarioOrderByAtividadeInicioAsc(usuario);
    }

    public List<Inscricao> listarInscritos(Long atividadeId, String emailOrganizador) {
        Atividade atividade = atividadeService.buscarDoOrganizador(atividadeId, emailOrganizador);
        return inscricaoRepository.findByAtividadeOrderByUsuarioNomeAsc(atividade);
    }

    @Transactional
    public void registrarPresenca(Long atividadeId, List<Long> idsPresentes, String emailOrganizador) {
        Atividade atividade = atividadeService.buscarDoOrganizador(atividadeId, emailOrganizador);
        for (Inscricao inscricao : atividade.getInscricoes()) {
            boolean marcado = idsPresentes.contains(inscricao.getId());
            inscricao.setPresente(marcado && !inscricao.isListaEspera());
        }
    }

    private void promoverPrimeiroDaListaEspera(Atividade atividade) {
        inscricaoRepository.findFirstByAtividadeAndListaEsperaTrueOrderByDataHoraAsc(atividade)
                .ifPresent(proxima -> proxima.setListaEspera(false));
    }

    private Inscricao buscarPorId(Long id) {
        return inscricaoRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Inscrição não encontrada."));
    }
}
