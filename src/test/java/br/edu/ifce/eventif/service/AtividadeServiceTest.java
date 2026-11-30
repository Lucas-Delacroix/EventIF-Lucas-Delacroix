package br.edu.ifce.eventif.service;

import br.edu.ifce.eventif.model.Atividade;
import br.edu.ifce.eventif.model.Inscricao;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AtividadeServiceTest {

    private final AtividadeService atividadeService = new AtividadeService(null, null);

    @Test
    void promoveApenasOPrimeiroDaListaQuandoAbreUmaVaga() {
        Atividade atividade = new Atividade();
        atividade.setVagas(1);
        Inscricao primeiro = inscricaoNaListaDeEspera(atividade);
        Inscricao segundo = inscricaoNaListaDeEspera(atividade);

        atividadeService.promoverListaEspera(atividade);

        assertFalse(primeiro.isListaEspera());
        assertTrue(segundo.isListaEspera());
    }

    private Inscricao inscricaoNaListaDeEspera(Atividade atividade) {
        Inscricao inscricao = new Inscricao();
        inscricao.setListaEspera(true);
        inscricao.setAtividade(atividade);
        atividade.getInscricoes().add(inscricao);
        return inscricao;
    }
}
