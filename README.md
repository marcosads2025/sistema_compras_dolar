# Sistema de Cotação de Compras

API REST em Java/Spring Boot para simular e registrar compras em dólar, convertendo valores USD → BRL com a cotação do dia, taxa de serviço e tributo simulado, com limite mensal por cliente.

A cotação é obtida em tempo real da API pública [AwesomeAPI](https://economia.awesomeapi.com.br) (`GET /json/last/USD-BRL`), consumida com OpenFeign.

## Stack

- **Java 17**
- **Spring Boot 3.2.11**
- **Spring Data JPA** — persistência de dados
- **H2 Database** — banco em memória (`jdbc:h2:mem:testdb`)
- **Spring Validation** — validação de entrada
- **OpenFeign** — cliente HTTP declarativo para a AwesomeAPI
- **Lombok** — redução de código boilerplate
- **Maven** — gerenciamento de dependências e build

## Como rodar

### Pré-requisitos

- Java 17 ou superior
- Maven 3.6+ (ou use o wrapper `./mvnw`, já incluído no repositório)
- Acesso à internet (a aplicação consulta a cotação na AwesomeAPI a cada compra)

### Local

```bash
# Clone o repositório
git clone https://github.com/marcosads2025/sistema_compras_dolar.git
cd sistema_compras_dolar

# Execute com o Maven Wrapper
./mvnw spring-boot:run

# Ou empacote e execute o jar
./mvnw clean package
java -jar target/cotacao-compra-0.0.1-SNAPSHOT.jar
```

A aplicação inicia na porta `8080`.

### Com Docker

```bash
docker build -t cotacao-compra .
docker run -p 8080:8080 cotacao-compra
```

> O projeto usa H2 em memória, por isso não há `docker-compose.yml` com banco de dados: os dados existem apenas enquanto a aplicação está em execução.

### Console H2

- URL: http://localhost:8080/h2-console
- JDBC URL: `jdbc:h2:mem:testdb`
- Usuário: `sa`
- Senha: (deixar em branco)

## Endpoints

| Método | Endpoint | Descrição |
| ------ | -------- | --------- |
| POST | `/compras/simular` | Simula uma compra sem persistir no banco |
| POST | `/compras` | Registra uma compra no banco (201 Created) |
| GET | `/clientes/{id}/compras` | Lista todas as compras de um cliente |
| GET | `/clientes/{id}/limite` | Consulta o limite mensal disponível do cliente |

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

Registra uma compra no banco. Corpo igual ao da simulação.

**Resposta (201 Created):** igual à simulação, com `id` e `dataCompra` preenchidos.

### GET /clientes/{id}/compras

Lista todas as compras de um cliente.

```bash
curl http://localhost:8080/clientes/550e8400-e29b-41d4-a716-446655440001/compras
```

### GET /clientes/{id}/limite

Consulta o limite mensal disponível do cliente.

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

## Regras de negócio

### Conversão de câmbio

```
valorConvertido = valorUSD × cotacao
```

### Taxa de serviço progressiva

- Compras < 100 USD: taxa de 5% sobre o valor convertido
- Compras ≥ 100 USD: taxa de 2% sobre o valor convertido

### Tributo simulado

```
tributo = 10% sobre o valor convertido
```

### Valor final

```
valorFinal = valorConvertido + taxaServico + tributoSimulado
```

### Limite mensal

- Limite de R$ 10.000,00 por cliente por mês
- Soma das compras do mês + nova compra ≤ R$ 10.000,00
- Se excedido, a API retorna `422` (`LimiteMensalExcedidoException`)

## Exemplo de cálculo

**Entrada:** US$ 200,00 | Cotação: 5,40

1. **Conversão:** 200 × 5,40 = R$ 1.080,00
2. **Taxa:** 200 ≥ 100 → 2% de 1.080 = R$ 21,60
3. **Tributo:** 10% de 1.080 = R$ 108,00
4. **Final:** 1.080 + 21,60 + 108 = R$ 1.209,60

## Clientes de teste

O sistema inicia com 2 clientes pré-cadastrados (via `src/main/resources/data.sql`):

| ID | Nome | Email |
|----|------|-------|
| 550e8400-e29b-41d4-a716-446655440001 | João Silva | joao.silva@email.com |
| 550e8400-e29b-41d4-a716-446655440002 | Maria Santos | maria.santos@email.com |

## Tratamento de erros

| Status HTTP | Causa | Exceção |
|-------------|-------|---------|
| 400 | Validação `@Valid` falhou | MethodArgumentNotValidException |
| 404 | Cliente não encontrado | ClienteNaoEncontradoException |
| 422 | Limite mensal excedido | LimiteMensalExcedidoException |
| 422 | Cotação inválida | CotacaoInvalidaException |
| 503 | API AwesomeAPI indisponível | CotacaoIndisponivelException |
| 504 | Timeout do Feign | FeignException |

## Testes

```bash
./mvnw test
```

Hoje o projeto conta apenas com o teste padrão gerado pelo Spring Initializr:

- `SistemaComprasApplicationTests` (`src/test/java/com/aula/pos/sistema_compras/`) — `contextLoads()`, que verifica se o contexto da aplicação sobe.

Não há testes de controller, service ou integração. Ampliar a cobertura de testes é um dos próximos passos do projeto.

## Documentação complementar

- [`DOCUMENTACAO.md`](DOCUMENTACAO.md) — documentação detalhada do projeto
- [`postman-collection.json`](postman-collection.json) — coleção do Postman com as requisições da API
- [`api-testes.http`](api-testes.http) — requisições prontas para executar no VS Code (extensão REST Client) ou no IntelliJ

## Estrutura do projeto

```
src/main/java/br/edu/posback/cotacaocompra/
├── controller/     # REST Controllers (ClienteController, CompraController)
├── service/        # Regras de negócio (CompraService, CotacaoService)
├── repository/     # Acesso a dados com Spring Data JPA
├── entity/         # Entidades JPA (Cliente, Compra)
├── dto/            # Data Transfer Objects
├── client/         # Cliente Feign da AwesomeAPI
├── exception/      # Exceções customizadas e GlobalExceptionHandler
└── config/         # Configuração do Feign
```

## Integração contínua

O workflow [`.github/workflows/ci.yml`](.github/workflows/ci.yml) executa `mvn -B test` com JDK 17 a cada push e pull request para a branch `main`.

## Licença

Projeto desenvolvido para fins acadêmicos.
