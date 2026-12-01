# MS-AV-03 – Microserviços com Kafka

Sistema de gerenciamento de chamados de uma operadora de internet. O `ticket-service` recebe o chamado, faz a triagem pela categoria e publica em uma fila Kafka. Os serviços técnico e financeiro consomem suas filas e gravam os dados em bancos próprios. As configurações ficam centralizadas no `config-server`.

**Disciplina:** Desenvolvimento de Microsserviços (ESPM)
**Aluna:** Maria Luiza Oliveira de Souza

## Tecnologias

Java 17, Spring Boot 4.1.1, Spring Cloud Config, Spring for Apache Kafka, Spring Data JPA, banco H2 (em memória) e Maven.

## Microsserviços

| Projeto | Porta | Descrição |
|---|---|---|
| `config-server` | 8888 | Fornece porta, acesso ao Kafka e acesso ao H2 de cada serviço |
| `ticket-service` | 8080 | Recebe o chamado, grava e publica na fila da categoria |
| `technical-service` | 8081 | Consome `chamado-tecnico` |
| `financial-service` | 8082 | Consome `chamado-financeiro` |

Filas Kafka: `chamado-tecnico` e `chamado-financeiro`. A mensagem enviada contém `id`, `nomeCliente` e `descricao` do chamado.

## Endpoints

**ticket-service (8080)**

| Método | Caminho | Descrição |
|---|---|---|
| POST | `/api/chamados` | Abrir chamado |
| GET | `/api/chamados/{id}` | Consultar chamado |
| GET | `/api/chamados` | Listar chamados |
| GET | `/api/chamados/{id}/historico` | Consultar histórico |

**technical-service (8081)**

| Método | Caminho | Descrição |
|---|---|---|
| PUT | `/api/chamados/tecnico/{id}` | Atualizar dados técnicos |
| GET | `/api/chamados/tecnico/{id}` | Consultar chamado técnico |
| GET | `/api/chamados/tecnico` | Listar chamados técnicos |

**financial-service (8082)**

| Método | Caminho | Descrição |
|---|---|---|
| PUT | `/api/chamados/financeiro/{id}` | Atualizar dados financeiros |
| GET | `/api/chamados/financeiro/{id}` | Consultar chamado financeiro |
| GET | `/api/chamados/financeiro` | Listar chamados financeiros |

## Como executar

1. Iniciar o Kafka:
   ```
   bin\windows\kafka-server-start.bat config\server.properties
   ```
2. Em um terminal para cada projeto, nesta ordem, dentro da pasta do projeto:
   ```
   mvnw.cmd spring-boot:run
   ```
   1. `config-server`
   2. `technical-service`
   3. `financial-service`
   4. `ticket-service`

Os três serviços precisam do `config-server` no ar para iniciar.

## Exemplo de uso

Abrir um chamado técnico (`POST http://localhost:8080/api/chamados`):

```json
{
  "nomeCliente": "Maria Souza",
  "email": "maria@email.com",
  "telefone": "11999990000",
  "categoria": "TECNICO",
  "descricao": "Internet muito lenta desde ontem"
}
```

O chamado passa a aparecer em `GET http://localhost:8081/api/chamados/tecnico`. Para completar os dados técnicos, `PUT http://localhost:8081/api/chamados/tecnico/1`:

```json
{
  "tipoConexao": "FIBRA",
  "velocidadeContratada": 500,
  "velocidadeInformada": 50,
  "possuiSinal": true,
  "enderecoInstalacao": "Rua das Flores, 100"
}
```

Chamado financeiro: mesmo `POST`, com `"categoria": "FINANCEIRO"`. Depois, `PUT http://localhost:8082/api/chamados/financeiro/{id}`:

```json
{
  "numeroFatura": "FAT-2026-001",
  "valorFatura": 129.90,
  "dataVencimento": "2026-12-10",
  "dataPagamento": "2026-12-09",
  "formaPagamento": "PIX"
}
```

## Decisões de implementação

- O `technical-service` e o `financial-service` usam como id o mesmo id do chamado criado no `ticket-service`.
- Se o mesmo chamado chegar duas vezes pela fila, a segunda mensagem é ignorada.
- Se o Kafka estiver fora do ar, o `ticket-service` responde 503 e não deixa o chamado gravado sem ter sido encaminhado.
- No `technical-service`, se `necessitaVisita` não for informado, ele é calculado: `true` quando o cliente não tem sinal ou quando a velocidade informada é menor que 50% da contratada.
- O histórico registra os eventos do chamado (`ABERTO` e `ENCAMINHADO`).
- As classes de mensagem se repetem em cada serviço de propósito, porque os microsserviços são independentes e compartilham apenas o formato do JSON.
- Console do H2 de cada serviço em `/h2-console` (usuário `sa`, senha `password`; URLs `jdbc:h2:mem:ticketdb`, `techdb` e `financedb`).
