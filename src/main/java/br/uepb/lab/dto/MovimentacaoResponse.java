package br.uepb.lab.dto;

import br.uepb.lab.model.Movimentacao;
import br.uepb.lab.model.StatusAmostra;
import java.time.LocalDateTime;

public record MovimentacaoResponse(
        Long id,
        String setor,
        StatusAmostra statusAnterior,
        StatusAmostra statusNovo,
        String usuario,
        LocalDateTime dataHora,
        String observacao) {

    public static MovimentacaoResponse de(Movimentacao m) {
        return new MovimentacaoResponse(m.getId(), m.getSetor().getNomeSetor(), m.getStatusAnterior(),
                m.getStatusNovo(), m.getUsuario().getNome(), m.getDataHora(), m.getObservacao());
    }
}
