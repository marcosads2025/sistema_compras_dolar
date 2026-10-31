package br.edu.posback.cotacaocompra.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class LimiteMensalDTO {

    private BigDecimal totalUtilizado;
    private BigDecimal saldoDisponivel;
    private BigDecimal limiteTotal;
}
