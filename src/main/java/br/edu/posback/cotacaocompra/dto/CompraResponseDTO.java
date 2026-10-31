package br.edu.posback.cotacaocompra.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CompraResponseDTO {

    private UUID id;
    private BigDecimal valorUSD;
    private BigDecimal cotacaoUtilizada;
    private BigDecimal valorConvertido;
    private BigDecimal taxaServico;
    private BigDecimal tributoSimulado;
    private BigDecimal valorFinalBRL;
    private LocalDate dataCotacao;
    private LocalDateTime dataCompra;
    private UUID clienteId;
}
