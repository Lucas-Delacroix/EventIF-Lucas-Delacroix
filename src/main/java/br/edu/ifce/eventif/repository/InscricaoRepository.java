package br.edu.ifce.eventif.repository;

import br.edu.ifce.eventif.model.Atividade;
import br.edu.ifce.eventif.model.Evento;
import br.edu.ifce.eventif.model.Inscricao;
import br.edu.ifce.eventif.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface InscricaoRepository extends JpaRepository<Inscricao, Long> {

    boolean existsByUsuarioAndAtividade(Usuario usuario, Atividade atividade);

    boolean existsByUsuarioAndAtividadeInicioLessThanAndAtividadeFimGreaterThan(
            Usuario usuario, LocalDateTime fim, LocalDateTime inicio);

    Optional<Inscricao> findFirstByAtividadeAndListaEsperaTrueOrderByDataHoraAsc(Atividade atividade);

    List<Inscricao> findByUsuarioOrderByAtividadeInicioAsc(Usuario usuario);

    List<Inscricao> findByAtividadeOrderByUsuarioNomeAsc(Atividade atividade);

    List<Inscricao> findByUsuarioAndAtividadeEventoAndPresenteTrue(Usuario usuario, Evento evento);
}
