# Documentação do Sistema de Cotação de Compras

## 📋 Visão Geral

Sistema de gerenciamento de compras internacionais em USD com conversão automática para BRL utilizando cotação em tempo real. O sistema calcula taxas de serviço, tributos e controla limites mensais de gastos por cliente.

### Funcionalidades Principais

- **Simulação de Compras**: Calcula valores convertidos, taxas e tributos sem persistir dados
- **Registro de Compras**: Persiste compras no banco de dados com validação de limite mensal
- **Consulta de Compras**: Lista todas as compras de um cliente específico
- **Consulta de Limite Mensal**: Verifica o saldo disponível para compras no mês atual
- **Cotação em Tempo Real**: Integração com AwesomeAPI para obter cotação USD-BRL atualizada

---

## 🏗️ Arquitetura e Tecnologias

### Stack Tecnológica

- **Java 17**
- **Spring Boot 3.2.11**
- **Spring Data JPA** - Persistência de dados
- **H2 Database** - Banco de dados em memória
- **Spring Cloud OpenFeign** - Cliente HTTP para integração com API externa
- **Lombok** - Redução de código boilerplate
- **Bean Validation** - Validação de dados de entrada
- **Maven** - Gerenciamento de dependências

### Padrões Arquiteturais

- **REST API** - Interface via endpoints HTTP
- **Camadas**: Controller → Service → Repository → Entity
- **DTO (Data Transfer Object)** - Separação entre entidades de domínio e API
- **Exception Handling Global** - Tratamento centralizado de erros

---

## 📁 Estrutura do Projeto

```
src/main/java/br/edu/posback/cotacaocompra/
├── CotacaoCompraApplication.java    # Classe principal da aplicação
├── client/
│   └── CotacaoClient.java           # Cliente Feign para API de cotação
├── config/
│   └── FeignConfig.java             # Configuração do Feign
├── controller/
│   ├── CompraController.java        # Endpoints de compras
│   └── ClienteController.java       # Endpoints de clientes
├── dto/
│   ├── CompraRequestDTO.java        # DTO de requisição de compra
│   ├── CompraResponseDTO.java       # DTO de resposta de compra
│   ├── CotacaoDTO.java               # DTO de cotação simplificado
│   ├── CotacaoResponseDTO.java      # DTO de resposta da API externa
│   ├── LimiteMensalDTO.java         # DTO de limite mensal
│   └── ErrorResponseDTO.java        # DTO de erro padronizado
├── entity/
│   ├── Cliente.java                 # Entidade Cliente
│   └── Compra.java                  # Entidade Compra
├── exception/
│   ├── ClienteNaoEncontradoException.java
│   ├── CotacaoIndisponivelException.java
│   ├── CotacaoInvalidaException.java
│   ├── LimiteMensalExcedidoException.java
│   ├── RespostaInvalidaException.java
│   └── GlobalExceptionHandler.java  # Tratamento global de exceções
├── repository/
│   ├── ClienteRepository.java       # Repositório JPA de Cliente
│   └── CompraRepository.java        # Repositório JPA de Compra
└── service/
    ├── CompraService.java           # Lógica de negócio de compras
    └── CotacaoService.java          # Lógica de obtenção de cotação
```

---

## 🔧 Detalhamento das Classes

### 1. CotacaoCompraApplication.java

**Pacote**: `br.edu.posback.cotacaocompra`

**Responsabilidade**: Classe principal que inicializa a aplicação Spring Boot.

**Anotações**:
- `@SpringBootApplication`: Habilita auto-configuração, component scan e configuração automática
- `@EnableFeignClients`: Habilita o uso de clientes Feign para chamadas HTTP

---

### 2. CotacaoClient.java

**Pacote**: `br.edu.posback.cotacaocompra.client`

**Responsabilidade**: Interface Feign para consumo da API AwesomeAPI de cotação USD-BRL.

**Endpoint**: `https://economia.awesomeapi.com.br/json/last/USD-BRL`

**Métodos**:
- `obterCotacao()`: Faz GET para obter última cotação USD-BRL

