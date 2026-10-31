package br.edu.posback.cotacaocompra.controller;

import br.edu.posback.cotacaocompra.dto.CompraResponseDTO;
import br.edu.posback.cotacaocompra.dto.LimiteMensalDTO;
import br.edu.posback.cotacaocompra.service.CompraService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/clientes")
@RequiredArgsConstructor
@Slf4j
public class ClienteController {

    private final CompraService compraService;

    @GetMapping("/{id}/compras")
    public ResponseEntity<List<CompraResponseDTO>> consultarComprasPorCliente(@PathVariable UUID id) {
        log.info("GET /clientes/{}/compras - Consultando compras do cliente", id);
        List<CompraResponseDTO> compras = compraService.consultarComprasPorCliente(id);
        return ResponseEntity.ok(compras);
    }

    @GetMapping("/{id}/limite")
    public ResponseEntity<LimiteMensalDTO> consultarLimiteMensal(@PathVariable UUID id) {
        log.info("GET /clientes/{}/limite - Consultando limite mensal do cliente", id);
        LimiteMensalDTO limite = compraService.consultarLimiteMensal(id);
        return ResponseEntity.ok(limite);
    }
}
