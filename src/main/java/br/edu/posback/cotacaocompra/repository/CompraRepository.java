package br.edu.posback.cotacaocompra.repository;

import br.edu.posback.cotacaocompra.entity.Compra;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

@Repository
public interface CompraRepository extends JpaRepository<Compra, UUID> {

    @Query("SELECT COALESCE(SUM(c.valorFinalBRL), 0) FROM Compra c " +
           "WHERE c.cliente.id = :clienteId " +
           "AND YEAR(c.dataCompra) = :ano " +
           "AND MONTH(c.dataCompra) = :mes")
    BigDecimal somarValorFinalPorClienteEMes(@Param("clienteId") UUID clienteId,
                                             @Param("ano") int ano,
                                             @Param("mes") int mes);
}
