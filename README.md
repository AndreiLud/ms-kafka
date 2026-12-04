# Ticket Management System with Kafka

An internet provider receives customer tickets about technical problems (no connection, slow speed, router issues) and financial problems (open invoices, unrecognized payments, billing disputes).

This project splits the work into microservices. `ticket-service` receives every ticket, stores it and routes it to a Kafka topic based on its category. `technical-service` and `financial-service` consume their own topic and keep the data each team needs. `config-server` holds the configuration of all services.

## Architecture

| Service | Port | Role |
| ----------------- | ---- | ---- |
| config-server | 8888 | Spring Cloud Config Server. Serves port, Kafka and H2 settings to the other services |
| ticket-service | 8081 | Opens tickets, stores them and their history, publishes them to Kafka |
| technical-service | 8082 | Consumes technical tickets and lets the technical team complete them |
| financial-service | 8083 | Consumes financial tickets and lets the billing team complete them |
| kafka | 9092 | Apache Kafka broker (KRaft mode, no ZooKeeper) |

Each service has its own in memory H2 database (`ticketdb`, `technicaldb`, `financialdb`).

### Kafka topics

| Topic | Producer | Consumer | Message |
| ------------------ | -------------- | ----------------- | ------- |
| chamado-tecnico | ticket-service | technical-service | `id`, `nomeCliente`, `descricao` |
| chamado-financeiro | ticket-service | financial-service | `id`, `nomeCliente`, `descricao` |

### Flow

1. A client sends `POST /api/chamados` to `ticket-service`.
2. `ticket-service` saves the ticket with status `ABERTO` and records the event in the ticket history.
3. The ticket is published to `chamado-tecnico` when the category is `TECNICO`, or to `chamado-financeiro` when it is `FINANCEIRO`. The delivery is also recorded in the history.
4. The consumer service stores the id, customer name and description. The other fields stay empty until the team fills them with a `PUT`.

### Centralized configuration

The config server runs with the `native` profile and reads the files in `config-server/src/main/resources/configRepository`:

* `application.properties`: Kafka broker address and H2 access shared by all services.
* `application-docker.properties`: overrides used inside Docker Compose (Kafka at `kafka:29092` and H2 console access from outside the container).
* `ticket-service.properties`, `technical-service.properties`, `financial-service.properties`: `server.port`, H2 database URL, Kafka producer or consumer settings and topic names.

Each service only keeps `spring.application.name`, `spring.config.import` and `spring.cloud.config.fail-fast` in its own `application.properties`. With `spring-retry` on the classpath, `fail-fast` makes a service retry the config server a few times at startup instead of stopping on the first error.

Paths, JSON fields, enum values and topic names follow the assignment specification, which is written in Portuguese.

## Prerequisites

* Docker with Docker Compose v2
* JDK 17 or newer, only to run the services outside Docker (the Maven wrapper is included)

## How to run

### Option 1: everything in Docker

From the `microservicos` folder:

```bash
docker compose up --build -d
docker compose ps
```

The first build downloads the Maven dependencies and takes a few minutes. Kafka and the config server start first; the other services wait until both are healthy.

To stop and remove the containers:

```bash
docker compose down
```

Each service keeps its data in memory. Restart the whole stack together (`docker compose down`, then `docker compose up --build -d`). If only one service restarts, its ticket ids no longer match the other services.

### Option 2: services on the host

If the stack from option 1 is running, stop it first with `docker compose down`, because it uses the same ports.

1. Start only Kafka:

```bash
docker compose up -d kafka
```

2. Start the config server and wait until it is up:

```bash
./mvnw -pl config-server spring-boot:run
```

3. In three other terminals, start the services:

```bash
./mvnw -pl ticket-service spring-boot:run
./mvnw -pl technical-service spring-boot:run
./mvnw -pl financial-service spring-boot:run
```

On Windows use `.\mvnw.cmd` instead of `./mvnw`.

To stop, press Ctrl+C in each terminal and run `docker compose down`.

## Endpoints

ticket-service (8081):

* `POST /api/chamados` opens a ticket
* `GET /api/chamados/{id}` returns a ticket
* `GET /api/chamados` lists all tickets
* `GET /api/chamados/{id}/historico` returns the ticket history

