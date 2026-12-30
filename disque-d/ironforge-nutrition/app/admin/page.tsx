'use client'

import { motion } from 'framer-motion'
import Link from 'next/link'
import {
  DollarSign,
  ShoppingBag,
  Clock,
  TrendingUp,
  ArrowRight,
  Package,
  Truck,
  CheckCircle,
  XCircle,
} from 'lucide-react'
import { orders, orderStats } from '@/data/orders'
import { formatPrice } from '@/lib/utils'
import { OrderStatus } from '@/data/orders'

const STATUS_CONFIG: Record<
  OrderStatus,
  { label: string; color: string; bg: string; Icon: React.ElementType }
> = {
  pending: { label: 'Pending', color: 'text-yellow-400', bg: 'bg-yellow-400/10 border-yellow-400/20', Icon: Clock },
  processing: { label: 'Processing', color: 'text-blue-400', bg: 'bg-blue-400/10 border-blue-400/20', Icon: Package },
  shipped: { label: 'Shipped', color: 'text-purple-400', bg: 'bg-purple-400/10 border-purple-400/20', Icon: Truck },
  delivered: { label: 'Delivered', color: 'text-green-400', bg: 'bg-green-400/10 border-green-400/20', Icon: CheckCircle },
  cancelled: { label: 'Cancelled', color: 'text-red-400', bg: 'bg-red-400/10 border-red-400/20', Icon: XCircle },
}

const STAT_CARDS = [
  {
    label: 'Total Revenue',
    value: formatPrice(orderStats.totalRevenue),
    sub: 'All time, excl. cancelled',
    Icon: DollarSign,
    color: 'text-brand-volt',
    bg: 'bg-brand-volt/10',
  },
  {
    label: 'Total Orders',
    value: orderStats.totalOrders,
    sub: `${orderStats.cancelled} cancelled`,
    Icon: ShoppingBag,
    color: 'text-blue-400',
    bg: 'bg-blue-400/10',
  },
  {
    label: 'Avg. Order Value',
    value: formatPrice(orderStats.avgOrderValue),
    sub: 'Excl. cancelled orders',
    Icon: TrendingUp,
    color: 'text-purple-400',
    bg: 'bg-purple-400/10',
  },
  {
    label: 'Pending Action',
    value: orderStats.pending + orderStats.processing,
    sub: `${orderStats.pending} pending, ${orderStats.processing} processing`,
    Icon: Clock,
    color: 'text-brand-red',
    bg: 'bg-brand-red/10',
  },
]

const STATUS_SUMMARY = [
  { key: 'pending', label: 'Pending', count: orderStats.pending, color: 'bg-yellow-400' },
  { key: 'processing', label: 'Processing', count: orderStats.processing, color: 'bg-blue-400' },
  { key: 'shipped', label: 'Shipped', count: orderStats.shipped, color: 'bg-purple-400' },
  { key: 'delivered', label: 'Delivered', count: orderStats.delivered, color: 'bg-green-400' },
  { key: 'cancelled', label: 'Cancelled', count: orderStats.cancelled, color: 'bg-red-400' },
]

