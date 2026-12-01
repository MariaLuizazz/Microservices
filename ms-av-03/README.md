# MS-AV-03 — Microserviços com Kafka (provedor de internet)

Quatro projetos Spring Boot 4.1.1 (Java 17) + Spring Cloud 2025.1.3 + Apache Kafka. Cada um é um projeto Maven independente, com seu próprio `mvnw.cmd`.

```
                          ┌──────────────────────┐
                          │ config-server  :8888 │  porta, Kafka e H2 de todos
                          └──────────┬───────────┘
                                     │ (cada serviço busca sua configuração ao subir)
 POST /api/chamados                  │
 ┌────────────────────┐   chamado-tecnico     ┌──────────────────────┐
 │ ticket-service     │ ─────────────────────▶│ technical-service    │
 │ :8080  (H2 ticketdb)│                       │ :8081  (H2 techdb)   │
 │ triagem + histórico │   chamado-financeiro  ├──────────────────────┤
 └────────────────────┘ ─────────────────────▶│ financial-service    │
                              (Kafka :9092)    │ :8082  (H2 financedb)│
                                               └──────────────────────┘
```

| Projeto | Porta | Função |
|---|---|---|
| `config-server` | 8888 | Entrega a configuração dos demais (arquivos em `src/main/resources/configs`) |
| `ticket-service` | 8080 | Recebe o chamado, grava no banco próprio e envia para a fila da categoria |
| `technical-service` | 8081 | Consome `chamado-tecnico` e guarda os dados técnicos |
| `financial-service` | 8082 | Consome `chamado-financeiro` e guarda os dados financeiros |

> Este código foi escrito sem poder compilar no ambiente do assistente. Se algo falhar ao rodar, cole o log completo (principalmente as linhas `Caused by`).

## 1. Instalar e iniciar o Kafka (Windows)

1. Baixe o **binário** em https://kafka.apache.org/downloads (arquivo `kafka_2.13-X.X.X.tgz`) e extraia em uma pasta **curta**, por exemplo `C:\kafka` (caminhos longos dão erro no Windows).
2. Abra um CMD **na pasta do Kafka** (`cd C:\kafka`) e rode, um comando por vez:
   ```
   bin\windows\kafka-storage.bat random-uuid
   ```
   Copie o código que aparecer (algo como `4L6g3nShT-eMCtK--X86sw`) e use no próximo:
   ```
   bin\windows\kafka-storage.bat format --standalone -t COLE_O_CODIGO_AQUI -c config\server.properties
   ```
   Esses dois passos são feitos **só na primeira vez**.
3. Inicie o Kafka (deixe esse CMD aberto):
   ```
   bin\windows\kafka-server-start.bat config\server.properties
   ```
   Está pronto quando aparecer algo como `Kafka Server started`.

Comandos úteis para espiar as filas (em outro CMD, na pasta do Kafka):
```
bin\windows\kafka-topics.bat --list --bootstrap-server localhost:9092
bin\windows\kafka-console-consumer.bat --topic chamado-tecnico --from-beginning --bootstrap-server localhost:9092
```

## 2. Ordem para subir (um CMD para cada, dentro da pasta de cada projeto)

1. Kafka (passo anterior)
2. `config-server`: `mvnw.cmd spring-boot:run` — confira `http://localhost:8888/ticket-service/default`
3. `technical-service`: `mvnw.cmd spring-boot:run`
4. `financial-service`: `mvnw.cmd spring-boot:run`
5. `ticket-service`: `mvnw.cmd spring-boot:run`

Os três serviços **dependem** do config-server no ar: sem ele, dão erro ao iniciar (`Could not locate PropertySource`/`Connection refused`). Se o `clean` falhar por causa do OneDrive, não use `clean`.

## 3. Roteiro de teste (Thunder Client)

**1) Abrir um chamado técnico** — `POST http://localhost:8080/api/chamados` (Body → JSON):
```json
{
  "nomeCliente": "Maria Souza",
  "email": "maria@email.com",
  "telefone": "11999990000",
  "categoria": "TECNICO",
  "descricao": "Internet muito lenta desde ontem"
}
```
→ **201** com o chamado (`status: ABERTO`).

**2) Abrir um chamado financeiro** — mesmo endereço, com `"categoria": "FINANCEIRO"` e `"descricao": "Boleto cobrado em duplicidade"`.

**3) Conferir que a fila entregou:**
- `GET http://localhost:8081/api/chamados/tecnico` → deve listar o chamado técnico (só `id`, `nomeCliente` e `descricao` preenchidos)
- `GET http://localhost:8082/api/chamados/financeiro` → o financeiro

**4) Completar os dados técnicos** — `PUT http://localhost:8081/api/chamados/tecnico/1`:
```json
{
  "tipoConexao": "FIBRA",
  "velocidadeContratada": 500,
  "velocidadeInformada": 50,
  "possuiSinal": true,
  "enderecoInstalacao": "Rua das Flores, 100"
}
```
→ `necessitaVisita` vem `true`, porque 50 é menos de 50% de 500 (se não for informado, o serviço calcula).

**5) Completar os dados financeiros** — `PUT http://localhost:8082/api/chamados/financeiro/2` (o id é o do chamado financeiro):
```json
{
  "numeroFatura": "FAT-2026-001",
  "valorFatura": 129.90,
  "dataVencimento": "2026-12-10",
  "dataPagamento": "2026-12-09",
  "formaPagamento": "PIX"
}
```

**6) Histórico** — `GET http://localhost:8080/api/chamados/1/historico` → eventos `ABERTO` e `ENCAMINHADO`.

**7) Erros:** categoria inválida ou e-mail inválido → **400**; `GET /api/chamados/999` → **404**.

Consoles H2: `http://localhost:8080/h2-console` (JDBC URL `jdbc:h2:mem:ticketdb`), `:8081` (`jdbc:h2:mem:techdb`), `:8082` (`jdbc:h2:mem:financedb`); usuário `sa`, senha `password`.

## Pontos de projeto (para explicar na entrega)

- **Mensagem na fila:** texto JSON com `id`, `nomeCliente` e `descricao`, enviado com `KafkaTemplate`. O consumidor lê com `@KafkaListener` e converte com o `ObjectMapper`.
- **Mesmo id nos três serviços:** os serviços técnico e financeiro não geram id; usam o id do chamado do ticket-service.
- **Transação:** se o Kafka estiver fora do ar, o `ticket-service` responde **503** e o chamado não fica gravado sem ter sido encaminhado.
- **Idempotência:** se a mesma mensagem chegar duas vezes, o consumidor ignora a segunda.
- **Config Server:** perfil `native` (arquivos dentro do projeto, em `configs/`). O arquivo `application.properties` ali é comum a todos; `ticket-service.properties` etc. são específicos de cada serviço.
- **Histórico:** o enunciado não detalha; foi implementado como registro de eventos do chamado (aberto, encaminhado para a fila).
- **Status `FECHADO`:** existe no enunciado, mas nenhum endpoint pede para fechar um chamado; por isso não há operação para isso.
- As classes `ChamadoMensagem` estão duplicadas em cada serviço de propósito: cada microsserviço é independente e só compartilha o formato do JSON.
