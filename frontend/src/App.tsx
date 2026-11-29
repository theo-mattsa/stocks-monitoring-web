import { useEffect, useState } from 'react'
import './App.css'

type ApiHealth = {
  status: string
  service: string
}

type MarketEvent = {
  type: string
  symbol: string
  timestamp: string
  previousPrice?: number
  currentPrice?: number
  changePercent?: number
}

const currency = new Intl.NumberFormat('pt-BR', {
  style: 'currency',
  currency: 'BRL',
})

function App() {
  const [health, setHealth] = useState<ApiHealth | null>(null)
  const [events, setEvents] = useState<MarketEvent[]>([])

  useEffect(() => {
    let active = true

    const refresh = async () => {
      try {
        const [healthResponse, eventsResponse] = await Promise.all([
          fetch('/api/health'),
          fetch('/api/events'),
        ])
        if (!healthResponse.ok || !eventsResponse.ok) {
          throw new Error('API indisponível')
        }

        const [healthData, eventData] = await Promise.all([
          healthResponse.json() as Promise<ApiHealth>,
          eventsResponse.json() as Promise<MarketEvent[]>,
        ])
        if (active) {
          setHealth(healthData)
          setEvents(eventData)
        }
      } catch {
        if (active) {
          setHealth(null)
        }
      }
    }

    void refresh()
    const interval = window.setInterval(() => void refresh(), 2000)

    return () => {
      active = false
      window.clearInterval(interval)
    }
  }, [])

  return (
    <main className="dashboard">
      <header className="topbar">
        <div>
          <p className="eyebrow">Stocks Monitoring</p>
          <h1>Painel de monitoramento</h1>
        </div>
        <span className={`connection ${health ? 'online' : ''}`}>
          <span className="status-dot" />
          {health ? 'API conectada' : 'API desconectada'}
        </span>
      </header>

      <section className="events-section">
        <div className="section-heading">
          <div>
            <p className="eyebrow">Kafka Streams</p>
            <h2>Variações significativas</h2>
          </div>
          <span className="event-count">{events.length} eventos recentes</span>
        </div>

        {events.length === 0 ? (
          <div className="empty-state">
            {health
              ? 'Aguardando uma cotação ultrapassar o limite de variação.'
              : 'Inicie o back-end e o cluster Kafka para receber eventos.'}
          </div>
        ) : (
          <div className="event-list">
            {events.map((event) => (
              <article
                className="event-card"
                key={`${event.type}-${event.symbol}-${event.timestamp}`}
              >
                <div className="event-icon" aria-hidden="true">↕</div>
                <div className="event-content">
                  <div className="event-heading">
                    <h3>{event.symbol}</h3>
                    <time dateTime={event.timestamp}>
                      {new Date(event.timestamp).toLocaleString('pt-BR')}
                    </time>
                  </div>
                  <p>
                    Variação de{' '}
                    <strong>
                      {((event.changePercent ?? 0) * 100).toFixed(2)}%
                    </strong>{' '}
                    em relação ao fechamento anterior
                  </p>
                  <span className="event-prices">
                    {currency.format(event.previousPrice ?? 0)} →{' '}
                    {currency.format(event.currentPrice ?? 0)}
                  </span>
                </div>
              </article>
            ))}
          </div>
        )}
      </section>
    </main>
  )
}

export default App
