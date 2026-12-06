import { useState } from 'react'
import { DEMO_SCENARIOS, triggerDemoScenario, type DemoScenario } from '../utils/demo'

type DemoControlsProps = {
  symbols: string[]
}

type DemoStatus = {
  error: boolean
  text: string
}

export function DemoControls({ symbols }: DemoControlsProps) {
  const [chosenSymbol, setChosenSymbol] = useState('')
  const [pending, setPending] = useState(false)
  const [status, setStatus] = useState<DemoStatus | null>(null)
  const symbol = chosenSymbol || symbols[0] || ''

  const trigger = async (scenario: DemoScenario, label: string) => {
    setPending(true)
    try {
      const result = await triggerDemoScenario(scenario, symbol)
      setStatus({ error: false, text: `${label} agendado em ${result.symbol}: entra na próxima cotação.` })
    } catch (error) {
      setStatus({ error: true, text: error instanceof Error ? error.message : 'Falha ao disparar o cenário' })
    } finally {
      setPending(false)
    }
  }

  return (
    <article className="metric-card demo-card">
      <div className="metric-label">Modo demonstração <span className="metric-symbol">▸</span></div>
      <div className="demo-row">
        <select
          className="demo-select"
          aria-label="Ativo do cenário"
          value={symbol}
          onChange={(event) => setChosenSymbol(event.target.value)}
          disabled={symbols.length === 0}
        >
          {symbols.map((option) => (
            <option key={option} value={option}>{option}</option>
          ))}
        </select>
        {DEMO_SCENARIOS.map(({ id, label }) => (
          <button
            key={id}
            className="demo-button"
            type="button"
            disabled={pending || !symbol}
            onClick={() => void trigger(id, label)}
          >
            {label}
          </button>
        ))}
      </div>
      <span className={`metric-note ${status?.error ? 'negative-text' : ''}`} role="status">
        {status?.text ?? 'Dispara um cenário que passa pela topologia Kafka Streams.'}
      </span>
    </article>
  )
}
