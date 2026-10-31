package br.edu.posback.cotacaocompra.controller;

import br.edu.posback.cotacaocompra.dto.CompraRequestDTO;
import br.edu.posback.cotacaocompra.dto.CompraResponseDTO;
import br.edu.posback.cotacaocompra.service.CompraService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/compras")
@RequiredArgsConstructor
@Slf4j
public class CompraController {

    private final CompraService compraService;

    @PostMapping("/simular")
    public ResponseEntity<CompraResponseDTO> simularCompra(@Valid @RequestBody CompraRequestDTO request) {
        log.info("POST /compras/simular - Simulando compra para cliente {}", request.getClienteId());
        CompraResponseDTO response = compraService.simularCompra(request);
        return ResponseEntity.ok(response);
    }

    @PostMapping
    public ResponseEntity<CompraResponseDTO> registrarCompra(@Valid @RequestBody CompraRequestDTO request) {
        log.info("POST /compras - Registrando compra para cliente {}", request.getClienteId());
        CompraResponseDTO response = compraService.registrarCompra(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
}
