import type { OrderResponse } from './types'

export function redirectToWebpay(order: OrderResponse): void {
  if (!order.redirectUrl || !order.tokenWs) {
    throw new Error('La orden no contiene la informacion de Webpay')
  }
  const form = document.createElement('form')
  form.method = 'POST'
  form.action = order.redirectUrl

  const token = document.createElement('input')
  token.type = 'hidden'
  token.name = 'token_ws'
  token.value = order.tokenWs

  form.appendChild(token)
  document.body.appendChild(form)
  form.submit()
}
