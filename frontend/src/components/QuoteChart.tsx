import type { QuotePoint } from '../types/market'
import { currency } from '../utils/market'

type QuoteChartProps = {
  symbol: string
  points: QuotePoint[]
}

export function QuoteChart({ symbol, points }: QuoteChartProps) {
  const chart = { width: 800, height: 320, left: 92, right: 24, top: 24, bottom: 42 }
  const plotWidth = chart.width - chart.left - chart.right
  const plotHeight = chart.height - chart.top - chart.bottom
  const prices = points.map((point) => point.price)
  const minimum = prices.length ? Math.min(...prices) : 0
  const maximum = prices.length ? Math.max(...prices) : 1
  const padding = Math.max((maximum - minimum) * 0.15, maximum * 0.002, 0.01)
  const lowerBound = minimum - padding
  const upperBound = maximum + padding
  const coordinates = points.map((point, index) => ({
    x: chart.left + (points.length > 1 ? (index / (points.length - 1)) * plotWidth : plotWidth),
    y: chart.top + ((upperBound - point.price) / (upperBound - lowerBound)) * plotHeight,
  }))
  const line = coordinates.map(({ x, y }) => `${x},${y}`).join(' ')

  return (
    <div className="chart-container">
      <svg
        className="quote-chart"
        viewBox={`0 0 ${chart.width} ${chart.height}`}
        role="img"
        aria-label={`Gráfico da cotação de ${symbol}`}
      >
        {[0, 1, 2, 3, 4].map((step) => {
          const y = chart.top + (step / 4) * plotHeight
          const value = upperBound - (step / 4) * (upperBound - lowerBound)
          return (
            <g key={step}>
              <line className="chart-gridline" x1={chart.left} x2={chart.width - chart.right} y1={y} y2={y} />
              <text className="chart-axis-label" x={chart.left - 12} y={y + 4} textAnchor="end">
                {currency.format(value)}
              </text>
            </g>
          )
        })}
        <text className="chart-time-label" x={chart.left} y={chart.height - 12}>
          {points[0] ? new Date(points[0].timestamp).toLocaleTimeString('pt-BR') : ''}
        </text>
        <text className="chart-time-label" x={chart.width - chart.right} y={chart.height - 12} textAnchor="end">
          {points.length > 1 ? new Date(points[points.length - 1].timestamp).toLocaleTimeString('pt-BR') : ''}
        </text>
        {coordinates.length > 1 && <polyline className="chart-line" points={line} />}
        {coordinates.length > 0 && (
          <circle
            className="chart-current-point"
            cx={coordinates[coordinates.length - 1].x}
            cy={coordinates[coordinates.length - 1].y}
            r="5"
          />
        )}
      </svg>
      {points.length < 2 && (
        <p className="chart-hint">Aguardando novas cotações para traçar o histórico.</p>
      )}
    </div>
  )
}
