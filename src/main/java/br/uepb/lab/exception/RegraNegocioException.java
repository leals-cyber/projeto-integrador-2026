package br.uepb.lab.exception;

/** Violação de regra de negócio (RN01..RN04) ou de dados obrigatórios. */
public class RegraNegocioException extends RuntimeException {
    public RegraNegocioException(String mensagem) {
        super(mensagem);
    }
}
