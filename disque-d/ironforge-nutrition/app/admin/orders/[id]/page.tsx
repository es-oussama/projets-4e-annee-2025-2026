'use client'

import { use, useState } from 'react'
import { notFound } from 'next/navigation'
import { motion } from 'framer-motion'
import Link from 'next/link'
import {
  ArrowLeft,
  Clock,
  Package,
  Truck,
  CheckCircle,
  XCircle,
  MapPin,
  Mail,
  Phone,
  CreditCard,
  Hash,
  Save,
  ChevronDown,
} from 'lucide-react'
import { getOrderById, OrderStatus } from '@/data/orders'
import { formatPrice } from '@/lib/utils'

const STATUS_CONFIG: Record<
  OrderStatus,
  { label: string; color: string; bg: string; Icon: React.ElementType }
> = {
  pending: { label: 'Pending', color: 'text-yellow-400', bg: 'bg-yellow-400/10 border-yellow-400/30', Icon: Clock },
  processing: { label: 'Processing', color: 'text-blue-400', bg: 'bg-blue-400/10 border-blue-400/30', Icon: Package },
  shipped: { label: 'Shipped', color: 'text-purple-400', bg: 'bg-purple-400/10 border-purple-400/30', Icon: Truck },
  delivered: { label: 'Delivered', color: 'text-green-400', bg: 'bg-green-400/10 border-green-400/30', Icon: CheckCircle },
  cancelled: { label: 'Cancelled', color: 'text-red-400', bg: 'bg-red-400/10 border-red-400/30', Icon: XCircle },
}

const ALL_STATUSES: OrderStatus[] = ['pending', 'processing', 'shipped', 'delivered', 'cancelled']

interface Props {
  params: Promise<{ id: string }>
}

