package br.edu.posback.cotacaocompra.client;

import br.edu.posback.cotacaocompra.dto.CotacaoResponseDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;

@FeignClient(name = "cotacao-client", url = "https://economia.awesomeapi.com.br")
public interface CotacaoClient {

    @GetMapping("/json/last/USD-BRL")
    CotacaoResponseDTO obterCotacao();
}
