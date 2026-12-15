package br.uepb.lab;

import static org.junit.jupiter.api.Assertions.*;

import br.uepb.lab.exception.RegraNegocioException;
import br.uepb.lab.model.Amostra;
import br.uepb.lab.model.Setor;
import br.uepb.lab.model.StatusAmostra;
import org.junit.jupiter.api.Test;

class StatusAmostraTest {

    @Test
    void fluxoLinearValido() {
        Amostra a = new Amostra();
        a.atualizarStatus(StatusAmostra.EM_PROCESSAMENTO);
        a.atualizarStatus(StatusAmostra.EM_ANALISE);
        a.atualizarStatus(StatusAmostra.CONCLUIDA);
        a.atualizarStatus(StatusAmostra.RESERVA);
        assertEquals(StatusAmostra.RESERVA, a.getStatusAtual());
    }

    @Test
    void rn02TransicaoForaDeOrdemEhRecusada() {
        Amostra a = new Amostra();
        assertThrows(RegraNegocioException.class, () -> a.atualizarStatus(StatusAmostra.CONCLUIDA));
    }

    @Test
    void rn03AmostraDescartadaNaoMuda() {
        Amostra a = new Amostra();
        a.atualizarStatus(StatusAmostra.DESCARTADA);
        assertTrue(a.estaDescartada());
        assertThrows(RegraNegocioException.class, () -> a.atualizarStatus(StatusAmostra.EM_PROCESSAMENTO));
    }

    @Test
    void setorInativoNaoRecebeAmostra() {
        Setor setor = new Setor();
        setor.setAtivo(false);
        assertThrows(RegraNegocioException.class, () -> setor.alocarAmostra(new Amostra()));
    }
}