export default function OrderDetailPage({ params }: Props) {
  const { id } = use(params)
  const order = getOrderById(id)

  if (!order) notFound()

  const [status, setStatus] = useState<OrderStatus>(order.status)
  const [tracking, setTracking] = useState(order.trackingNumber ?? '')
  const [notes, setNotes] = useState(order.notes ?? '')
  const [saved, setSaved] = useState(false)

  const cfg = STATUS_CONFIG[status]

  const handleSave = () => {
    setSaved(true)
    setTimeout(() => setSaved(false), 2000)
  }

  return (
    <div className="space-y-6 max-w-6xl mx-auto">
      {/* Back + header */}
      <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-4">
        <div className="flex items-center gap-4">
          <Link
            href="/admin/orders"
            className="p-2 rounded-xl bg-[#111111] border border-[#1e1e1e] text-gray-400 hover:text-white hover:border-[#333] transition-colors"
          >
            <ArrowLeft className="w-4 h-4" />
          </Link>
          <div>
            <h1 className="text-white font-bold text-2xl">{order.orderNumber}</h1>
            <p className="text-gray-500 text-sm mt-0.5">
              {new Date(order.date).toLocaleDateString('en-US', {
                weekday: 'long',
                year: 'numeric',
                month: 'long',
                day: 'numeric',
                hour: '2-digit',
                minute: '2-digit',
              })}
            </p>
          </div>
        </div>

        <span className={`inline-flex items-center gap-2 px-3.5 py-2 rounded-xl text-sm font-bold border ${cfg.bg} ${cfg.color}`}>
          <cfg.Icon className="w-4 h-4" />
          {cfg.label}
        </span>
      </div>

      <div className="grid grid-cols-1 xl:grid-cols-3 gap-6">
        {/* Left column — items + summary */}
        <div className="xl:col-span-2 space-y-6">
          {/* Line items */}
          <motion.div
            initial={{ opacity: 0, y: 16 }}
            animate={{ opacity: 1, y: 0 }}
            className="bg-[#111111] border border-[#1e1e1e] rounded-2xl overflow-hidden"
          >
            <div className="px-6 py-4 border-b border-[#1e1e1e]">
              <h2 className="text-white font-bold text-base">
                Order Items
                <span className="ml-2 text-gray-500 font-normal text-sm">
                  ({order.items.length} item{order.items.length !== 1 ? 's' : ''})
                </span>
              </h2>
            </div>

            <div className="divide-y divide-[#161616]">
              {order.items.map((item, i) => (
                <div key={i} className="flex items-center gap-4 px-6 py-4">
                  <img
                    src={item.productImage}
                    alt={item.productName}
                    className="w-14 h-14 rounded-xl border border-[#1e1e1e] object-cover bg-[#1a1a1a] flex-shrink-0"
                  />
                  <div className="flex-1 min-w-0">
                    <p className="text-white font-semibold text-sm truncate">{item.productName}</p>
                    <p className="text-gray-500 text-xs mt-0.5">
                      {item.selectedFlavor} · {item.selectedSize}
                    </p>
                    <p className="text-gray-600 text-xs mt-0.5">
                      Qty: <span className="text-gray-400">{item.quantity}</span> × {formatPrice(item.unitPrice)}
                    </p>
                  </div>
                  <p className="text-white font-bold text-sm flex-shrink-0">{formatPrice(item.total)}</p>
                </div>
              ))}
            </div>

            {/* Summary */}
            <div className="px-6 py-4 border-t border-[#1e1e1e] space-y-2 bg-[#0d0d0d]">
              <div className="flex justify-between text-sm">
                <span className="text-gray-500">Subtotal</span>
                <span className="text-white">{formatPrice(order.subtotal)}</span>
              </div>
              <div className="flex justify-between text-sm">
                <span className="text-gray-500">Shipping</span>
                <span className={order.shipping === 0 ? 'text-green-400 font-medium' : 'text-white'}>
                  {order.shipping === 0 ? 'Free' : formatPrice(order.shipping)}
                </span>
              </div>
              {order.discount > 0 && (
                <div className="flex justify-between text-sm">
                  <span className="text-gray-500">Discount</span>
                  <span className="text-green-400 font-medium">−{formatPrice(order.discount)}</span>
                </div>
              )}
              <div className="pt-2 border-t border-[#1e1e1e] flex justify-between">
                <span className="text-white font-bold">Total</span>
                <span className="text-brand-volt font-bold text-lg">{formatPrice(order.total)}</span>
              </div>
            </div>
          </motion.div>

          {/* Customer info */}
          <motion.div
            initial={{ opacity: 0, y: 16 }}
            animate={{ opacity: 1, y: 0 }}
            transition={{ delay: 0.08 }}
            className="bg-[#111111] border border-[#1e1e1e] rounded-2xl p-6"
          >
            <h2 className="text-white font-bold text-base mb-5">Customer</h2>
            <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
              <div className="space-y-3">
                <div className="flex items-start gap-3">
                  <div className="w-7 h-7 rounded-lg bg-[#1a1a1a] flex items-center justify-center flex-shrink-0 mt-0.5">
                    <Hash className="w-3.5 h-3.5 text-gray-500" />
                  </div>
                  <div>
                    <p className="text-gray-500 text-[11px] uppercase tracking-wider">Name</p>
                    <p className="text-white font-semibold text-sm mt-0.5">{order.customer.name}</p>
                  </div>
                </div>
                <div className="flex items-start gap-3">
                  <div className="w-7 h-7 rounded-lg bg-[#1a1a1a] flex items-center justify-center flex-shrink-0 mt-0.5">
                    <Mail className="w-3.5 h-3.5 text-gray-500" />
                  </div>
                  <div>
                    <p className="text-gray-500 text-[11px] uppercase tracking-wider">Email</p>
                    <p className="text-white text-sm mt-0.5">{order.customer.email}</p>
                  </div>
                </div>
                <div className="flex items-start gap-3">
                  <div className="w-7 h-7 rounded-lg bg-[#1a1a1a] flex items-center justify-center flex-shrink-0 mt-0.5">
                    <Phone className="w-3.5 h-3.5 text-gray-500" />
                  </div>
                  <div>
                    <p className="text-gray-500 text-[11px] uppercase tracking-wider">Phone</p>
                    <p className="text-white text-sm mt-0.5">{order.customer.phone}</p>
                  </div>
                </div>
              </div>

              <div className="space-y-3">
                <div className="flex items-start gap-3">
                  <div className="w-7 h-7 rounded-lg bg-[#1a1a1a] flex items-center justify-center flex-shrink-0 mt-0.5">
                    <MapPin className="w-3.5 h-3.5 text-gray-500" />
                  </div>
                  <div>
                    <p className="text-gray-500 text-[11px] uppercase tracking-wider">Shipping Address</p>
                    <p className="text-white text-sm mt-0.5">{order.customer.address}</p>
                    <p className="text-gray-400 text-xs">{order.customer.city}</p>
                    <p className="text-gray-400 text-xs">{order.customer.country}</p>
                  </div>
                </div>
                <div className="flex items-start gap-3">
                  <div className="w-7 h-7 rounded-lg bg-[#1a1a1a] flex items-center justify-center flex-shrink-0 mt-0.5">
                    <CreditCard className="w-3.5 h-3.5 text-gray-500" />
                  </div>
                  <div>
                    <p className="text-gray-500 text-[11px] uppercase tracking-wider">Payment</p>
                    <p className="text-white text-sm mt-0.5">{order.paymentMethod}</p>
                  </div>
                </div>
              </div>
            </div>
          </motion.div>
        </div>

        {/* Right column — actions */}
        <motion.div
          initial={{ opacity: 0, y: 16 }}
          animate={{ opacity: 1, y: 0 }}
          transition={{ delay: 0.15 }}
          className="space-y-6"
        >
          {/* Update status */}
          <div className="bg-[#111111] border border-[#1e1e1e] rounded-2xl p-6">
            <h2 className="text-white font-bold text-base mb-4">Update Status</h2>
            <div className="space-y-2">
              {ALL_STATUSES.map((s) => {
                const c = STATUS_CONFIG[s]
                const active = status === s
                return (
                  <button
                    key={s}
                    onClick={() => setStatus(s)}
                    className={`w-full flex items-center gap-3 px-4 py-3 rounded-xl border text-sm font-medium transition-colors ${
                      active
                        ? `${c.bg} ${c.color} border-current`
                        : 'bg-[#0d0d0d] border-[#1e1e1e] text-gray-500 hover:text-white hover:border-[#333]'
                    }`}
                  >
                    <c.Icon className="w-4 h-4 flex-shrink-0" />
                    {c.label}
                    {active && (
                      <span className="ml-auto text-[10px] font-bold uppercase tracking-wider opacity-70">
                        Current
                      </span>
                    )}
                  </button>
                )
              })}
            </div>
          </div>

          {/* Tracking + notes */}
          <div className="bg-[#111111] border border-[#1e1e1e] rounded-2xl p-6 space-y-4">
            <h2 className="text-white font-bold text-base">Shipping Details</h2>

            <div>
              <label className="block text-gray-500 text-xs uppercase tracking-wider mb-1.5">
                Tracking Number
              </label>
              <input
                type="text"
                value={tracking}
                onChange={(e) => setTracking(e.target.value)}
                placeholder="e.g. UPS-1Z999AA10123456"
                className="w-full px-3.5 py-2.5 bg-[#0d0d0d] border border-[#1e1e1e] text-white text-sm rounded-xl focus:outline-none focus:border-brand-red transition-colors placeholder-gray-700"
              />
            </div>

            <div>
              <label className="block text-gray-500 text-xs uppercase tracking-wider mb-1.5">
                Internal Notes
              </label>
              <textarea
                value={notes}
                onChange={(e) => setNotes(e.target.value)}
                rows={3}
                placeholder="Add a note about this order…"
                className="w-full px-3.5 py-2.5 bg-[#0d0d0d] border border-[#1e1e1e] text-white text-sm rounded-xl focus:outline-none focus:border-brand-red transition-colors placeholder-gray-700 resize-none"
              />
            </div>

            <button
              onClick={handleSave}
              className={`w-full flex items-center justify-center gap-2 py-2.5 rounded-xl text-sm font-bold transition-colors ${
                saved
                  ? 'bg-green-500/15 text-green-400 border border-green-500/30'
                  : 'bg-brand-red hover:bg-brand-red-dark text-white'
              }`}
            >
              <Save className="w-4 h-4" />
              {saved ? 'Saved!' : 'Save Changes'}
            </button>
          </div>

          {/* Quick info */}
          <div className="bg-[#111111] border border-[#1e1e1e] rounded-2xl p-6">
            <h2 className="text-white font-bold text-base mb-4">Order Info</h2>
            <div className="space-y-3">
              {[
                { label: 'Order ID', value: order.id },
                { label: 'Order #', value: order.orderNumber },
                {
                  label: 'Date',
                  value: new Date(order.date).toLocaleDateString('en-US', {
                    month: 'short',
                    day: 'numeric',
                    year: 'numeric',
                  }),
                },
                { label: 'Items', value: `${order.items.length} product${order.items.length !== 1 ? 's' : ''}` },
                { label: 'Total', value: formatPrice(order.total) },
              ].map(({ label, value }) => (
                <div key={label} className="flex items-center justify-between">
                  <span className="text-gray-500 text-xs">{label}</span>
                  <span className="text-gray-300 text-xs font-medium">{value}</span>
                </div>
              ))}
            </div>
          </div>
        </motion.div>
      </div>
    </div>
  )
}