**Retorno**: `CotacaoResponseDTO` contendo dados da cotação (ask, bid, create_date, etc.)

---

### 3. FeignConfig.java

**Pacote**: `br.edu.posback.cotacaocompra.config`

**Responsabilidade**: Classe de configuração do Feign (configurações atuais estão no `application.properties`).

**Configurações via properties**:
- `connectTimeout`: 5000ms
- `readTimeout`: 5000ms
- `loggerLevel`: BASIC

---

### 4. CompraController.java

**Pacote**: `br.edu.posback.cotacaocompra.controller`

**Responsabilidade**: Expõe endpoints REST para operações de compra.

**Endpoints**:

#### POST /compras/simular
- **Descrição**: Simula uma compra sem persistir no banco
- **Request Body**: `CompraRequestDTO` (valorUSD, clienteId)
- **Response**: `CompraResponseDTO` com cálculos de conversão, taxas e tributos
- **Status**: 200 OK

#### POST /compras
- **Descrição**: Registra uma compra no banco de dados
- **Request Body**: `CompraRequestDTO` (valorUSD, clienteId)
- **Response**: `CompraResponseDTO` com dados da compra registrada
- **Status**: 201 CREATED
- **Validações**: Cliente deve existir, limite mensal não pode ser excedido

---

### 5. ClienteController.java

**Pacote**: `br.edu.posback.cotacaocompra.controller`

**Responsabilidade**: Expõe endpoints REST para consultas de cliente.

**Endpoints**:

#### GET /clientes/{id}/compras
- **Descrição**: Lista todas as compras de um cliente
- **Path Variable**: `id` (UUID do cliente)
- **Response**: `List<CompraResponseDTO>`
- **Status**: 200 OK ou 404 se cliente não encontrado

#### GET /clientes/{id}/limite
- **Descrição**: Consulta o limite mensal de compras do cliente
- **Path Variable**: `id` (UUID do cliente)
- **Response**: `LimiteMensalDTO` (totalUtilizado, saldoDisponivel, limiteTotal)
- **Status**: 200 OK ou 404 se cliente não encontrado

---

### 6. CompraService.java

**Pacote**: `br.edu.posback.cotacaocompra.service`

**Responsabilidade**: Contém toda a lógica de negócio relacionada a compras.

**Constantes**:
- `LIMITE_MENSAL_BRL`: R$ 10.000,00
- `TAXA_ALTA`: 5% (para compras < USD 100)
- `TAXA_BAIXA`: 2% (para compras >= USD 100)
- `TRIBUTO`: 10% sobre valor convertido
- `LIMITE_TAXA_USD`: USD 100 (limite para definir taxa alta/baixa)

**Métodos**:

#### simularCompra(CompraRequestDTO)
- Obtém cotação atual via `CotacaoService`
- Calcula valores sem persistir
- Retorna `CompraResponseDTO`

#### registrarCompra(CompraRequestDTO)
- Valida existência do cliente
- Obtém cotação atual
- Calcula valores
- Valida limite mensal (RN06)
- Persiste compra no banco
- Retorna `CompraResponseDTO` com ID gerado
- **@Transactional**: Garante atomicidade da operação

#### consultarComprasPorCliente(UUID)
- Valida existência do cliente
- Busca todas as compras do cliente
- Converte entidades para DTOs
- Retorna lista de `CompraResponseDTO`

#### consultarLimiteMensal(UUID)
- Valida existência do cliente
- Soma todos os gastos do mês atual via query customizada
- Calcula saldo disponível (limite - total gasto)
- Retorna `LimiteMensalDTO`

#### calcularCompra(BigDecimal, BigDecimal, LocalDate, UUID)
- **RN02**: valorConvertido = valorUSD × cotacao
- **RN03**: taxa = 5% se valorUSD < 100, senão 2% sobre valorConvertido
- **RN04**: tributo = 10% sobre valorConvertido
- **RN05**: valorFinal = valorConvertido + taxa + tributo
- Retorna `CompraResponseDTO`

