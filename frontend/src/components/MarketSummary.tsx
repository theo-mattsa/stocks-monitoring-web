import type { MarketEvent, Quote } from '../types/market'
import { quoteChange } from '../utils/market'

type MarketSummaryProps = {
  quotes: Quote[]
  events: MarketEvent[]
}

export function MarketSummary({ quotes, events }: MarketSummaryProps) {
  const advancers = quotes.filter((quote) => (quoteChange(quote) ?? 0) >= 0).length
  const decliners = quotes.length - advancers

  return (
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
  )
}
