import { useEffect, useState } from 'react'
import './App.css'

type ApiHealth = {
  status: string
  service: string
}

type Quote = {
  symbol: string
  timestamp: string
  price: number
  previousClose: number | null
  dayHigh: number | null
  dayLow: number | null
  volume: number | null
}

type MarketEvent = {
  type: string
  symbol: string
  timestamp: string
  currentPrice?: number
  previousPrice?: number
  changePercent?: number
  intervalVolume?: number
  averageIntervalVolume?: number
}

const currency = new Intl.NumberFormat('pt-BR', {
  style: 'currency',
  currency: 'BRL',
})

const wholeNumber = new Intl.NumberFormat('pt-BR', {
  maximumFractionDigits: 0,
})

const percent = (value: number) =>
  `${value >= 0 ? '+' : ''}${(value * 100).toFixed(2)}%`

function quoteChange(quote: Quote) {
  if (!quote.previousClose || quote.previousClose <= 0) return null
  return (quote.price - quote.previousClose) / quote.previousClose
}

function eventTitle(type: string) {
  switch (type) {
    case 'VOLUME_CONFIRMED_MOVE':
      return 'Variação confirmada por volume'
    case 'SIGNIFICANT_PRICE_CHANGE':
      return 'Variação significativa'
    case 'VOLUME_SURGE':
      return 'Volume fora do padrão'
    case 'DAY_HIGH_REACHED':
      return 'Máxima do dia'
    case 'DAY_LOW_REACHED':
      return 'Mínima do dia'
    default:
      return 'Alerta de mercado'
  }
}

function eventDescription(event: MarketEvent) {
  if (event.type === 'VOLUME_CONFIRMED_MOVE') {
    const ratio = event.averageIntervalVolume
      ? (event.intervalVolume ?? 0) / event.averageIntervalVolume
      : 0
    return `Variação de ${percent(event.changePercent ?? 0)} confirmada por volume ${ratio.toFixed(1)}× acima da média.`
  }

  if (event.type === 'SIGNIFICANT_PRICE_CHANGE') {
    return `${percent(event.changePercent ?? 0)} em relação ao fechamento anterior.`
  }

  if (event.type === 'VOLUME_SURGE') {
    return `${wholeNumber.format(event.intervalVolume ?? 0)} ações negociadas; média de ${wholeNumber.format(event.averageIntervalVolume ?? 0)} no intervalo.`
  }

  return event.type === 'DAY_HIGH_REACHED'
    ? 'Cotação próxima da máxima do dia.'
    : 'Cotação próxima da mínima do dia.'
}

function eventTone(type: string) {
  if (type === 'DAY_LOW_REACHED') return 'negative'
  if (type === 'VOLUME_SURGE') return 'warning'
  return 'positive'
}

