package br.uepb.lab.dto;

import br.uepb.lab.model.StatusAmostra;

/** UC02: setorDestinoId é opcional (se omitido, a amostra permanece no setor atual). */
public record AtualizarStatusRequest(StatusAmostra novoStatus, Long setorDestinoId, String observacao) {
}