#### validarLimiteMensal(UUID, BigDecimal)
- Soma gastos do mês atual
- Adiciona valor da nova compra
- Valida se total <= R$ 10.000,00
- Lança `LimiteMensalExcedidoException` se excedido

---

### 7. CotacaoService.java

**Pacote**: `br.edu.posback.cotacaocompra.service`

**Responsabilidade**: Obtém e valida cotação USD-BRL da API externa.

**Métodos**:

#### obterCotacaoAtual()
- Chama `CotacaoClient.obterCotacao()`
- Valida se resposta não é nula
- Extrai campo `ask` (valor de venda)
- Converte String para BigDecimal (trata vírgula/ponto)
- Valida se cotação > 0
- Extrai e converte `create_date` para LocalDate
- Retorna `CotacaoDTO` simplificado

**Validações**:
- Resposta não pode ser nula
- Campo `ask` deve estar presente e ser conversível
- Cotação deve ser maior que zero
- Campo `create_date` deve estar presente e ser conversível

**Exceções**:
- `RespostaInvalidaException`: Erro no formato da resposta
- `CotacaoInvalidaException`: Cotação inválida (<= 0)
- `CotacaoIndisponivelException`: Erro de comunicação com API

---

### 8. Cliente.java

**Pacote**: `br.edu.posback.cotacaocompra.entity`

**Responsabilidade**: Entidade JPA que representa um cliente.

**Atributos**:
- `id`: UUID (chave primária)
- `nome`: String (obrigatório, até 100 caracteres)
- `email`: String (obrigatório, único, formato válido, até 100 caracteres)
- `compras`: List<Compra> (relacionamento OneToMany)

**Relacionamentos**:
- `@OneToMany` com `Compra` (um cliente tem muitas compras)
- `cascade = ALL`: Operações em cliente propagam para compras
- `orphanRemoval = true`: Compras sem cliente são removidas

**Métodos auxiliares**:
- `addCompra(Compra)`: Adiciona compra à lista e seta o cliente
- `removeCompra(Compra)`: Remove compra e desvincula cliente

---

### 9. Compra.java

**Pacote**: `br.edu.posback.cotacaocompra.entity`

**Responsabilidade**: Entidade JPA que representa uma compra.

**Atributos**:
- `id`: UUID (chave primária)
- `valorUSD`: BigDecimal (valor original em dólares)
- `cotacaoUtilizada`: BigDecimal (taxa de câmbio usada)
- `valorConvertido`: BigDecimal (valorUSD × cotacao)
- `taxaServico`: BigDecimal (taxa aplicada)
- `tributoSimulado`: BigDecimal (tributo calculado)
- `valorFinalBRL`: BigDecimal (valor total em reais)
- `dataCotacao`: LocalDate (data da cotação)
- `dataCompra`: LocalDateTime (data/hora do registro)
- `cliente`: Cliente (relacionamento ManyToOne)

**Relacionamentos**:
- `@ManyToOne` com `Cliente` (muitas compras pertencem a um cliente)
- `fetch = LAZY`: Carregamento preguiçoso do cliente

---

### 10. ClienteRepository.java

**Pacote**: `br.edu.posback.cotacaocompra.repository`

**Responsabilidade**: Repositório JPA para operações de banco de dados com Cliente.

**Extensão**: `JpaRepository<Cliente, UUID>`

**Métodos herdados**: `findById()`, `findAll()`, `save()`, `delete()`, etc.

---

### 11. CompraRepository.java

**Pacote**: `br.edu.posback.cotacaocompra.repository`

**Responsabilidade**: Repositório JPA para operações de banco de dados com Compra.

**Extensão**: `JpaRepository<Compra, UUID>`

**Métodos customizados**:

#### somarValorFinalPorClienteEMes(UUID, int, int)
- **Query JPQL**: Soma `valorFinalBRL` filtrando por cliente, ano e mês
- **Retorno**: BigDecimal (total gasto no período)
- **Uso**: Validação de limite mensal

