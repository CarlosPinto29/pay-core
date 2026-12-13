import { Route, Routes } from 'react-router-dom'
import CheckoutPage from './pages/CheckoutPage'
import PaymentResultPage from './pages/PaymentResultPage'

export default function App() {
  return (
    <div className="min-h-screen bg-slate-50">
      <header className="border-b border-slate-200 bg-white">
        <div className="mx-auto flex max-w-5xl items-center justify-between px-4 py-4">
          <span className="text-lg font-bold tracking-tight text-slate-900">
            PayCore<span className="text-emerald-600">.</span>
          </span>
          <span className="text-sm text-slate-500">Checkout Webpay Plus</span>
        </div>
      </header>

      <main className="mx-auto max-w-5xl px-4 py-8">
        <Routes>
          <Route path="/" element={<CheckoutPage />} />
          <Route path="/payment/result" element={<PaymentResultPage />} />
        </Routes>
      </main>
    </div>
  )
}