export default function AdminDashboard() {
  const recentOrders = [...orders]
    .sort((a, b) => new Date(b.date).getTime() - new Date(a.date).getTime())
    .slice(0, 6)

  return (
    <div className="space-y-8 max-w-7xl mx-auto">
      {/* Header */}
      <div>
        <h1 className="text-white font-bold text-2xl">Dashboard</h1>
        <p className="text-gray-500 text-sm mt-1">Welcome back — here's what's happening today.</p>
      </div>

      {/* Stat cards */}
      <div className="grid grid-cols-1 sm:grid-cols-2 xl:grid-cols-4 gap-4">
        {STAT_CARDS.map((card, i) => (
          <motion.div
            key={card.label}
            initial={{ opacity: 0, y: 16 }}
            animate={{ opacity: 1, y: 0 }}
            transition={{ delay: i * 0.08 }}
            className="bg-[#111111] border border-[#1e1e1e] rounded-2xl p-5"
          >
            <div className="flex items-start justify-between mb-4">
              <div className={`w-10 h-10 rounded-xl ${card.bg} flex items-center justify-center`}>
                <card.Icon className={`w-5 h-5 ${card.color}`} />
              </div>
            </div>
            <p className={`text-2xl font-bold ${card.color}`}>{card.value}</p>
            <p className="text-white font-semibold text-sm mt-1">{card.label}</p>
            <p className="text-gray-600 text-xs mt-0.5">{card.sub}</p>
          </motion.div>
        ))}
      </div>

      <div className="grid grid-cols-1 xl:grid-cols-3 gap-6">
        {/* Recent orders table */}
        <motion.div
          initial={{ opacity: 0, y: 20 }}
          animate={{ opacity: 1, y: 0 }}
          transition={{ delay: 0.3 }}
          className="xl:col-span-2 bg-[#111111] border border-[#1e1e1e] rounded-2xl overflow-hidden"
        >
          <div className="flex items-center justify-between px-6 py-4 border-b border-[#1e1e1e]">
            <h2 className="text-white font-bold text-base">Recent Orders</h2>
            <Link
              href="/admin/orders"
              className="flex items-center gap-1 text-brand-red text-sm font-medium hover:text-brand-red-light transition-colors"
            >
              View all <ArrowRight className="w-3.5 h-3.5" />
            </Link>
          </div>
          <div className="overflow-x-auto">
            <table className="w-full">
              <thead>
                <tr className="border-b border-[#1e1e1e]">
                  {['Order', 'Customer', 'Items', 'Total', 'Status'].map((h) => (
                    <th
                      key={h}
                      className="text-left text-[11px] text-gray-500 font-semibold uppercase tracking-wider px-6 py-3"
                    >
                      {h}
                    </th>
                  ))}
                </tr>
              </thead>
              <tbody className="divide-y divide-[#1a1a1a]">
                {recentOrders.map((order) => {
                  const cfg = STATUS_CONFIG[order.status]
                  return (
                    <tr key={order.id} className="hover:bg-[#161616] transition-colors group">
                      <td className="px-6 py-3.5">
                        <Link
                          href={`/admin/orders/${order.id}`}
                          className="text-white font-semibold text-sm hover:text-brand-red transition-colors"
                        >
                          {order.orderNumber}
                        </Link>
                        <p className="text-gray-600 text-xs">
                          {new Date(order.date).toLocaleDateString('en-US', {
                            month: 'short',
                            day: 'numeric',
                            hour: '2-digit',
                            minute: '2-digit',
                          })}
                        </p>
                      </td>
                      <td className="px-6 py-3.5">
                        <p className="text-white text-sm">{order.customer.name}</p>
                        <p className="text-gray-500 text-xs">{order.customer.email}</p>
                      </td>
                      <td className="px-6 py-3.5">
                        <span className="text-gray-400 text-sm">
                          {order.items.length} item{order.items.length !== 1 ? 's' : ''}
                        </span>
                      </td>
                      <td className="px-6 py-3.5">
                        <span className="text-white font-semibold text-sm">
                          {formatPrice(order.total)}
                        </span>
                      </td>
                      <td className="px-6 py-3.5">
                        <span
                          className={`inline-flex items-center gap-1.5 px-2.5 py-1 rounded-lg text-[11px] font-bold border ${cfg.bg} ${cfg.color}`}
                        >
                          <cfg.Icon className="w-3 h-3" />
                          {cfg.label}
                        </span>
                      </td>
                    </tr>
                  )
                })}
              </tbody>
            </table>
          </div>
        </motion.div>

        {/* Order status breakdown */}
        <motion.div
          initial={{ opacity: 0, y: 20 }}
          animate={{ opacity: 1, y: 0 }}
          transition={{ delay: 0.4 }}
          className="bg-[#111111] border border-[#1e1e1e] rounded-2xl p-6"
        >
          <h2 className="text-white font-bold text-base mb-6">Order Status</h2>
          <div className="space-y-4">
            {STATUS_SUMMARY.map((s) => {
              const pct = Math.round((s.count / orderStats.totalOrders) * 100)
              return (
                <div key={s.key}>
                  <div className="flex items-center justify-between mb-1.5">
                    <span className="text-gray-400 text-sm">{s.label}</span>
                    <span className="text-white font-semibold text-sm">{s.count}</span>
                  </div>
                  <div className="w-full h-1.5 bg-[#1e1e1e] rounded-full overflow-hidden">
                    <div
                      className={`h-full rounded-full ${s.color}`}
                      style={{ width: `${pct}%` }}
                    />
                  </div>
                  <p className="text-gray-600 text-[11px] mt-1">{pct}% of total</p>
                </div>
              )
            })}
          </div>

          {/* Quick actions */}
          <div className="mt-8 space-y-2">
            <p className="text-gray-500 text-xs uppercase tracking-wider font-semibold mb-3">
              Quick Actions
            </p>
            <Link
              href="/admin/orders?status=pending"
              className="flex items-center justify-between w-full p-3 bg-yellow-400/10 border border-yellow-400/20 rounded-xl hover:border-yellow-400/40 transition-colors group"
            >
              <span className="text-yellow-400 text-sm font-medium">Review pending orders</span>
              <ArrowRight className="w-4 h-4 text-yellow-400 group-hover:translate-x-1 transition-transform" />
            </Link>
            <Link
              href="/admin/orders?status=processing"
              className="flex items-center justify-between w-full p-3 bg-blue-400/10 border border-blue-400/20 rounded-xl hover:border-blue-400/40 transition-colors group"
            >
              <span className="text-blue-400 text-sm font-medium">Mark orders as shipped</span>
              <ArrowRight className="w-4 h-4 text-blue-400 group-hover:translate-x-1 transition-transform" />
            </Link>
          </div>
        </motion.div>
      </div>
    </div>
  )
}
