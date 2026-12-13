import type { CreateOrderRequest, OrderResponse } from '../types'

const BASE = '/api/v1/orders'

async function parseError(res: Response): Promise<string> {
  try {
    const body = await res.json()
    if (Array.isArray(body?.details) && body.details.length > 0) {
      return `${body.message}: ${body.details.join(', ')}`
    }
    return typeof body?.message === 'string' ? body.message : `Error ${res.status}`
  } catch {
    return `Error ${res.status}`
  }
}

export async function createOrder(request: CreateOrderRequest): Promise<OrderResponse> {
  const res = await fetch(BASE, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(request),
  })
  if (!res.ok) {
    throw new Error(await parseError(res))
  }
  return (await res.json()) as OrderResponse
}

export async function getOrder(orderId: string): Promise<OrderResponse> {
  const res = await fetch(`${BASE}/${encodeURIComponent(orderId)}`)
  if (!res.ok) {
    throw new Error(await parseError(res))
  }
  return (await res.json()) as OrderResponse
}
