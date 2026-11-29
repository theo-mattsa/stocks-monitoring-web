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

A definição original do evento composto da etapa 1 não está neste repositório; nesta
reconstrução, a variação confirmada por volume foi adotada como um padrão simples e demonstrável.
O intervalo do sinal de preço cobre 30 segundos antes e depois da detecção. O join
Kafka Streams usa uma janela temporal de 30 segundos, com 5 segundos de tolerância.

## Processamento e API

A topologia usa filtros e transformações stateless, agregação stateful por ativo para
manter o volume médio e um join temporal para compor os sinais. Os dados mais recentes
ficam em memória para simplificar a demonstração; ao reiniciar a aplicação, as
cotações e os últimos 50 eventos da API são preenchidos novamente pelo Kafka.

- `GET /api/health`: estado da API.
- `GET /api/quotes`: última cotação conhecida por ativo.
- `GET /api/events`: até 50 eventos mais recentes.
```A