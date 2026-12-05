# Stocks Monitoring Web

Dashboard Web para acompanhamento de ações, com API Spring Boot, React e processamento
de eventos em Kafka Streams. O publicador de cotações é simulado para facilitar a
execução local e demonstrar os sinais do sistema.

## Estrutura

- `backend/`: API REST e topologia Kafka Streams em Java 21.
- `frontend/`: dashboard em React, TypeScript e Vite.
- `compose.yaml`: cluster Kafka local com três brokers.

## Executar localmente

Suba o Kafka:

```bash
docker compose up -d
```

Em um terminal, inicie o back-end:

```bash
cd backend
mvn spring-boot:run
```

Em outro terminal, inicie o dashboard:

```bash
cd frontend
npm run dev
```

Abra o endereço apresentado pelo Vite (normalmente `http://localhost:5173`). O proxy
de desenvolvimento encaminha `/api` para o back-end em `http://localhost:8081`.
O back-end usa `localhost:19092,localhost:29092,localhost:39092` por padrão; defina
`KAFKA_BOOTSTRAP_SERVERS` para apontar a outro cluster.

### Demonstração sob demanda

Para apresentar sem esperar os sinais automáticos, inicie o back-end com o perfil `demo`:

```bash
cd backend
mvn spring-boot:run -Dspring-boot.run.profiles=demo
```

Nesse perfil o mercado simulado só oscila ±0,5% (sem sinais automáticos) e o cooldown
de eventos cai de 5 min para 10 s. Os eventos são disparados pela API, e o cenário entra
na próxima cotação publicada do ativo, passando pela topologia Kafka Streams:

```bash
curl -X POST "localhost:8081/api/demo/alta?symbol=PETR4"        # variação + máxima do dia
curl -X POST "localhost:8081/api/demo/queda?symbol=VALE3"       # variação + mínima do dia
curl -X POST "localhost:8081/api/demo/volume?symbol=ITUB4"      # pico de volume
curl -X POST "localhost:8081/api/demo/confirmado?symbol=BBDC4"  # todos acima + evento composto
```

O card **Modo demonstração** do dashboard faz o mesmo: escolha o ativo e clique no
cenário. Ativos: `PETR4`, `VALE3`, `ITUB4`, `BBDC4`. Espere uns 5 s depois de subir a aplicação
antes de pedir `volume` ou `confirmado`: o pico de volume precisa de cinco intervalos
observados. O endpoint também funciona sem o perfil `demo`, mas aí o cooldown de 5 min
e os sinais automáticos continuam valendo.

Para parar os brokers sem remover os dados persistidos:

```bash
docker compose down
```

Para remover também os dados persistidos do Kafka:

```bash
docker compose down -v
```

## Eventos detectados

As cotações entram no tópico `stock-quotes`; os sinais são publicados em
`market-events` e consumidos pela API.

- **Variação significativa:** mudança absoluta de pelo menos 3% em relação ao
  fechamento anterior.
- **Máxima ou mínima do dia:** cotação a até 0,2% de um dos limites informados.
- **Volume fora do padrão:** aumento entre atualizações de pelo menos 2,5 vezes a
  média histórica por ativo, depois de cinco intervalos observados.
- **Variação confirmada por volume (evento composto):** variação significativa confirmada por um pico de volume
  dentro do intervalo ativo do sinal de preço. A validação usa a relação Allen
  **during** (o intervalo do pico de volume está estritamente contido no intervalo do
  sinal de preço).
  
## Processamento e API

A topologia usa filtros e transformações stateless, agregação stateful por ativo para
manter o volume médio e um join temporal para compor os sinais. Os dados mais recentes
ficam em memória para simplificar a demonstração. Ao reiniciar a aplicação, a API volta
vazia: o consumidor de eventos retoma do último offset commitado e o de cotações lê só
as mensagens novas. O estado da topologia (médias de volume e janelas do join) é
restaurado dos tópicos de changelog.

- `GET /api/health`: estado da API.
- `GET /api/quotes`: última cotação conhecida por ativo.
- `GET /api/events`: até 50 eventos mais recentes.
```