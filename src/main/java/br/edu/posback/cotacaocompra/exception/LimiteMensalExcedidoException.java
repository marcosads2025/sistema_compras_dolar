package br.edu.posback.cotacaocompra.exception;

public class LimiteMensalExcedidoException extends RuntimeException {

    public LimiteMensalExcedidoException(String message) {
        super(message);
    }

    public LimiteMensalExcedidoException(String message, Throwable cause) {
        super(message, cause);
    }
}