function App() {
  const [health, setHealth] = useState<ApiHealth | null>(null)
  const [quotes, setQuotes] = useState<Quote[]>([])
  const [events, setEvents] = useState<MarketEvent[]>([])
  const [lastUpdated, setLastUpdated] = useState<Date | null>(null)

  useEffect(() => {
    let active = true

    const refresh = async () => {
      try {
        const [healthResponse, quotesResponse, eventsResponse] = await Promise.all([
          fetch('/api/health'),
          fetch('/api/quotes'),
          fetch('/api/events'),
        ])
        if (!healthResponse.ok || !quotesResponse.ok || !eventsResponse.ok) {
          throw new Error('API indisponível')
        }

        const [healthData, quoteData, eventData] = await Promise.all([
          healthResponse.json() as Promise<ApiHealth>,
          quotesResponse.json() as Promise<Quote[]>,
          eventsResponse.json() as Promise<MarketEvent[]>,
        ])
        if (active) {
          setHealth(healthData)
          setQuotes(quoteData)
          setEvents(eventData)
          setLastUpdated(new Date())
        }
      } catch {
        if (active) setHealth(null)
      }
    }

    void refresh()
    const interval = window.setInterval(() => void refresh(), 2000)

    return () => {
      active = false
      window.clearInterval(interval)
    }
  }, [])

  const sortedQuotes = [...quotes].sort((a, b) => a.symbol.localeCompare(b.symbol))
  const advancers = quotes.filter((quote) => (quoteChange(quote) ?? 0) >= 0).length
  const decliners = quotes.length - advancers

  return (
    <main className="app-shell">
      <header className="topbar">
        <a className="brand" href="/" aria-label="Market Pulse, início">
          <span className="brand-mark" aria-hidden="true">M</span>
          <span>market<span className="brand-light">pulse</span></span>
        </a>
        <div className="topbar-meta">
          <span className="market-session"><span className="session-dot" /> MERCADO EM ACOMPANHAMENTO</span>
          <span className={`connection ${health ? 'online' : ''}`}>
            <span className="status-dot" />
            {health ? 'Conectado' : 'Sem conexão'}
          </span>
        </div>
      </header>

      <section className="page-heading">
        <div>
          <p className="eyebrow">VISÃO GERAL DO MERCADO</p>
          <h1>Painel de ações</h1>
          <p className="heading-copy">Cotações e sinais relevantes em um só lugar.</p>
        </div>
        <div className="updated-at">
          <span className="live-indicator"><span /> AO VIVO</span>
          <span>{lastUpdated ? `Atualizado às ${lastUpdated.toLocaleTimeString('pt-BR')}` : 'Aguardando dados'}</span>
        </div>
      </section>

      <section className="metrics-grid" aria-label="Resumo do mercado">
        <article className="metric-card">
          <div className="metric-label">Ativos monitorados <span className="metric-symbol">◈</span></div>
          <strong className="metric-value">{quotes.length.toString().padStart(2, '0')}</strong>
          <span className="metric-note">ações na carteira de acompanhamento</span>
        </article>
        <article className="metric-card">
          <div className="metric-label">Em alta <span className="metric-symbol positive-text">↗</span></div>
          <strong className="metric-value">{advancers.toString().padStart(2, '0')}</strong>
          <span className="metric-note">ativos acima do fechamento</span>
        </article>
        <article className="metric-card">
          <div className="metric-label">Em baixa <span className="metric-symbol negative-text">↘</span></div>
          <strong className="metric-value">{decliners.toString().padStart(2, '0')}</strong>
          <span className="metric-note">ativos abaixo do fechamento</span>
        </article>
        <article className="metric-card alert-metric">
          <div className="metric-label">Sinais recentes <span className="metric-symbol warning-text">⌁</span></div>
          <strong className="metric-value">{events.length.toString().padStart(2, '0')}</strong>
          <span className="metric-note">eventos detectados pelo Streams</span>
        </article>
      </section>

      <div className="dashboard-grid">
        <section className="panel watchlist-panel">
          <div className="panel-heading">
            <div>
              <p className="eyebrow">ACOMPANHAMENTO</p>
              <h2>Lista de ativos</h2>
            </div>
            <span className="panel-count">{quotes.length} ativos</span>
          </div>

          {sortedQuotes.length === 0 ? (
            <div className="empty-state">
              <span className="empty-icon">◈</span>
              <strong>{health ? 'Carregando cotações' : 'Aguardando conexão'}</strong>
              <span>{health ? 'Os ativos aparecerão aqui assim que chegarem.' : 'Inicie o Kafka e o back-end para receber dados.'}</span>
            </div>
          ) : (
            <div className="table-scroll">
              <table className="quote-table">
                <thead>
                  <tr>
                    <th>Ativo</th>
                    <th>Último preço</th>
                    <th>Variação</th>
                    <th>Máxima / mínima</th>
                    <th>Volume do dia</th>
                  </tr>
                </thead>
                <tbody>
                  {sortedQuotes.map((quote) => {
                    const change = quoteChange(quote)
                    const direction = change === null || change >= 0 ? 'positive' : 'negative'
                    return (
                      <tr key={quote.symbol}>
                        <td>
                          <div className="asset-cell">
                            <span className="asset-icon">{quote.symbol.slice(0, 1)}</span>
                            <span><strong>{quote.symbol}</strong><small>B3 · Ação</small></span>
                          </div>
                        </td>
                        <td className="price-cell">{currency.format(quote.price)}</td>
                        <td>
                          {change === null ? <span className="muted">—</span> : (
                            <span className={`change-pill ${direction}`}>
                              {change >= 0 ? '↗' : '↘'} {percent(change)}
                            </span>
                          )}
                        </td>
                        <td className="range-cell">
                          <span>{currency.format(quote.dayHigh ?? 0)}</span>
                          <span>{currency.format(quote.dayLow ?? 0)}</span>
                        </td>
                        <td className="volume-cell">{wholeNumber.format(quote.volume ?? 0)}</td>
                      </tr>
                    )
                  })}
                </tbody>
              </table>
            </div>
          )}
          <div className="table-footer">
            <span><span className="footer-dot" /> Dados simulados para demonstração</span>
            <span>{lastUpdated ? `Última atualização ${lastUpdated.toLocaleTimeString('pt-BR')}` : 'Sem atualização'}</span>
          </div>
        </section>

        <aside className="panel activity-panel">
          <div className="panel-heading">
            <div>
              <p className="eyebrow">KAFKA STREAMS</p>
              <h2>Radar de eventos</h2>
            </div>
            <span className="radar-mark">⌁</span>
          </div>
          <p className="activity-intro">Padrões detectados automaticamente nas cotações.</p>

          {events.length === 0 ? (
            <div className="empty-events">
              <span className="pulse-ring">⌁</span>
              <strong>Nenhum alerta por enquanto</strong>
              <span>Os sinais aparecem aqui em tempo real.</span>
            </div>
          ) : (
            <div className="event-list">
              {events.map((event, index) => (
                <article className="event-item" key={`${event.type}-${event.symbol}-${event.timestamp}-${index}`}>
                  <span className={`event-marker ${eventTone(event.type)}`}>
                    {event.type === 'DAY_LOW_REACHED' ? '↘' : event.type === 'VOLUME_SURGE' ? '⌁' : '↗'}
                  </span>
                  <div className="event-body">
                    <div className="event-title-row">
                      <strong>{eventTitle(event.type)}</strong>
                      <time dateTime={event.timestamp}>
                        {new Date(event.timestamp).toLocaleTimeString('pt-BR')}
                      </time>
                    </div>
                    <span className="event-symbol">{event.symbol}</span>
                    <p>{eventDescription(event)}</p>
                  </div>
                </article>
              ))}
            </div>
          )}
        </aside>
      </div>

      <footer className="dashboard-footer">
        <span>MARKETPULSE <span className="footer-separator">/</span> MONITORAMENTO INTELIGENTE</span>
        <span>Processamento de eventos com Kafka Streams</span>
      </footer>
    </main>
  )
}

export default App
