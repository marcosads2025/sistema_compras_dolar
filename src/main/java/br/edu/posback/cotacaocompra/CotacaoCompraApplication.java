package br.edu.posback.cotacaocompra;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication
@EnableFeignClients
public class CotacaoCompraApplication {
    public static void main(String[] args) {
        SpringApplication.run(CotacaoCompraApplication.class, args);
    }
}