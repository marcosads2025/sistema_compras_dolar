package br.edu.posback.cotacaocompra.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CompraRequestDTO {

    @NotNull(message = "Valor em USD é obrigatório")
    @DecimalMin(value = "0.01", message = "Valor em USD deve ser maior que zero")
    private BigDecimal valorUSD;

    @NotNull(message = "ID do cliente é obrigatório")
    private UUID clienteId;
}
