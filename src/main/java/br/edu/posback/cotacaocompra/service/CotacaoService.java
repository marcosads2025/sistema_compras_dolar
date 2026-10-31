package br.edu.posback.cotacaocompra.service;

import br.edu.posback.cotacaocompra.client.CotacaoClient;
import br.edu.posback.cotacaocompra.dto.CotacaoDTO;
import br.edu.posback.cotacaocompra.dto.CotacaoResponseDTO;
import br.edu.posback.cotacaocompra.exception.CotacaoIndisponivelException;
import br.edu.posback.cotacaocompra.exception.CotacaoInvalidaException;
import br.edu.posback.cotacaocompra.exception.RespostaInvalidaException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

@Service
@RequiredArgsConstructor
@Slf4j
public class CotacaoService {

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final CotacaoClient cotacaoClient;

    public CotacaoDTO obterCotacaoAtual() {
        try {
            log.info("Buscando cotação USD-BRL na AwesomeAPI");
            CotacaoResponseDTO response = cotacaoClient.obterCotacao();

            if (response == null || response.getUsdBRL() == null) {
                throw new RespostaInvalidaException("Resposta da API está nula ou mal formatada");
            }

            CotacaoResponseDTO.USDBRL usdBRL = response.getUsdBRL();
            String ask = usdBRL.getAsk();
            String createDate = usdBRL.getCreateDate();

            // Validação: ask não vazio
            if (ask == null || ask.trim().isEmpty()) {
                throw new RespostaInvalidaException("Campo 'ask' não está presente na resposta da API");
            }

            // Validação: parse de String para BigDecimal
            BigDecimal valorCotacao;
            try {
                valorCotacao = new BigDecimal(ask.replace(",", "."));
            } catch (NumberFormatException e) {
                throw new RespostaInvalidaException("Não foi possível converter 'ask' para BigDecimal: " + ask, e);
            }

            // Validação: cotação > 0
            if (valorCotacao.compareTo(BigDecimal.ZERO) <= 0) {
                throw new CotacaoInvalidaException("Cotação deve ser maior que zero. Valor recebido: " + valorCotacao);
            }

            // Validação: create_date presente
            if (createDate == null || createDate.trim().isEmpty()) {
                throw new RespostaInvalidaException("Campo 'create_date' não está presente na resposta da API");
            }

            // Parse de create_date para LocalDate
            LocalDate dataCotacao;
            try {
                dataCotacao = LocalDate.parse(createDate, DATE_FORMATTER);
            } catch (Exception e) {
                throw new RespostaInvalidaException("Não foi possível converter 'create_date' para LocalDate: " + createDate, e);
            }

            log.info("Cotação obtida com sucesso: {} na data {}", valorCotacao, dataCotacao);
            return new CotacaoDTO(valorCotacao, dataCotacao);

        } catch (RespostaInvalidaException | CotacaoInvalidaException e) {
            log.error("Erro ao processar cotação: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("Erro de comunicação com a API de cotação", e);
            throw new CotacaoIndisponivelException("Serviço de cotação indisponível no momento", e);
        }
    }
}
