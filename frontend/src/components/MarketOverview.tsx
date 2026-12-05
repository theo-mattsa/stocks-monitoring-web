import type { MarketEvent, Quote } from '../types/market'
import { DemoControls } from './DemoControls'
import { MarketEvents } from './MarketEvents'
import { MarketSummary } from './MarketSummary'
import { QuoteTable } from './QuoteTable'

type MarketOverviewProps = {
  quotes: Quote[]
  events: MarketEvent[]
  connected: boolean
  lastUpdated: Date | null
  onSelectQuote: (symbol: string) => void
}

export function MarketOverview({
  quotes,
  events,
  connected,
  lastUpdated,
  onSelectQuote,
}: MarketOverviewProps) {
  return (
    <>
      <MarketSummary quotes={quotes} events={events}>
        <DemoControls symbols={quotes.map((quote) => quote.symbol)} />
      </MarketSummary>
      <div className="dashboard-grid">
        <QuoteTable
          quotes={quotes}
          connected={connected}
          lastUpdated={lastUpdated}
          onSelectQuote={onSelectQuote}
        />
        <MarketEvents events={events} />
      </div>
    </>
  )
}
