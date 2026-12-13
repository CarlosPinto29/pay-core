import { useMemo, useState } from 'react'
import { createOrder } from '../api/orders'
import {
  addToCart,
  cartTotal,
  changeQuantity,
  loadCart,
  saveCart,
} from '../cart'
import Cart from '../components/Cart'
import ProductCatalog from '../components/ProductCatalog'
import { redirectToWebpay } from '../pay'
import type { CartItem, Product } from '../types'

export default function CheckoutPage() {
  const [cart, setCart] = useState<CartItem[]>(() => loadCart())
  const [customerName, setCustomerName] = useState('')
  const [loading, setLoading] = useState(false)
  const [error, setError] = useState<string | null>(null)

  const total = useMemo(() => cartTotal(cart), [cart])

  const updateCart = (next: CartItem[]) => {
    setCart(next)
    saveCart(next)
  }

  const handleAdd = (product: Product) => updateCart(addToCart(cart, product))

  const handleQuantity = (id: string, quantity: number) =>
    updateCart(changeQuantity(cart, id, quantity))

  const handleCheckout = async () => {
    setError(null)
    if (!customerName.trim()) {
      setError('Ingresa el nombre del cliente.')
      return
    }
    if (cart.length === 0) {
      setError('Agrega al menos un producto.')
      return
    }

    setLoading(true)
    try {
      const order = await createOrder({
        customerName: customerName.trim(),
        items: cart.map((item) => ({
          name: item.name,
          quantity: item.quantity,
          unitPrice: item.unitPrice,
        })),
      })
      updateCart([])
      redirectToWebpay(order)
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Ocurrio un error inesperado.')
      setLoading(false)
    }
  }

  return (
    <div className="grid gap-6 lg:grid-cols-[2fr_1fr]">
      <ProductCatalog onAdd={handleAdd} />
      <div className="lg:sticky lg:top-6 lg:self-start">
        <Cart
          items={cart}
          total={total}
          customerName={customerName}
          loading={loading}
          error={error}
          onCustomerNameChange={setCustomerName}
          onChangeQuantity={handleQuantity}
          onCheckout={handleCheckout}
        />
      </div>
    </div>
  )
}
