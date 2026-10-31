package br.edu.posback.cotacaocompra.exception;

public class CotacaoInvalidaException extends RuntimeException {

    public CotacaoInvalidaException(String message) {
        super(message);
    }

    public CotacaoInvalidaException(String message, Throwable cause) {
        super(message, cause);
    }
}
