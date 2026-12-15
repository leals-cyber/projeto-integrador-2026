package br.uepb.lab.model;

/**
 * Status da amostra (enum do Diagrama de Classes e do DDL).
 * RN02: fluxo linear Coletada -> Em Processamento -> Em Análise -> Concluída/Reserva;
 * o descarte é permitido a partir de qualquer status, exceto DESCARTADA.
 */
public enum StatusAmostra {
    COLETADA, EM_PROCESSAMENTO, EM_ANALISE, CONCLUIDA, RESERVA, DESCARTADA;

    public boolean podeTransitarPara(StatusAmostra destino) {
        return switch (this) {
            case COLETADA -> destino == EM_PROCESSAMENTO || destino == DESCARTADA;
            case EM_PROCESSAMENTO -> destino == EM_ANALISE || destino == DESCARTADA;
            case EM_ANALISE -> destino == CONCLUIDA || destino == RESERVA || destino == DESCARTADA;
            case CONCLUIDA -> destino == RESERVA || destino == DESCARTADA;
            case RESERVA -> destino == DESCARTADA;
            case DESCARTADA -> false;
        };
    }
}
