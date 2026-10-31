package br.edu.posback.cotacaocompra.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "compras")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Compra {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;

    @Column(name = "valor_usd", precision = 19, scale = 2, nullable = false)
    private BigDecimal valorUSD;

    @Column(name = "cotacao_utilizada", precision = 19, scale = 2, nullable = false)
    private BigDecimal cotacaoUtilizada;

    @Column(name = "valor_convertido", precision = 19, scale = 2, nullable = false)
    private BigDecimal valorConvertido;

    @Column(name = "taxa_servico", precision = 19, scale = 2, nullable = false)
    private BigDecimal taxaServico;

    @Column(name = "tributo_simulado", precision = 19, scale = 2, nullable = false)
    private BigDecimal tributoSimulado;

    @Column(name = "valor_final_brl", precision = 19, scale = 2, nullable = false)
    private BigDecimal valorFinalBRL;

    @Column(name = "data_cotacao", nullable = false)
    private LocalDate dataCotacao;

    @Column(name = "data_compra", nullable = false)
    private LocalDateTime dataCompra;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cliente_id", nullable = false)
    private Cliente cliente;
}
