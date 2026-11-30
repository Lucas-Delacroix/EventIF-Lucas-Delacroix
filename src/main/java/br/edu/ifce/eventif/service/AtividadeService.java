package br.edu.ifce.eventif.service;

import br.edu.ifce.eventif.model.Atividade;
import br.edu.ifce.eventif.model.Evento;
import br.edu.ifce.eventif.model.Inscricao;
import br.edu.ifce.eventif.repository.AtividadeRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AtividadeService {

    private final AtividadeRepository atividadeRepository;
    private final EventoService eventoService;

    public AtividadeService(AtividadeRepository atividadeRepository, EventoService eventoService) {
        this.atividadeRepository = atividadeRepository;
        this.eventoService = eventoService;
    }

    public Atividade buscarPorId(Long id) {
        return atividadeRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Atividade não encontrada."));
    }

    public Atividade buscarDoOrganizador(Long id, String emailOrganizador) {
        Atividade atividade = buscarPorId(id);
        eventoService.buscarDoOrganizador(atividade.getEvento().getId(), emailOrganizador);
        return atividade;
    }

    @Transactional
    public Atividade salvar(Long eventoId, Atividade dados, String emailOrganizador) {
        Evento evento = eventoService.buscarDoOrganizador(eventoId, emailOrganizador);

        Atividade atividade;
        if (dados.getId() == null) {
            atividade = new Atividade();
            atividade.setEvento(evento);
        } else {
            atividade = buscarDoOrganizador(dados.getId(), emailOrganizador);
        }
        validarHorario(dados, atividade.getEvento());

        atividade.setTitulo(dados.getTitulo());
        atividade.setTipo(dados.getTipo());
        atividade.setMinistrante(dados.getMinistrante());
        atividade.setInicio(dados.getInicio());
        atividade.setFim(dados.getFim());
        atividade.setCargaHoraria(dados.getCargaHoraria());
        atividade.setVagas(dados.getVagas());
        promoverListaEspera(atividade);
        return atividadeRepository.save(atividade);
    }

    @Transactional
    public void excluir(Long id, String emailOrganizador) {
        Atividade atividade = buscarDoOrganizador(id, emailOrganizador);
        atividade.getEvento().getAtividades().remove(atividade);
        atividadeRepository.delete(atividade);
    }

    public void promoverListaEspera(Atividade atividade) {
        for (Inscricao inscricao : atividade.getInscricoes()) {
            if (inscricao.isListaEspera() && atividade.getVagasRestantes() > 0) {
                inscricao.setListaEspera(false);
            }
        }
    }

    private void validarHorario(Atividade atividade, Evento evento) {
        if (!atividade.getFim().isAfter(atividade.getInicio())) {
            throw new RegraNegocioException("O fim da atividade deve ser posterior ao início.");
        }
        boolean comecaAntesDoEvento = atividade.getInicio().toLocalDate().isBefore(evento.getDataInicio());
        boolean terminaDepoisDoEvento = atividade.getFim().toLocalDate().isAfter(evento.getDataFim());
        if (comecaAntesDoEvento || terminaDepoisDoEvento) {
            throw new RegraNegocioException("A atividade deve acontecer dentro do período do evento.");
        }
    }
}