---

### 12. DTOs (Data Transfer Objects)

#### CompraRequestDTO
- `valorUSD`: BigDecimal (obrigatório, > 0.01)
- `clienteId`: UUID (obrigatório)

#### CompraResponseDTO
- `id`: UUID
- `valorUSD`: BigDecimal
- `cotacaoUtilizada`: BigDecimal
- `valorConvertido`: BigDecimal
- `taxaServico`: BigDecimal
- `tributoSimulado`: BigDecimal
- `valorFinalBRL`: BigDecimal
- `dataCotacao`: LocalDate
- `dataCompra`: LocalDateTime
- `clienteId`: UUID

#### CotacaoDTO
- `valorCotacao`: BigDecimal
- `dataCotacao`: LocalDate

#### CotacaoResponseDTO
- `usdBRL`: Objeto aninhado com campos da API AwesomeAPI
  - `ask`: Valor de venda
  - `bid`: Valor de compra
  - `create_date`: Data da cotação
  - Outros campos (code, high, low, etc.)

#### LimiteMensalDTO
- `totalUtilizado`: BigDecimal
- `saldoDisponivel`: BigDecimal
- `limiteTotal`: BigDecimal

#### ErrorResponseDTO
- `timestamp`: LocalDateTime
- `status`: Integer (HTTP status)
- `error`: String (tipo do erro)
- `message`: String (descrição detalhada)
- `details`: List<String> (detalhes adicionais, ex: validações)

---

### 13. Exceções

#### ClienteNaoEncontradoException
- Lançada quando cliente não é encontrado no banco
- HTTP Status: 404 NOT_FOUND

#### LimiteMensalExcedidoException
- Lançada quando soma do mês + nova compra > R$ 10.000
- HTTP Status: 422 UNPROCESSABLE_ENTITY

#### CotacaoInvalidaException
- Lançada quando cotação <= 0
- HTTP Status: 422 UNPROCESSABLE_ENTITY

#### RespostaInvalidaException
- Lançada quando resposta da API está mal formatada
- HTTP Status: 422 UNPROCESSABLE_ENTITY

#### CotacaoIndisponivelException
- Lançada quando erro de comunicação com API
- HTTP Status: 503 SERVICE_UNAVAILABLE

---

### 14. GlobalExceptionHandler.java

**Pacote**: `br.edu.posback.cotacaocompra.exception`

**Responsabilidade**: Tratamento centralizado de exceções da aplicação.

**Anotação**: `@RestControllerAdvice` - Intercepta exceções em todos os controllers

**Handlers**:

#### MethodArgumentNotValidException
- Erros de validação (@Valid, @NotNull, etc.)
- Status: 400 BAD_REQUEST
- Retorna lista de mensagens de erro dos campos

#### MethodArgumentTypeMismatchException
- Erro de tipo de parâmetro (ex: UUID inválido)
- Status: 400 BAD_REQUEST

#### ClienteNaoEncontradoException
- Cliente não encontrado
- Status: 404 NOT_FOUND

#### LimiteMensalExcedidoException
- Limite mensal ultrapassado
- Status: 422 UNPROCESSABLE_ENTITY

#### CotacaoInvalidaException / RespostaInvalidaException
- Erros na cotação
- Status: 422 UNPROCESSABLE_ENTITY

#### CotacaoIndisponivelException
- API de cotação indisponível
- Status: 503 SERVICE_UNAVAILABLE

#### FeignException
- Erros de comunicação Feign (timeout, 5xx, 404)
- Status: 504 GATEWAY_TIMEOUT ou 503 SERVICE_UNAVAILABLE

#### Exception (genérico)
- Erros não tratados
- Status: 500 INTERNAL_SERVER_ERROR

---

## 🔄 Fluxo de Funcionamento

### Fluxo de Simulação de Compra

