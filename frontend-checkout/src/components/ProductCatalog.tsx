import { formatClp, PRODUCTS } from '../cart'
import type { Product } from '../types'

interface Props {
  onAdd: (product: Product) => void
}

export default function ProductCatalog({ onAdd }: Props) {
  return (
    <section>
      <h2 className="mb-4 text-lg font-semibold text-slate-800">Productos</h2>
      <div className="grid gap-4 sm:grid-cols-2">
        {PRODUCTS.map((product) => (
          <article
            key={product.id}
            className="flex flex-col justify-between rounded-xl border border-slate-200 bg-white p-4 shadow-sm transition hover:shadow-md"
          >
            <div>
              <h3 className="font-medium text-slate-800">{product.name}</h3>
              <p className="mt-1 text-sm text-slate-500">{formatClp(product.unitPrice)}</p>
            </div>
            <button
              type="button"
              onClick={() => onAdd(product)}
              className="mt-4 rounded-lg bg-slate-900 px-3 py-2 text-sm font-medium text-white transition hover:bg-slate-700"
            >
              Agregar al carrito
            </button>
          </article>
        ))}
      </div>
    </section>
  )
}
