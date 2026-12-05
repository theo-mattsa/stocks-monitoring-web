import type { Quote } from '../types/market'
import { currency, percent, quoteChange, wholeNumber } from '../utils/market'

type QuoteTableProps = {
  quotes: Quote[]
  connected: boolean
  lastUpdated: Date | null
  onSelectQuote: (symbol: string) => void
}

export function QuoteTable({ quotes, connected, lastUpdated, onSelectQuote }: QuoteTableProps) {
  const sortedQuotes = [...quotes].sort((a, b) => a.symbol.localeCompare(b.symbol))

  return (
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
          <strong>{connected ? 'Carregando cotações' : 'Aguardando conexão'}</strong>
          <span>{connected ? 'Os ativos aparecerão aqui assim que chegarem.' : 'Inicie o Kafka e o back-end para receber dados.'}</span>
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
                      <button
                        className="asset-select"
                        onClick={() => onSelectQuote(quote.symbol)}
                        aria-label={`Ver gráfico de ${quote.symbol}`}
                      >
                        <span className="asset-cell">
                          <span className="asset-icon">{quote.symbol.slice(0, 1)}</span>
                          <span><strong>{quote.symbol}</strong><small>B3 · Ver gráfico</small></span>
                        </span>
                      </button>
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
  )
}