1. Cliente envia POST `/compras/simular` com `valorUSD` e `clienteId`
2. `CompraController.simularCompra()` recebe a requisição
3. `CompraService.simularCompra()` é chamado
4. `CotacaoService.obterCotacaoAtual()` busca cotação na AwesomeAPI
5. `CompraService.calcularCompra()` aplica regras de negócio:
   - RN02: Converte USD para BRL
   - RN03: Calcula taxa (5% ou 2%)
   - RN04: Calcula tributo (10%)
   - RN05: Soma tudo para valor final
6. Retorna `CompraResponseDTO` sem persistir

### Fluxo de Registro de Compra

1. Cliente envia POST `/compras` com `valorUSD` e `clienteId`
2. `CompraController.registrarCompra()` recebe a requisição
3. `CompraService.registrarCompra()` é chamado
4. Valida se cliente existe no banco
5. `CotacaoService.obterCotacaoAtual()` busca cotação
6. `CompraService.calcularCompra()` calcula valores
7. `CompraService.validarLimiteMensal()` verifica RN06:
   - Soma gastos do mês atual
   - Verifica se total + nova compra <= R$ 10.000
8. Se válido, persiste `Compra` no banco
9. Retorna `CompraResponseDTO` com ID gerado

### Fluxo de Consulta de Limite

1. Cliente envia GET `/clientes/{id}/limite`
2. `ClienteController.consultarLimiteMensal()` recebe
3. `CompraService.consultarLimiteMensal()` é chamado
4. Valida se cliente existe
5. `CompraRepository.somarValorFinalPorClienteEMes()` soma gastos do mês
6. Calcula saldo disponível = R$ 10.000 - total gasto
7. Retorna `LimiteMensalDTO`

---

## 🧪 Como Testar

### Pré-requisitos

- Java 17 instalado
- Maven instalado (ou usar mvnw)
- Acesso à internet (para cotação em tempo real)

### Executar a Aplicação

```bash
# Usando Maven wrapper
./mvnw spring-boot:run

# Ou usando Maven local
mvn spring-boot:run
```

A aplicação iniciará na porta **8080**.

### Acessar H2 Console

- URL: http://localhost:8080/h2-console
- JDBC URL: `jdbc:h2:mem:testdb`
- Username: `sa`
- Password: (em branco)

### Clientes de Teste

O `data.sql` insere automaticamente dois clientes:

1. **João Silva**
   - ID: `550e8400-e29b-41d4-a716-446655440001`
   - Email: joao.silva@email.com

2. **Maria Santos**
   - ID: `550e8400-e29b-41d4-a716-446655440002`
   - Email: maria.santos@email.com

### Testes via cURL ou Postman

#### 1. Simular Compra (USD 50)

```bash
curl -X POST http://localhost:8080/compras/simular \
  -H "Content-Type: application/json" \
  -d '{
    "valorUSD": 50.00,
    "clienteId": "550e8400-e29b-41d4-a716-446655440001"
  }'
```

**Resposta esperada**:
```json
{
  "id": null,
  "valorUSD": 50.00,
  "cotacaoUtilizada": 5.50,
  "valorConvertido": 275.00,
  "taxaServico": 13.75,
  "tributoSimulado": 27.50,
  "valorFinalBRL": 316.25,
  "dataCotacao": "2026-10-30",
  "dataCompra": null,
  "clienteId": "550e8400-e29b-41d4-a716-446655440001"
}
```

**Cálculo** (exemplo com cotação 5.50):
- valorConvertido = 50 × 5.50 = 275.00
- taxaServico = 275 × 5% = 13.75 (valor < 100 USD)
- tributoSimulado = 275 × 10% = 27.50
- valorFinal = 275 + 13.75 + 27.50 = 316.25

#### 2. Simular Compra (USD 150)

```bash
curl -X POST http://localhost:8080/compras/simular \
  -H "Content-Type: application/json" \
  -d '{
    "valorUSD": 150.00,
    "clienteId": "550e8400-e29b-41d4-a716-446655440001"
  }'
```

**Cálculo** (exemplo com cotação 5.50):
- valorConvertido = 150 × 5.50 = 825.00
- taxaServico = 825 × 2% = 16.50 (valor >= 100 USD)
- tributoSimulado = 825 × 10% = 82.50
- valorFinal = 825 + 16.50 + 82.50 = 924.00

