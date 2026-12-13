import type { CartItem, Product } from './types'

const STORAGE_KEY = 'paycore-cart'

export const PRODUCTS: Product[] = [
  { id: 'cafe-250', name: 'Cafe de grano 250g', unitPrice: 5990 },
  { id: 'te-verde', name: 'Te verde premium', unitPrice: 3490 },
  { id: 'filtro', name: 'Filtro reutilizable', unitPrice: 4990 },
  { id: 'prensa', name: 'Prensa francesa 600ml', unitPrice: 12990 },
  { id: 'molinillo', name: 'Molinillo manual', unitPrice: 9990 },
]

export function loadCart(): CartItem[] {
  try {
    const raw = localStorage.getItem(STORAGE_KEY)
    return raw ? (JSON.parse(raw) as CartItem[]) : []
  } catch {
    return []
  }
}

export function saveCart(items: CartItem[]): void {
  localStorage.setItem(STORAGE_KEY, JSON.stringify(items))
}

export function addToCart(cart: CartItem[], product: Product): CartItem[] {
  const existing = cart.find((item) => item.id === product.id)
  if (existing) {
    return cart.map((item) =>
      item.id === product.id ? { ...item, quantity: item.quantity + 1 } : item,
    )
  }
  return [...cart, { id: product.id, name: product.name, unitPrice: product.unitPrice, quantity: 1 }]
}

export function changeQuantity(cart: CartItem[], id: string, quantity: number): CartItem[] {
  if (quantity <= 0) {
    return cart.filter((item) => item.id !== id)
  }
  return cart.map((item) => (item.id === id ? { ...item, quantity } : item))
}

export function cartTotal(cart: CartItem[]): number {
  return cart.reduce((total, item) => total + item.unitPrice * item.quantity, 0)
}

export function formatClp(value: number): string {
  return new Intl.NumberFormat('es-CL', {
    style: 'currency',
    currency: 'CLP',
    maximumFractionDigits: 0,
  }).format(value)
}
