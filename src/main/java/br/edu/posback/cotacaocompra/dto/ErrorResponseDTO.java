package br.edu.posback.cotacaocompra.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ErrorResponseDTO {

    private LocalDateTime dataHora;
    private Integer status;
    private String erro;
    private String mensagem;
    private List<String> detalhes;
}
