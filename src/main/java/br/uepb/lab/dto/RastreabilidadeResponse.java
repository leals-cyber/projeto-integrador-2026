package br.uepb.lab.dto;

import java.util.List;

/** UC03: amostra + histórico completo de movimentações + eventual descarte. */
public record RastreabilidadeResponse(
        AmostraResponse amostra,
        List<MovimentacaoResponse> movimentacoes,
        DescarteResponse descarte) {
}
