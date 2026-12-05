import type { MarketEvent } from '../types/market'
import { eventDescription, eventTitle, eventTone } from '../utils/market'

type MarketEventsProps = {
  events: MarketEvent[]
}

export function MarketEvents({ events }: MarketEventsProps) {
  return (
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
  )
}
