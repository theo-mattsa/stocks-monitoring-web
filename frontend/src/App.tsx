import { useEffect, useState } from 'react'
import './App.css'
import { MarketOverview } from './components/MarketOverview'
import { StockDetails } from './components/StockDetails'
import type { ApiHealth, MarketEvent, Quote, QuotePoint } from './types/market'

function App() {
  const [health, setHealth] = useState<ApiHealth | null>(null)
  const [quotes, setQuotes] = useState<Quote[]>([])
  const [events, setEvents] = useState<MarketEvent[]>([])
  const [quoteHistory, setQuoteHistory] = useState<Record<string, QuotePoint[]>>({})
  const [selectedSymbol, setSelectedSymbol] = useState<string | null>(null)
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
          setQuoteHistory((previous) => {
            const next = { ...previous }
            for (const quote of quoteData) {
              const points = next[quote.symbol] ?? []
              if (points[points.length - 1]?.timestamp !== quote.timestamp) {
                next[quote.symbol] = [...points.slice(-119), {
                  timestamp: quote.timestamp,
                  price: quote.price,
                }]
              }
            }
            return next
          })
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

  const selectedQuote = quotes.find((quote) => quote.symbol === selectedSymbol)

  return (
    <main className="app-shell">
      <header className="topbar">
        <a
          className="brand"
          href="/"
          aria-label="Market Pulse, início"
          onClick={(event) => {
            event.preventDefault()
            setSelectedSymbol(null)
          }}
        >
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
          {selectedQuote ? (
            <>
              <button className="back-button" onClick={() => setSelectedSymbol(null)}>
                ← Voltar ao painel
              </button>
              <p className="eyebrow">DETALHES DO ATIVO</p>
              <h1>{selectedQuote.symbol}</h1>
              <p className="heading-copy">Histórico da cotação acompanhada em tempo real.</p>
            </>
          ) : (
            <>
              <p className="eyebrow">VISÃO GERAL DO MERCADO</p>
              <h1>Painel de ações</h1>
              <p className="heading-copy">Cotações e sinais relevantes em um só lugar.</p>
            </>
          )}
        </div>
        <div className="updated-at">
          <span className="live-indicator"><span /> AO VIVO</span>
          <span>{lastUpdated ? `Atualizado às ${lastUpdated.toLocaleTimeString('pt-BR')}` : 'Aguardando dados'}</span>
        </div>
      </section>

      {selectedQuote ? (
        <StockDetails quote={selectedQuote} points={quoteHistory[selectedQuote.symbol] ?? []} />
      ) : (
        <MarketOverview
          quotes={quotes}
          events={events}
          connected={Boolean(health)}
          lastUpdated={lastUpdated}
          onSelectQuote={setSelectedSymbol}
        />
      )}

      <footer className="dashboard-footer">
        <span>MARKETPULSE <span className="footer-separator">/</span> MONITORAMENTO INTELIGENTE</span>
        <span>Processamento de eventos com Kafka Streams</span>
      </footer>
    </main>
  )
}

export default App
