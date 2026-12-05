import type { Quote, QuotePoint } from '../types/market'
import { currency, percent, quoteChange, wholeNumber } from '../utils/market'
import { QuoteChart } from './QuoteChart'

type StockDetailsProps = {
  quote: Quote
  points: QuotePoint[]
}

export function StockDetails({ quote, points }: StockDetailsProps) {
  const change = quoteChange(quote)

  return (
    <section className="panel detail-panel">
      <div className="detail-quote-header">
        <div>
          <p className="eyebrow">ÚLTIMA COTAÇÃO</p>
          <strong className="detail-price">{currency.format(quote.price)}</strong>
        </div>
        <div className="detail-change">
          <span className="detail-label">Variação do dia</span>
          {change === null ? (
            <span className="muted">—</span>
          ) : (
            <span className={`change-pill ${change >= 0 ? 'positive' : 'negative'}`}>
              {change >= 0 ? '↗' : '↘'} {percent(change)}
            </span>
          )}
        </div>
      </div>
      <div className="chart-heading">
        <h2>Variação da cotação</h2>
        <span>{points.length} pontos recentes</span>
      </div>
      <QuoteChart symbol={quote.symbol} points={points} />
      <div className="detail-footer">
        <span>Máxima do dia <strong>{currency.format(quote.dayHigh ?? 0)}</strong></span>
        <span>Mínima do dia <strong>{currency.format(quote.dayLow ?? 0)}</strong></span>
        <span>Volume <strong>{wholeNumber.format(quote.volume ?? 0)}</strong></span>
      </div>
    </section>
  )
}
