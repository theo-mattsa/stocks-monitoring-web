import type { ReactNode } from 'react'
import type { MarketEvent, Quote } from '../types/market'

type MarketSummaryProps = {
  quotes: Quote[]
  events: MarketEvent[]
  children?: ReactNode
}

export function MarketSummary({ quotes, events, children }: MarketSummaryProps) {
  return (
    <section className="metrics-grid" aria-label="Resumo do mercado">
      <article className="metric-card">
        <div className="metric-label">Ativos monitorados <span className="metric-symbol">◈</span></div>
        <strong className="metric-value">{quotes.length.toString().padStart(2, '0')}</strong>
        <span className="metric-note">ações na carteira de acompanhamento</span>
      </article>
      <article className="metric-card alert-metric">
        <div className="metric-label">Sinais recentes <span className="metric-symbol warning-text">⌁</span></div>
        <strong className="metric-value">{events.length.toString().padStart(2, '0')}</strong>
        <span className="metric-note">eventos detectados pelo Streams</span>
      </article>
      {children}
    </section>
  )
}
