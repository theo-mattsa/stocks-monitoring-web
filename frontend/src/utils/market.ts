import type { MarketEvent, Quote } from '../types/market'

export const currency = new Intl.NumberFormat('pt-BR', {
  style: 'currency',
  currency: 'BRL',
})

export const wholeNumber = new Intl.NumberFormat('pt-BR', {
  maximumFractionDigits: 0,
})

export const percent = (value: number) =>
  `${value >= 0 ? '+' : ''}${(value * 100).toFixed(2)}%`

export function quoteChange(quote: Quote) {
  if (!quote.previousClose || quote.previousClose <= 0) return null
  return (quote.price - quote.previousClose) / quote.previousClose
}

export function eventTitle(type: string) {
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

export function eventDescription(event: MarketEvent) {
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

export function eventTone(type: string) {
  if (type === 'DAY_LOW_REACHED') return 'negative'
  if (type === 'VOLUME_SURGE') return 'warning'
  return 'positive'
}
