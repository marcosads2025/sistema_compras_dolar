# Sistema de Cotação de Compras

Sistema Spring Boot para cálculo de conversão de câmbio USD-BRL com taxas de serviço e tributos, integrado à API AwesomeAPI.

## Tecnologias

- **Java 17**
- **Spring Boot 3.2.5**
- **Spring Data JPA** - Persistência de dados
- **H2 Database** - Banco em memória
- **Spring Validation** - Validação de entrada
- **OpenFeign** - Cliente HTTP declarativo
- **Lombok** - Redução de código boilerplate
- **Maven** - Gerenciamento de dependências

## Como Rodar

### Pré-requisitos
- Java 17 ou superior
- Maven 3.6+

### Execução

```bash
# Clone o repositório
git clone <link-do-repositorio>
cd sistema_compras

# Execute com Maven
./mvnw spring-boot:run

# Ou empacote e execute
./mvnw clean package
java -jar target/cotacao-compra-0.0.1-SNAPSHOT.jar
```

A aplicação iniciará na porta `8080`.

## Acesso ao H2 Console

- URL: http://localhost:8080/h2-console
- JDBC URL: `jdbc:h2:mem:testdb`
- User: `sa`
- Password: (deixar em branco)

## Endpoints

### POST /compras/simular
Simula uma compra sem persistir no banco.

```bash
curl -X POST http://localhost:8080/compras/simular \
  -H "Content-Type: application/json" \
  -d '{
    "valorUSD": 200.00,
    "clienteId": "550e8400-e29b-41d4-a716-446655440001"
  }'
```

**Resposta (200 OK):**
```json
{
  "id": null,
  "valorUSD": 200.00,
  "cotacaoUtilizada": 5.40,
  "valorConvertido": 1080.00,
  "taxaServico": 21.60,
  "tributoSimulado": 108.00,
  "valorFinalBRL": 1209.60,
  "dataCotacao": "2026-10-30",
  "dataCompra": null,
  "clienteId": "550e8400-e29b-41d4-a716-446655440001"
}
```

### POST /compras
Registra uma compra no banco.

```bash
curl -X POST http://localhost:8080/compras \
  -H "Content-Type: application/json" \
  -d '{
    "valorUSD": 200.00,
    "clienteId": "550e8400-e29b-41d4-a716-446655440001"
  }'
```

**Resposta (201 Created):**
```json
{
  "id": "123e4567-e89b-12d3-a456-426614174000",
  "valorUSD": 200.00,
  "cotacaoUtilizada": 5.40,
  "valorConvertido": 1080.00,
  "taxaServico": 21.60,
  "tributoSimulado": 108.00,
  "valorFinalBRL": 1209.60,
  "dataCotacao": "2026-10-30",
  "dataCompra": "2026-10-30T19:30:00",
  "clienteId": "550e8400-e29b-41d4-a716-446655440001"
}
```

### GET /clientes/{id}/compras
Lista todas compras de um cliente.

```bash
curl http://localhost:8080/clientes/550e8400-e29b-41d4-a716-446655440001/compras
```

**Resposta (200 OK):**
```json
[
  {
    "id": "123e4567-e89b-12d3-a456-426614174000",
    "valorUSD": 200.00,
    "cotacaoUtilizada": 5.40,
    "valorConvertido": 1080.00,
    "taxaServico": 21.60,
    "tributoSimulado": 108.00,
    "valorFinalBRL": 1209.60,
    "dataCotacao": "2026-10-30",
    "dataCompra": "2026-10-30T19:30:00",
    "clienteId": "550e8400-e29b-41d4-a716-446655440001"
  }
]
```

### GET /clientes/{id}/limite
Consulta limite mensal disponível.

```bash
curl http://localhost:8080/clientes/550e8400-e29b-41d4-a716-446655440001/limite
```

**Resposta (200 OK):**
```json
{
  "totalUtilizado": 1209.60,
  "saldoDisponivel": 8790.40,
  "limiteTotal": 10000.00
}
```

## Regras de Negócio Implementadas

### RN02: Conversão de Câmbio
```
valorConvertido = valorUSD × cotacao
```

### RN03: Taxa de Serviço Progressiva
- Compras < 100 USD: taxa de 5% sobre valorConvertido
- Compras ≥ 100 USD: taxa de 2% sobre valorConvertido

### RN04: Tributo Simulado
```
tributo = 10% sobre valorConvertido
```

### RN05: Valor Final
```
valorFinal = valorConvertido + taxaServico + tributoSimulado
```

### RN06: Limite Mensal
- Limite: R$ 10.000,00 por cliente por mês
- Soma das compras do mês + nova compra ≤ R$ 10.000,00
- Se excedido, lança `LimiteMensalExcedidoException` (422)

## Exemplo de Cálculo

**Entrada:** US$ 200,00 | Cotação: 5,40

**Cálculo:**
1. **Conversão (RN02):** 200 × 5,40 = R$ 1.080,00
2. **Taxa (RN03):** 200 ≥ 100 → 2% de 1.080 = R$ 21,60
3. **Tributo (RN04):** 10% de 1.080 = R$ 108,00
4. **Final (RN05):** 1.080 + 21,60 + 108 = R$ 1.209,60

**Resultado:** R$ 1.209,60

## Clientes de Teste

O sistema inicia com 2 clientes pré-cadastrados:

| ID | Nome | Email |
|----|------|-------|
| 550e8400-e29b-41d4-a716-446655440001 | João Silva | joao.silva@email.com |
| 550e8400-e29b-41d4-a716-446655440002 | Maria Santos | maria.santos@email.com |

## Tratamento de Erros

| Status HTTP | Causa | Exceção |
|-------------|-------|---------|
| 400 | Validação @Valid falhou | MethodArgumentNotValidException |
| 404 | Cliente não encontrado | ClienteNaoEncontradoException |
| 422 | Limite mensal excedido | LimiteMensalExcedidoException |
| 422 | Cotação inválida | CotacaoInvalidaException |
| 503 | API AwesomeAPI indisponível | CotacaoIndisponivelException |
| 504 | Timeout Feign | FeignException (status -1) |

## Estrutura do Projeto

```
br.edu.posback.cotacaocompra/
├── controller/     # REST Controllers
├── service/        # Regras de negócio
├── repository/     # Acesso a dados (JPA)
├── entity/         # Entidades JPA
├── dto/            # Data Transfer Objects
├── client/         # Clientes Feign
├── exception/      # Exceções customizadas
└── config/         # Configurações adicionais
```

## Próximos Passos

1. **Subir no GitHub**
   ```bash
   git init
   git add .
   git commit -m "Implementação do sistema de cotação de compras"
   git branch -M main
   git remote add origin <link-do-repositorio>
   git push -u origin main
   ```

2. **Enviar e-mail conforme enunciado**
   - Assunto: Entrega do Sistema de Cotação de Compras
   - Conteúdo: Link do repositório + instruções de execução

## Licença

Este projeto foi desenvolvido para fins acadêmicos.
