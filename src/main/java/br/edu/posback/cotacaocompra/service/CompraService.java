package br.edu.posback.cotacaocompra.service;

import br.edu.posback.cotacaocompra.dto.CompraRequestDTO;
import br.edu.posback.cotacaocompra.dto.CompraResponseDTO;
import br.edu.posback.cotacaocompra.dto.CotacaoDTO;
import br.edu.posback.cotacaocompra.dto.LimiteMensalDTO;
import br.edu.posback.cotacaocompra.entity.Cliente;
import br.edu.posback.cotacaocompra.entity.Compra;
import br.edu.posback.cotacaocompra.exception.ClienteNaoEncontradoException;
import br.edu.posback.cotacaocompra.exception.LimiteMensalExcedidoException;
import br.edu.posback.cotacaocompra.repository.ClienteRepository;
import br.edu.posback.cotacaocompra.repository.CompraRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class CompraService {

    private static final BigDecimal LIMITE_MENSAL_BRL = new BigDecimal("10000.00");
    private static final BigDecimal TAXA_ALTA = new BigDecimal("0.05"); // 5%
    private static final BigDecimal TAXA_BAIXA = new BigDecimal("0.02"); // 2%
    private static final BigDecimal TRIBUTO = new BigDecimal("0.10"); // 10%
    private static final BigDecimal LIMITE_TAXA_USD = new BigDecimal("100.00");

    private final CompraRepository compraRepository;
    private final ClienteRepository clienteRepository;
    private final CotacaoService cotacaoService;

    public CompraResponseDTO simularCompra(CompraRequestDTO request) {
        log.info("Simulando compra para cliente {} com valor USD {}", request.getClienteId(), request.getValorUSD());

        CotacaoDTO cotacaoDTO = cotacaoService.obterCotacaoAtual();
        BigDecimal cotacao = cotacaoDTO.getValorCotacao();
        LocalDate dataCotacao = cotacaoDTO.getDataCotacao();

        return calcularCompra(request.getValorUSD(), cotacao, dataCotacao, request.getClienteId());
    }

    @Transactional
    public CompraResponseDTO registrarCompra(CompraRequestDTO request) {
        log.info("Registrando compra para cliente {} com valor USD {}", request.getClienteId(), request.getValorUSD());

        Cliente cliente = clienteRepository.findById(request.getClienteId())
                .orElseThrow(() -> new ClienteNaoEncontradoException("Cliente não encontrado: " + request.getClienteId()));

        CotacaoDTO cotacaoDTO = cotacaoService.obterCotacaoAtual();
        BigDecimal cotacao = cotacaoDTO.getValorCotacao();
        LocalDate dataCotacao = cotacaoDTO.getDataCotacao();

        CompraResponseDTO responseDTO = calcularCompra(request.getValorUSD(), cotacao, dataCotacao, request.getClienteId());

        // RN06: Validar limite mensal
        validarLimiteMensal(request.getClienteId(), responseDTO.getValorFinalBRL());

        LocalDateTime agora = LocalDateTime.now();

        Compra compra = new Compra();
        compra.setValorUSD(request.getValorUSD());
        compra.setCotacaoUtilizada(cotacao);
        compra.setValorConvertido(responseDTO.getValorConvertido());
        compra.setTaxaServico(responseDTO.getTaxaServico());
        compra.setTributoSimulado(responseDTO.getTributoSimulado());
        compra.setValorFinalBRL(responseDTO.getValorFinalBRL());
        compra.setDataCotacao(dataCotacao);
        compra.setDataCompra(agora);
        compra.setCliente(cliente);

        Compra compraSalva = compraRepository.save(compra);
        log.info("Compra registrada com sucesso: {}", compraSalva.getId());

        return new CompraResponseDTO(
                compraSalva.getId(),
                compraSalva.getValorUSD(),
                compraSalva.getCotacaoUtilizada(),
                compraSalva.getValorConvertido(),
                compraSalva.getTaxaServico(),
                compraSalva.getTributoSimulado(),
                compraSalva.getValorFinalBRL(),
                compraSalva.getDataCotacao(),
                compraSalva.getDataCompra(),
                compraSalva.getCliente().getId()
        );
    }

    public List<CompraResponseDTO> consultarComprasPorCliente(UUID clienteId) {
        log.info("Consultando compras do cliente {}", clienteId);

        Cliente cliente = clienteRepository.findById(clienteId)
                .orElseThrow(() -> new ClienteNaoEncontradoException("Cliente não encontrado: " + clienteId));

        List<Compra> compras = compraRepository.findAll().stream()
                .filter(c -> c.getCliente().getId().equals(clienteId))
                .collect(Collectors.toList());

        return compras.stream()
                .map(c -> new CompraResponseDTO(
                        c.getId(),
                        c.getValorUSD(),
                        c.getCotacaoUtilizada(),
                        c.getValorConvertido(),
                        c.getTaxaServico(),
                        c.getTributoSimulado(),
                        c.getValorFinalBRL(),
                        c.getDataCotacao(),
                        c.getDataCompra(),
                        c.getCliente().getId()
                ))
                .collect(Collectors.toList());
    }

    public LimiteMensalDTO consultarLimiteMensal(UUID clienteId) {
        log.info("Consultando limite mensal do cliente {}", clienteId);

        clienteRepository.findById(clienteId)
                .orElseThrow(() -> new ClienteNaoEncontradoException("Cliente não encontrado: " + clienteId));

        LocalDateTime agora = LocalDateTime.now();
        int ano = agora.getYear();
        int mes = agora.getMonthValue();

        BigDecimal totalGasto = compraRepository.somarValorFinalPorClienteEMes(clienteId, ano, mes);
        BigDecimal disponivel = LIMITE_MENSAL_BRL.subtract(totalGasto);

        log.info("Total gasto no mês: {}, Disponível: {}", totalGasto, disponivel);
        return new LimiteMensalDTO(totalGasto, disponivel, LIMITE_MENSAL_BRL);
    }

    private CompraResponseDTO calcularCompra(BigDecimal valorUSD, BigDecimal cotacao, LocalDate dataCotacao, UUID clienteId) {
        // RN02: valorConvertido = valorUSD × cotacao
        BigDecimal valorConvertido = valorUSD.multiply(cotacao)
                .setScale(2, RoundingMode.HALF_UP);

        // RN03: taxa < 100 USD → 5% | ≥ 100 USD → 2% sobre valorConvertido
        BigDecimal taxaPercentual = valorUSD.compareTo(LIMITE_TAXA_USD) < 0 ? TAXA_ALTA : TAXA_BAIXA;
        BigDecimal taxaServico = valorConvertido.multiply(taxaPercentual)
                .setScale(2, RoundingMode.HALF_UP);

        // RN04: tributo 10% sobre valorConvertido
        BigDecimal tributoSimulado = valorConvertido.multiply(TRIBUTO)
                .setScale(2, RoundingMode.HALF_UP);

        // RN05: valorFinal = convertido + taxa + tributo
        BigDecimal valorFinalBRL = valorConvertido
                .add(taxaServico)
                .add(tributoSimulado)
                .setScale(2, RoundingMode.HALF_UP);

        return new CompraResponseDTO(
                null,
                valorUSD,
                cotacao,
                valorConvertido,
                taxaServico,
                tributoSimulado,
                valorFinalBRL,
                dataCotacao,
                null,
                clienteId
        );
    }

    private void validarLimiteMensal(UUID clienteId, BigDecimal valorNovaCompra) {
        LocalDateTime agora = LocalDateTime.now();
        int ano = agora.getYear();
        int mes = agora.getMonthValue();

        BigDecimal totalGasto = compraRepository.somarValorFinalPorClienteEMes(clienteId, ano, mes);
        BigDecimal totalComNovaCompra = totalGasto.add(valorNovaCompra);

        // RN06: soma do mês + nova compra ≤ 10.000 BRL
        if (totalComNovaCompra.compareTo(LIMITE_MENSAL_BRL) > 0) {
            throw new LimiteMensalExcedidoException(
                    String.format("Limite mensal excedido. Total atual: R$ %s, Nova compra: R$ %s, Limite: R$ %s",
                            totalGasto, valorNovaCompra, LIMITE_MENSAL_BRL)
            );
        }
    }
}
