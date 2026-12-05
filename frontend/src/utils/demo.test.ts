import { describe, expect, it, vi } from 'vitest'
import { triggerDemoScenario } from './demo'

describe('triggerDemoScenario', () => {
  it('agenda o cenário no endpoint de demo do ativo', async () => {
    const request = vi.fn().mockResolvedValue(
      new Response(JSON.stringify({ symbol: 'BBDC4', scenario: 'confirmado' }), { status: 202 }),
    )

    const result = await triggerDemoScenario('confirmado', 'BBDC4', request)

    expect(request).toHaveBeenCalledWith('/api/demo/confirmado?symbol=BBDC4', { method: 'POST' })
    expect(result).toEqual({ symbol: 'BBDC4', scenario: 'confirmado' })
  })

  it('falha com o status quando a API recusa o pedido', async () => {
    const request = vi.fn().mockResolvedValue(new Response('{}', { status: 400 }))

    await expect(triggerDemoScenario('alta', 'XPTO3', request)).rejects.toThrow('HTTP 400')
  })
})
