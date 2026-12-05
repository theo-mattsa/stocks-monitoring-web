export type ApiHealth = {
  status: string
  service: string
}

export type Quote = {
  symbol: string
  timestamp: string
  price: number
  previousClose: number | null
  dayHigh: number | null
  dayLow: number | null
  volume: number | null
}

export type QuotePoint = {
  timestamp: string
  price: number
}

export type MarketEvent = {
  type: string
  symbol: string
  timestamp: string
  currentPrice?: number
  previousPrice?: number
  changePercent?: number
  intervalVolume?: number
  averageIntervalVolume?: number
}
