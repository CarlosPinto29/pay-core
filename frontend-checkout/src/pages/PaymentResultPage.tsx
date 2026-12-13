import { useEffect, useState } from 'react'
import { Link, useSearchParams } from 'react-router-dom'
import { getOrder } from '../api/orders'
import { formatClp } from '../cart'
import type { OrderResponse } from '../types'

const STATUS_LABELS: Record<string, string> = {
  PAID: 'Pago aprobado',
  FAILED: 'Pago rechazado',
  PAYMENT_PENDING: 'Pago pendiente',
  CREATED: 'Orden creada',
  CANCELLED: 'Orden cancelada',
}

function badgeClass(status: string): string {
  if (status === 'PAID') return 'bg-emerald-100 text-emerald-700'
  if (status === 'FAILED' || status === 'CANCELLED') return 'bg-red-100 text-red-700'
  return 'bg-amber-100 text-amber-700'
}

export default function PaymentResultPage() {
  const [params] = useSearchParams()
  const orderId = params.get('orderId')
  const status = params.get('status')
  const [order, setOrder] = useState<OrderResponse | null>(null)
  const [error, setError] = useState<string | null>(null)
  const [loading, setLoading] = useState(Boolean(orderId))

  useEffect(() => {
    if (!orderId) {
      return
    }
    let active = true
    getOrder(orderId)
      .then((data) => {
        if (active) setOrder(data)
      })
      .catch((err: unknown) => {
        if (active) setError(err instanceof Error ? err.message : 'No se pudo obtener la orden.')
      })
      .finally(() => {
        if (active) setLoading(false)
      })
    return () => {
      active = false
    }
  }, [orderId])

  const aborted = status === 'ABORTED'
  const failed = status === 'ERROR'

  return (
    <div className="mx-auto max-w-2xl">
      <div className="rounded-xl border border-slate-200 bg-white p-8 shadow-sm">
        {loading && <p className="text-slate-600">Cargando informacion del pago...</p>}

        {!loading && (aborted || failed) && (
          <div className="text-center">
            <p className="text-lg font-semibold text-red-600">
              {aborted ? 'Pago cancelado' : 'No pudimos confirmar el pago'}
            </p>
            <p className="mt-2 text-sm text-slate-500">
              {aborted
                ? 'La transaccion fue cancelada en Webpay. No se realizo ningun cobro.'
                : 'Ocurrio un problema al confirmar la transaccion. Intenta nuevamente.'}
            </p>
          </div>
        )}

        {!loading && error && (
          <p className="rounded-lg bg-red-50 px-3 py-2 text-sm text-red-700">{error}</p>
        )}

        {!loading && order && (
          <div>
            <div className="flex items-center justify-between">
              <h1 className="text-xl font-semibold text-slate-900">Voucher de compra</h1>
              <span className={`rounded-full px-3 py-1 text-xs font-semibold ${badgeClass(order.status)}`}>
                {STATUS_LABELS[order.status] ?? order.status}
              </span>
            </div>

            <dl className="mt-6 grid grid-cols-2 gap-3 text-sm">
              <div>
                <dt className="text-slate-500">Orden</dt>
                <dd className="font-mono text-slate-800">{order.orderId}</dd>
              </div>
              <div>
                <dt className="text-slate-500">Boleta (buy order)</dt>
                <dd className="font-mono text-slate-800">{order.buyOrder}</dd>
              </div>
              <div>
                <dt className="text-slate-500">Cliente</dt>
                <dd className="text-slate-800">{order.customerName}</dd>
              </div>
              <div>
                <dt className="text-slate-500">Fecha</dt>
                <dd className="text-slate-800">{new Date(order.createdAt).toLocaleString('es-CL')}</dd>
              </div>
            </dl>

            <ul className="mt-6 divide-y divide-slate-100">
              {order.items.map((item) => (
                <li key={item.name} className="flex items-center justify-between py-2 text-sm">
                  <span className="text-slate-700">
                    {item.name} <span className="text-slate-400">x{item.quantity}</span>
                  </span>
                  <span className="font-medium text-slate-800">{formatClp(item.subtotal)}</span>
                </li>
              ))}
            </ul>

            <div className="mt-4 flex items-center justify-between border-t border-slate-200 pt-4">
              <span className="text-sm text-slate-500">Total</span>
              <span className="text-xl font-semibold text-slate-900">{formatClp(order.total)}</span>
            </div>
          </div>
        )}

        <Link
          to="/"
          className="mt-8 inline-block rounded-lg bg-slate-900 px-4 py-2 text-sm font-medium text-white transition hover:bg-slate-700"
        >
          Volver a la tienda
        </Link>
      </div>
    </div>
  )
}