#### 3. Registrar Compra

```bash
curl -X POST http://localhost:8080/compras \
  -H "Content-Type: application/json" \
  -d '{
    "valorUSD": 50.00,
    "clienteId": "550e8400-e29b-41d4-a716-446655440001"
  }'
```

**Resposta esperada**: Similar à simulação, mas com `id` e `dataCompra` preenchidos.

#### 4. Consultar Compras do Cliente

```bash
curl http://localhost:8080/clientes/550e8400-e29b-41d4-a716-446655440001/compras
```

**Resposta esperada**:
```json
[
  {
    "id": "uuid-da-compra",
    "valorUSD": 50.00,
    "cotacaoUtilizada": 5.50,
    "valorConvertido": 275.00,
    "taxaServico": 13.75,
    "tributoSimulado": 27.50,
    "valorFinalBRL": 316.25,
    "dataCotacao": "2026-10-30",
    "dataCompra": "2026-10-30T20:00:00",
    "clienteId": "550e8400-e29b-41d4-a716-446655440001"
  }
]
```

#### 5. Consultar Limite Mensal

```bash
curl http://localhost:8080/clientes/550e8400-e29b-41d4-a716-446655440001/limite
```

**Resposta esperada**:
```json
{
  "totalUtilizado": 316.25,
  "saldoDisponivel": 9683.75,
  "limiteTotal": 10000.00
}
```

#### 6. Testar Validação (Valor Negativo)

```bash
curl -X POST http://localhost:8080/compras/simular \
  -H "Content-Type: application/json" \
  -d '{
    "valorUSD": -10.00,
    "clienteId": "550e8400-e29b-41d4-a716-446655440001"
  }'
```

**Resposta esperada** (400 Bad Request):
```json
{
  "timestamp": "2026-10-30T20:00:00",
  "status": 400,
  "error": "Erro de validação",
  "message": "Os dados enviados são inválidos",
  "details": [
    "Valor em USD deve ser maior que zero"
  ]
}
```

#### 7. Testar Cliente Inexistente

```bash
curl -X POST http://localhost:8080/compras \
  -H "Content-Type: application/json" \
  -d '{
    "valorUSD": 50.00,
    "clienteId": "00000000-0000-0000-0000-000000000000"
  }'
```

**Resposta esperada** (404 Not Found):
```json
{
  "timestamp": "2026-10-30T20:00:00",
  "status": 404,
  "error": "Recurso não encontrado",
  "message": "Cliente não encontrado: 00000000-0000-0000-0000-000000000000",
  "details": null
}
```

#### 8. Testar Limite Mensal Excedido

Após registrar compras que somem mais de R$ 10.000 no mês:

```bash
curl -X POST http://localhost:8080/compras \
  -H "Content-Type: application/json" \
  -d '{
    "valorUSD": 2000.00,
    "clienteId": "550e8400-e29b-41d4-a716-446655440001"
  }'
```

**Resposta esperada** (422 Unprocessable Entity):
```json
{
  "timestamp": "2026-10-30T20:00:00",
  "status": 422,
  "error": "Limite mensal excedido",
  "message": "Limite mensal excedido. Total atual: R$ 9500.00, Nova compra: R$ 600.00, Limite: R$ 10000.00",
  "details": null
}
```

---

## 📊 Regras de Negócio (RN)

### RN01 - Cotação em Tempo Real
O sistema deve obter a cotação USD-BRL atualizada da AwesomeAPI a cada operação.

### RN02 - Conversão de Moeda
valorConvertido = valorUSD × cotacao

### RN03 - Taxa de Serviço
- Se valorUSD < 100: taxa = 5% sobre valorConvertido
- Se valorUSD >= 100: taxa = 2% sobre valorConvertido

### RN04 - Tributo Simulado
tributo = 10% sobre valorConvertido

### RN05 - Valor Final
valorFinalBRL = valorConvertido + taxaServico + tributoSimulado

