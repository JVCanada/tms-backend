# TMS Backend — Agendamento de Transferências

API REST responsável pelo agendamento de transferências financeiras, cálculo de taxas conforme o prazo até a data da transferência e consulta do extrato de agendamentos.

## Tecnologias e versões

| Tecnologia | Versão |
|------------|--------|
| Java | 11 |
| Spring Boot | 2.7.18 |
| Spring Web | (via starter) |
| Spring Data JPA | (via starter) |
| Bean Validation | (via starter) |
| H2 Database | (via starter, runtime) |
| Maven | 3.6+ |
| JUnit 5 | (via spring-boot-starter-test) |

## Decisões arquiteturais

### Camadas da aplicação

O projeto segue uma arquitetura em camadas, separando responsabilidades:

```
controller/   → Exposição da API REST e tratamento de erros HTTP
service/      → Regras de negócio e orquestração
repository/   → Persistência (Spring Data JPA)
entity/       → Modelo de domínio persistido
dto/          → Contratos de entrada e saída da API
exception/    → Exceções de negócio
config/       → Configurações (ex.: CORS)
```

**Por que essa estrutura?**

- Mantém as regras de negócio concentradas na camada de serviço, e não no controller.
- DTOs desacoplam o contrato da API da entidade JPA, evitando expor detalhes internos do banco.
- Facilita testes unitários das regras de taxa (`FeeCalculationService`) de forma isolada.

### Regras de negócio no backend

Toda a lógica de cálculo de taxa fica em `FeeCalculationService`. O frontend apenas consome os resultados. Isso garante consistência e evita duplicação de regras entre cliente e servidor.

A taxa é calculada com base nos **dias entre a data de agendamento (hoje)** e a **data da transferência**:

| Dias até a transferência | Valor fixo (R$) | Taxa (%) |
|--------------------------|-----------------|----------|
| 0 | 3,00 | 2,5% |
| 1 a 10 | 12,00 | 0,0% |
| 11 a 20 | 0,00 | 8,2% |
| 21 a 30 | 0,00 | 6,9% |
| 31 a 40 | 0,00 | 4,7% |
| 41 a 50 | 0,00 | 1,7% |
| Acima de 50 | — | Erro (sem taxa aplicável) |

**Fórmula:** `taxa total = valor fixo + (valor da transferência × percentual ÷ 100)`

Valores monetários utilizam `BigDecimal` com arredondamento `HALF_UP` em duas casas decimais.

### Persistência em H2 (memória)

Conforme requisito do projeto, a persistência utiliza **H2 em memória**. Os dados são perdidos ao reiniciar a aplicação.

- `ddl-auto: update` — o schema é criado/atualizado automaticamente pelo Hibernate.
- Console H2 habilitado em `/h2-console` para inspeção durante o desenvolvimento.

### Validação e tratamento de erros

- **Bean Validation** nos DTOs de entrada (`@NotBlank`, `@Pattern`, `@DecimalMin`, etc.).
- Exceções de negócio customizadas (`NoApplicableFeeException`, `InvalidTransferException`) tratadas no controller, retornando HTTP 400 com mensagem clara.
- `@DateTimeFormat(iso = ISO.DATE)` no endpoint de prévia de taxa para conversão correta de datas em query params.

### CORS

`WebConfig` libera requisições do frontend Vue nas portas `5173` e `8081`.

## Estrutura do projeto

```
tms-backend/
├── src/main/java/com/tms/transfer/
│   ├── TransferSchedulingApplication.java
│   ├── config/WebConfig.java
│   ├── controller/TransferController.java
│   ├── dto/
│   ├── entity/Transfer.java
│   ├── exception/
│   ├── repository/TransferRepository.java
│   └── service/
│       ├── FeeCalculationService.java
│       └── TransferService.java
├── src/main/resources/application.yml
├── src/test/java/...
├── .mvn/                    # Settings Maven locais (Maven Central)
└── pom.xml
```

## API REST

Base URL: `http://localhost:8080/api`

### Agendar transferência

```http
POST /transfers
Content-Type: application/json

{
  "sourceAccount": "1234567890",
  "destinationAccount": "0987654321",
  "amount": 1000.00,
  "transferDate": "2026-06-27"
}
```

**Resposta (201 Created):**

```json
{
  "id": 1,
  "sourceAccount": "1234567890",
  "destinationAccount": "0987654321",
  "amount": 1000.00,
  "fee": 12.00,
  "transferDate": "2026-06-27",
  "schedulingDate": "2026-06-22",
  "createdAt": "2026-06-22T19:10:08"
}
```

### Listar extrato de agendamentos

```http
GET /transfers
```

### Prévia da taxa

```http
GET /transfers/fee-preview?amount=1000.00&transferDate=2026-06-27
```

## Pré-requisitos

- **JDK 11** instalado e configurado (`JAVA_HOME`)
- **Maven 3.6+**

Verificar instalação:

```bash
java -version
mvn -version
```

## Como executar

### 1. Clonar/acessar o projeto

```bash
cd tms-backend
```

### 2. Executar os testes (opcional)

```bash
JAVA_HOME=/caminho/para/java-11 mvn test
```

O projeto inclui configuração em `.mvn/` para usar o Maven Central diretamente, contornando proxies ou repositórios corporativos indisponíveis.

### 3. Subir a aplicação

```bash
JAVA_HOME=/caminho/para/java-11 mvn spring-boot:run
```

No Linux, exemplo com OpenJDK 11:

```bash
JAVA_HOME=/usr/lib/jvm/java-11-openjdk-amd64 mvn spring-boot:run
```

A API ficará disponível em: **http://localhost:8080**

### 4. Console H2 (opcional)

- URL: http://localhost:8080/h2-console
- JDBC URL: `jdbc:h2:mem:transferdb`
- Usuário: `sa`
- Senha: *(vazio)*

## Build para produção

```bash
mvn clean package
java -jar target/transfer-scheduling-1.0.0-SNAPSHOT.jar
```

## Testes

Os testes cobrem:

- Cálculo de taxa por faixa de dias (`FeeCalculationServiceTest`)
- Endpoints REST de agendamento, listagem e prévia (`TransferControllerTest`)

```bash
mvn test
```

## Integração com o frontend

O frontend Vue (`tms-frontend`) consome esta API na porta `8080`. Certifique-se de que o backend esteja em execução antes de usar a interface.
