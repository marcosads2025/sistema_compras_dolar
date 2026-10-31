package br.edu.posback.cotacaocompra.exception;

import br.edu.posback.cotacaocompra.dto.ErrorResponseDTO;
import feign.FeignException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponseDTO> handleValidationException(MethodArgumentNotValidException ex) {
        log.error("Erro de validação: {}", ex.getMessage());

        List<String> detalhes = ex.getBindingResult().getFieldErrors().stream()
                .map(FieldError::getDefaultMessage)
                .collect(Collectors.toList());

        ErrorResponseDTO error = new ErrorResponseDTO(
                LocalDateTime.now(),
                HttpStatus.BAD_REQUEST.value(),
                "Erro de validação",
                "Os dados enviados são inválidos",
                detalhes
        );

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErrorResponseDTO> handleTypeMismatchException(MethodArgumentTypeMismatchException ex) {
        log.error("Erro de tipo de argumento: {}", ex.getMessage());

        ErrorResponseDTO error = new ErrorResponseDTO(
                LocalDateTime.now(),
                HttpStatus.BAD_REQUEST.value(),
                "Erro de validação",
                "Parâmetro inválido: " + ex.getName(),
                List.of("O valor '" + ex.getValue() + "' não é válido para o tipo esperado")
        );

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
    }

    @ExceptionHandler(ClienteNaoEncontradoException.class)
    public ResponseEntity<ErrorResponseDTO> handleClienteNaoEncontrado(ClienteNaoEncontradoException ex) {
        log.error("Cliente não encontrado: {}", ex.getMessage());

        ErrorResponseDTO error = new ErrorResponseDTO(
                LocalDateTime.now(),
                HttpStatus.NOT_FOUND.value(),
                "Recurso não encontrado",
                ex.getMessage(),
                null
        );

        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
    }

    @ExceptionHandler(LimiteMensalExcedidoException.class)
    public ResponseEntity<ErrorResponseDTO> handleLimiteMensalExcedido(LimiteMensalExcedidoException ex) {
        log.error("Limite mensal excedido: {}", ex.getMessage());

        ErrorResponseDTO error = new ErrorResponseDTO(
                LocalDateTime.now(),
                HttpStatus.UNPROCESSABLE_ENTITY.value(),
                "Limite mensal excedido",
                ex.getMessage(),
                null
        );

        return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY).body(error);
    }

    @ExceptionHandler(CotacaoInvalidaException.class)
    public ResponseEntity<ErrorResponseDTO> handleCotacaoInvalida(CotacaoInvalidaException ex) {
        log.error("Cotação inválida: {}", ex.getMessage());

        ErrorResponseDTO error = new ErrorResponseDTO(
                LocalDateTime.now(),
                HttpStatus.UNPROCESSABLE_ENTITY.value(),
                "Cotação inválida",
                ex.getMessage(),
                null
        );

        return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY).body(error);
    }

    @ExceptionHandler(RespostaInvalidaException.class)
    public ResponseEntity<ErrorResponseDTO> handleRespostaInvalida(RespostaInvalidaException ex) {
        log.error("Resposta da API inválida: {}", ex.getMessage());

        ErrorResponseDTO error = new ErrorResponseDTO(
                LocalDateTime.now(),
                HttpStatus.UNPROCESSABLE_ENTITY.value(),
                "Resposta inválida",
                ex.getMessage(),
                null
        );

        return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY).body(error);
    }

    @ExceptionHandler(CotacaoIndisponivelException.class)
    public ResponseEntity<ErrorResponseDTO> handleCotacaoIndisponivel(CotacaoIndisponivelException ex) {
        log.error("Serviço de cotação indisponível: {}", ex.getMessage());

        ErrorResponseDTO error = new ErrorResponseDTO(
                LocalDateTime.now(),
                HttpStatus.SERVICE_UNAVAILABLE.value(),
                "Serviço indisponível",
                "Serviço de cotação de câmbio temporariamente indisponível. Tente novamente mais tarde.",
                null
        );

        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(error);
    }

    @ExceptionHandler(FeignException.class)
    public ResponseEntity<ErrorResponseDTO> handleFeignException(FeignException ex) {
        log.error("Erro de comunicação Feign: {}", ex.getMessage());

        HttpStatus status;
        String mensagem;
        String erro;

        if (ex.status() == -1) {
            status = HttpStatus.GATEWAY_TIMEOUT;
            erro = "Timeout de conexão";
            mensagem = "Tempo limite de conexão excedido ao acessar serviço externo.";
        } else if (ex.status() >= 500) {
            status = HttpStatus.SERVICE_UNAVAILABLE;
            erro = "Serviço externo indisponível";
            mensagem = "Serviço de cotação de câmbio está temporariamente fora do ar.";
        } else if (ex.status() == 404) {
            status = HttpStatus.SERVICE_UNAVAILABLE;
            erro = "Serviço não encontrado";
            mensagem = "Serviço de cotação de câmbio não está disponível no momento.";
        } else {
            status = HttpStatus.SERVICE_UNAVAILABLE;
            erro = "Erro de comunicação";
            mensagem = "Erro ao comunicar com serviço de cotação de câmbio.";
        }

        ErrorResponseDTO error = new ErrorResponseDTO(
                LocalDateTime.now(),
                status.value(),
                erro,
                mensagem,
                null
        );

        return ResponseEntity.status(status).body(error);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponseDTO> handleGenericException(Exception ex) {
        log.error("Erro interno não tratado: {}", ex.getMessage());

        ErrorResponseDTO error = new ErrorResponseDTO(
                LocalDateTime.now(),
                HttpStatus.INTERNAL_SERVER_ERROR.value(),
                "Erro interno",
                "Ocorreu um erro interno no servidor. Entre em contato com o suporte.",
                null
        );

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
    }
}
