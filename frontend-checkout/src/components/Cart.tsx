import { formatClp } from '../cart'
import type { CartItem } from '../types'

interface Props {
  items: CartItem[]
  total: number
  customerName: string
  loading: boolean
  error: string | null
  onCustomerNameChange: (value: string) => void
  onChangeQuantity: (id: string, quantity: number) => void
  onCheckout: () => void
}

export default function Cart({
  items,
  total,
  customerName,
  loading,
  error,
  onCustomerNameChange,
  onChangeQuantity,
  onCheckout,
}: Props) {
  return (
    <section className="rounded-xl border border-slate-200 bg-white p-6 shadow-sm">
      <h2 className="mb-4 text-lg font-semibold text-slate-800">Tu carrito</h2>

      {items.length === 0 ? (
        <p className="text-sm text-slate-500">Tu carrito esta vacio.</p>
      ) : (
        <ul className="divide-y divide-slate-100">
          {items.map((item) => (
            <li key={item.id} className="flex items-center justify-between gap-3 py-3">
              <div className="min-w-0">
                <p className="truncate font-medium text-slate-800">{item.name}</p>
                <p className="text-sm text-slate-500">{formatClp(item.unitPrice)} c/u</p>
              </div>
              <div className="flex items-center gap-2">
                <button
                  type="button"
                  aria-label="Disminuir"
                  onClick={() => onChangeQuantity(item.id, item.quantity - 1)}
                  className="h-8 w-8 rounded-lg border border-slate-200 text-slate-700 transition hover:bg-slate-100"
                >
                  -
                </button>
                <span className="w-8 text-center tabular-nums text-slate-800">{item.quantity}</span>
                <button
                  type="button"
                  aria-label="Aumentar"
                  onClick={() => onChangeQuantity(item.id, item.quantity + 1)}
                  className="h-8 w-8 rounded-lg border border-slate-200 text-slate-700 transition hover:bg-slate-100"
                >
                  +
                </button>
              </div>
            </li>
          ))}
        </ul>
      )}

      <div className="mt-4 flex items-center justify-between border-t border-slate-200 pt-4">
        <span className="text-sm text-slate-500">Total</span>
        <span className="text-xl font-semibold text-slate-900">{formatClp(total)}</span>
      </div>

      <label className="mt-5 block text-sm font-medium text-slate-700">
        Nombre del cliente
        <input
          value={customerName}
          onChange={(event) => onCustomerNameChange(event.target.value)}
          placeholder="Ej: Carlos Pinto"
          className="mt-1 w-full rounded-lg border border-slate-300 px-3 py-2 text-slate-800 outline-none transition focus:border-slate-900 focus:ring-2 focus:ring-slate-900/10"
        />
      </label>

      {error && (
        <p className="mt-3 rounded-lg bg-red-50 px-3 py-2 text-sm text-red-700">{error}</p>
      )}

      <button
        type="button"
        onClick={onCheckout}
        disabled={loading || items.length === 0}
        className="mt-5 w-full rounded-lg bg-emerald-600 px-4 py-3 font-semibold text-white transition hover:bg-emerald-500 disabled:cursor-not-allowed disabled:bg-slate-300"
      >
        {loading ? 'Redirigiendo a Webpay...' : 'Pagar con Webpay'}
      </button>
    </section>
  )
}
