export type DemoScenario = 'alta' | 'queda' | 'volume' | 'confirmado'

export type DemoTrigger = {
  symbol: string
  scenario: DemoScenario
}

export const DEMO_SCENARIOS: { id: DemoScenario; label: string }[] = [
  { id: 'alta', label: 'Alta' },
  { id: 'queda', label: 'Queda' },
  { id: 'volume', label: 'Volume' },
  { id: 'confirmado', label: 'Confirmado' },
]

export async function triggerDemoScenario(
  scenario: DemoScenario,
  symbol: string,
  request: typeof fetch = fetch,
): Promise<DemoTrigger> {
  const response = await request(`/api/demo/${scenario}?symbol=${encodeURIComponent(symbol)}`, {
    method: 'POST',
  })
  if (!response.ok) {
    throw new Error(`Não foi possível disparar o cenário (HTTP ${response.status})`)
  }
  return response.json() as Promise<DemoTrigger>
}