technical-service (8082):

* `PUT /api/chamados/tecnico/{id}` updates the technical data
* `GET /api/chamados/tecnico/{id}` returns a technical ticket
* `GET /api/chamados/tecnico` lists technical tickets

financial-service (8083):

* `PUT /api/chamados/financeiro/{id}` updates the financial data
* `GET /api/chamados/financeiro/{id}` returns a financial ticket
* `GET /api/chamados/financeiro` lists financial tickets

Accepted values: `categoria` is `TECNICO` or `FINANCEIRO`, `tipoConexao` is `FIBRA`, `RADIO` or `CABO`, `formaPagamento` is `PIX`, `BOLETO` or `CARTAO`. Dates use the `yyyy-MM-dd` format. A `PUT` replaces all the fields the team fills.

## How to test

The examples use `curl` in a bash shell (Linux, macOS, Git Bash or WSL). Windows PowerShell does not accept the backslash line breaks and drops the quotes inside the JSON bodies, so there use `Invoke-RestMethod`, Postman or Thunder Client. For example, step 2 in PowerShell:

```powershell
Invoke-RestMethod -Method Post -Uri http://localhost:8081/api/chamados -ContentType "application/json" -Body '{"nomeCliente":"Maria Silva","email":"maria@example.com","telefone":"11999990000","categoria":"TECNICO","descricao":"Internet slow since yesterday"}'
```

1. Check that the config server serves the ticket-service configuration:

```bash
curl http://localhost:8888/ticket-service/default
```

2. Open a technical ticket (it gets id 1 on a fresh start):

```bash
curl -X POST http://localhost:8081/api/chamados \
  -H "Content-Type: application/json" \
  -d '{"nomeCliente":"Maria Silva","email":"maria@example.com","telefone":"11999990000","categoria":"TECNICO","descricao":"Internet slow since yesterday"}'
```

3. Open a financial ticket (id 2):

```bash
curl -X POST http://localhost:8081/api/chamados \
  -H "Content-Type: application/json" \
  -d '{"nomeCliente":"Joao Pereira","email":"joao@example.com","telefone":"11988880000","categoria":"FINANCEIRO","descricao":"Duplicate charge on invoice"}'
```

4. Query the tickets and the history of ticket 1:

```bash
curl http://localhost:8081/api/chamados
curl http://localhost:8081/api/chamados/1
curl http://localhost:8081/api/chamados/1/historico
```

5. Check that each consumer received only its own ticket:

```bash
curl http://localhost:8082/api/chamados/tecnico
curl http://localhost:8083/api/chamados/financeiro
```

6. Fill the technical data of ticket 1:

```bash
curl -X PUT http://localhost:8082/api/chamados/tecnico/1 \
  -H "Content-Type: application/json" \
  -d '{"tipoConexao":"FIBRA","velocidadeContratada":500,"velocidadeInformada":45.5,"possuiSinal":true,"enderecoInstalacao":"Rua das Flores, 100","necessitaVisita":true}'
```

7. Fill the financial data of ticket 2:

```bash
curl -X PUT http://localhost:8083/api/chamados/financeiro/2 \
  -H "Content-Type: application/json" \
  -d '{"numeroFatura":"INV2026001","valorFatura":199.90,"dataVencimento":"2026-12-10","dataPagamento":"2026-12-08","formaPagamento":"PIX"}'
```

8. Read the messages straight from a topic:

```bash
docker compose exec kafka /opt/kafka/bin/kafka-console-consumer.sh --bootstrap-server localhost:9092 --topic chamado-tecnico --from-beginning
```

Press Ctrl+C to leave the consumer.

9. Optionally open the H2 consoles at `http://localhost:8081/h2-console`, `http://localhost:8082/h2-console` and `http://localhost:8083/h2-console`. Use JDBC URL `jdbc:h2:mem:ticketdb`, `jdbc:h2:mem:technicaldb` or `jdbc:h2:mem:financialdb`, user `sa` and password `password`.

Invalid input returns `400` with the list of errors, and an unknown id returns `404`.
