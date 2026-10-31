package br.edu.posback.cotacaocompra.exception;

public class RespostaInvalidaException extends RuntimeException {

    public RespostaInvalidaException(String message) {
        super(message);
    }

    public RespostaInvalidaException(String message, Throwable cause) {
        super(message, cause);
    }
}