### RN06 - Limite Mensal
A soma de todas as compras de um cliente no mês atual não pode exceder R$ 10.000,00.

---

## 🔌 Integração Externa

### AwesomeAPI

**Endpoint**: `https://economia.awesomeapi.com.br/json/last/USD-BRL`

**Resposta**:
```json
{
  "USDBRL": {
    "code": "USD",
    "codein": "BRL",
    "name": "Dólar Americano/Real Brasileiro",
    "high": "5.5500",
    "low": "5.4000",
    "varBid": "0.0100",
    "pctChange": "0.18",
    "bid": "5.5000",
    "ask": "5.5200",
    "timestamp": "1698765432",
    "create_date": "2026-10-30 20:00:00"
  }
}
```

**Campos utilizados**:
- `ask`: Valor de venda (usado para conversão)
- `create_date`: Data da cotação

---

## 🗄️ Banco de Dados

### Tabela clientes

| Coluna | Tipo | Descrição |
|--------|------|-----------|
| id | UUID | Chave primária |
| nome | VARCHAR(100) | Nome do cliente |
| email | VARCHAR(100) | Email (único) |

### Tabela compras

| Coluna | Tipo | Descrição |
|--------|------|-----------|
| id | UUID | Chave primária |
| valor_usd | DECIMAL(19,2) | Valor em dólares |
| cotacao_utilizada | DECIMAL(19,2) | Taxa de câmbio |
| valor_convertido | DECIMAL(19,2) | Valor convertido |
| taxa_servico | DECIMAL(19,2) | Taxa aplicada |
| tributo_simulado | DECIMAL(19,2) | Tributo calculado |
| valor_final_brl | DECIMAL(19,2) | Valor total em reais |
| data_cotacao | DATE | Data da cotação |
| data_compra | TIMESTAMP | Data/hora do registro |
| cliente_id | UUID | Chave estrangeira |

---

## 📝 Logs

A aplicação utiliza SLF4J com Lombok `@Slf4j` para logging.

**Níveis configurados**:
- SQL: INFO
- Hibernate Binder: INFO
- Feign: BASIC

**Exemplos de logs**:
```
INFO  - POST /compras/simular - Simulando compra para cliente 550e8400-e29b-41d4-a716-446655440001
INFO  - Buscando cotação USD-BRL na AwesomeAPI
INFO  - Cotação obtida com sucesso: 5.5200 na data 2026-10-30
INFO  - Compra registrada com sucesso: uuid-da-compra
```

---

## 🚀 Deploy

### Build para Produção

```bash
./mvnw clean package
```

### Executar JAR

```bash
java -jar target/cotacao-compra-0.0.1-SNAPSHOT.jar
```

### Variáveis de Ambiente (Opcional)

```bash
export SPRING_PROFILES_ACTIVE=prod
export SERVER_PORT=8080
```

---

## 🐛 Troubleshooting

### Erro de conexão com AwesomeAPI
- Verifique conexão com internet
- Verifique se a API está operacional em https://economia.awesomeapi.com.br

### Erro de validação de UUID
- Certifique-se de enviar UUID válido no formato `xxxxxxxx-xxxx-xxxx-xxxx-xxxxxxxxxxxx`

### Limite mensal excedido inesperadamente
- Verifique no H2 Console as compras do mês
- Use GET `/clientes/{id}/compras` para listar compras
- Use GET `/clientes/{id}/limite` para verificar saldo

### H2 Console não acessível
- Verifique se `spring.h2.console.enabled=true` no application.properties
- Acesse em http://localhost:8080/h2-console

---

## 📚 Recursos Adicionais

- [Spring Boot Documentation](https://spring.io/projects/spring-boot)
- [Spring Cloud OpenFeign](https://spring.io/projects/spring-cloud-openfeign)
- [AwesomeAPI](https://docs.awesomeapi.com.br/api-de-moedas)
- [H2 Database](https://www.h2database.com/html/main.html)
- [Lombok](https://projectlombok.org/)
