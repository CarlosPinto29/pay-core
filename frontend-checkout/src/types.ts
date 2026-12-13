export interface CartItem {
  id: string
  name: string
  unitPrice: number
  quantity: number
}

export interface OrderItemRequest {
  name: string
  quantity: number
  unitPrice: number
}

export interface CreateOrderRequest {
  customerName: string
  items: OrderItemRequest[]
}

export interface OrderItemResponse {
  name: string
  quantity: number
  unitPrice: number
  subtotal: number
}

export interface OrderResponse {
  orderId: string
  customerName: string
  items: OrderItemResponse[]
  total: number
  buyOrder: string
  status: string
  tokenWs: string | null
  redirectUrl: string | null
  createdAt: string
  updatedAt: string
}

export interface Product {
  id: string
  name: string
  unitPrice: number
}
