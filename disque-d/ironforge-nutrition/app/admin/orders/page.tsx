'use client'

import { useState, useMemo } from 'react'
import { motion } from 'framer-motion'
import Link from 'next/link'
import {
  Search,
  Filter,
  ArrowUpDown,
  Clock,
  Package,
  Truck,
  CheckCircle,
  XCircle,
  Eye,
  ChevronDown,
} from 'lucide-react'
import { orders, OrderStatus } from '@/data/orders'
import { formatPrice } from '@/lib/utils'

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

const STATUS_FILTERS: { value: OrderStatus | 'all'; label: string }[] = [
  { value: 'all', label: 'All Orders' },
  { value: 'pending', label: 'Pending' },
  { value: 'processing', label: 'Processing' },
  { value: 'shipped', label: 'Shipped' },
  { value: 'delivered', label: 'Delivered' },
  { value: 'cancelled', label: 'Cancelled' },
]

export default function OrdersPage() {
  const [search, setSearch] = useState('')
  const [statusFilter, setStatusFilter] = useState<OrderStatus | 'all'>('all')
  const [sortBy, setSortBy] = useState<'date' | 'total' | 'status'>('date')
  const [sortDir, setSortDir] = useState<'asc' | 'desc'>('desc')

  const toggleSort = (col: typeof sortBy) => {
    if (sortBy === col) setSortDir((d) => (d === 'asc' ? 'desc' : 'asc'))
    else {
      setSortBy(col)
      setSortDir('desc')
    }
  }

  const filtered = useMemo(() => {
    let list = [...orders]
    if (statusFilter !== 'all') list = list.filter((o) => o.status === statusFilter)
    if (search) {
      const q = search.toLowerCase()
      list = list.filter(
        (o) =>
          o.orderNumber.toLowerCase().includes(q) ||
          o.customer.name.toLowerCase().includes(q) ||
          o.customer.email.toLowerCase().includes(q),
      )
    }
    list.sort((a, b) => {
      let diff = 0
      if (sortBy === 'date') diff = new Date(a.date).getTime() - new Date(b.date).getTime()
      if (sortBy === 'total') diff = a.total - b.total
      if (sortBy === 'status') diff = a.status.localeCompare(b.status)
      return sortDir === 'asc' ? diff : -diff
    })
    return list
  }, [search, statusFilter, sortBy, sortDir])

  const totalRevenue = filtered
    .filter((o) => o.status !== 'cancelled')
    .reduce((s, o) => s + o.total, 0)

  return (
    <div className="space-y-6 max-w-7xl mx-auto">
      {/* Header */}
      <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-4">
        <div>
          <h1 className="text-white font-bold text-2xl">Orders</h1>
          <p className="text-gray-500 text-sm mt-1">
            {filtered.length} order{filtered.length !== 1 ? 's' : ''} —{' '}
            <span className="text-brand-volt font-semibold">{formatPrice(totalRevenue)}</span> revenue
          </p>
        </div>
      </div>

      {/* Filters bar */}
      <div className="flex flex-col sm:flex-row gap-3">
        {/* Search */}
        <div className="relative flex-1 max-w-sm">
          <Search className="absolute left-3 top-1/2 -translate-y-1/2 w-4 h-4 text-gray-500" />
          <input
            type="text"
            value={search}
            onChange={(e) => setSearch(e.target.value)}
            placeholder="Search by order, name or email…"
            className="w-full pl-10 pr-4 py-2.5 bg-[#111111] border border-[#1e1e1e] text-white text-sm rounded-xl focus:outline-none focus:border-brand-red transition-colors placeholder-gray-600"
          />
        </div>

        {/* Status filter */}
        <div className="relative">
          <Filter className="absolute left-3 top-1/2 -translate-y-1/2 w-4 h-4 text-gray-500" />
          <select
            value={statusFilter}
            onChange={(e) => setStatusFilter(e.target.value as OrderStatus | 'all')}
            className="appearance-none pl-10 pr-8 py-2.5 bg-[#111111] border border-[#1e1e1e] text-white text-sm rounded-xl focus:outline-none focus:border-brand-red transition-colors cursor-pointer"
          >
            {STATUS_FILTERS.map((f) => (
              <option key={f.value} value={f.value}>
                {f.label}
              </option>
            ))}
          </select>
          <ChevronDown className="absolute right-3 top-1/2 -translate-y-1/2 w-4 h-4 text-gray-500 pointer-events-none" />
        </div>
      </div>

      {/* Status tab pills */}
      <div className="flex gap-2 overflow-x-auto pb-1">
        {STATUS_FILTERS.map((f) => {
          const count = f.value === 'all' ? orders.length : orders.filter((o) => o.status === f.value).length
          return (
            <button
              key={f.value}
              onClick={() => setStatusFilter(f.value as OrderStatus | 'all')}
              className={`flex-shrink-0 flex items-center gap-1.5 px-3 py-1.5 rounded-lg text-xs font-semibold border transition-colors ${
                statusFilter === f.value
                  ? 'bg-brand-red/15 text-brand-red border-brand-red/30'
                  : 'bg-[#111111] text-gray-500 border-[#1e1e1e] hover:text-white hover:border-[#333]'
              }`}
            >
              {f.label}
              <span className={`text-[10px] rounded-full px-1.5 py-0.5 ${
                statusFilter === f.value ? 'bg-brand-red/20 text-brand-red' : 'bg-[#1e1e1e] text-gray-600'
              }`}>
                {count}
              </span>
            </button>
          )
        })}
      </div>

      {/* Table */}
      <motion.div
        initial={{ opacity: 0, y: 16 }}
        animate={{ opacity: 1, y: 0 }}
        className="bg-[#111111] border border-[#1e1e1e] rounded-2xl overflow-hidden"
      >
        <div className="overflow-x-auto">
          <table className="w-full min-w-[700px]">
            <thead>
              <tr className="border-b border-[#1e1e1e]">
                {[
                  { key: 'date', label: 'Order' },
                  { key: null, label: 'Customer' },
                  { key: null, label: 'Items' },
                  { key: 'total', label: 'Total' },
                  { key: 'status', label: 'Status' },
                  { key: null, label: '' },
                ].map(({ key, label }) => (
                  <th
                    key={label || 'actions'}
                    className="text-left px-6 py-3.5"
                    onClick={key ? () => toggleSort(key as typeof sortBy) : undefined}
                  >
                    <span
                      className={`inline-flex items-center gap-1.5 text-[11px] text-gray-500 font-semibold uppercase tracking-wider ${
                        key ? 'cursor-pointer hover:text-white transition-colors' : ''
                      }`}
                    >
                      {label}
                      {key && <ArrowUpDown className="w-3 h-3" />}
                    </span>
                  </th>
                ))}
              </tr>
            </thead>
            <tbody className="divide-y divide-[#161616]">
              {filtered.length === 0 ? (
                <tr>
                  <td colSpan={6} className="px-6 py-16 text-center text-gray-500 text-sm">
                    No orders match your filters.
                  </td>
                </tr>
              ) : (
                filtered.map((order) => {
                  const cfg = STATUS_CONFIG[order.status]
                  return (
                    <tr
                      key={order.id}
                      className="hover:bg-[#161616] transition-colors group"
                    >
                      <td className="px-6 py-4">
                        <p className="text-white font-semibold text-sm">{order.orderNumber}</p>
                        <p className="text-gray-600 text-xs mt-0.5">
                          {new Date(order.date).toLocaleDateString('en-US', {
                            month: 'short',
                            day: 'numeric',
                            year: 'numeric',
                          })}{' '}
                          ·{' '}
                          {new Date(order.date).toLocaleTimeString('en-US', {
                            hour: '2-digit',
                            minute: '2-digit',
                          })}
                        </p>
                      </td>
                      <td className="px-6 py-4">
                        <p className="text-white text-sm font-medium">{order.customer.name}</p>
                        <p className="text-gray-500 text-xs mt-0.5">{order.customer.email}</p>
                      </td>
                      <td className="px-6 py-4">
                        <div className="flex items-center gap-2">
                          <div className="flex -space-x-2">
                            {order.items.slice(0, 3).map((item, i) => (
                              <img
                                key={i}
                                src={item.productImage}
                                alt={item.productName}
                                className="w-8 h-8 rounded-lg border-2 border-[#111111] object-cover bg-[#1a1a1a]"
                              />
                            ))}
                          </div>
                          <span className="text-gray-400 text-xs">
                            {order.items.length} item{order.items.length !== 1 ? 's' : ''}
                          </span>
                        </div>
                      </td>
                      <td className="px-6 py-4">
                        <p className="text-white font-bold text-sm">{formatPrice(order.total)}</p>
                        {order.discount > 0 && (
                          <p className="text-green-500 text-[11px]">-{formatPrice(order.discount)} disc.</p>
                        )}
                      </td>
                      <td className="px-6 py-4">
                        <span
                          className={`inline-flex items-center gap-1.5 px-2.5 py-1 rounded-lg text-[11px] font-bold border ${cfg.bg} ${cfg.color}`}
                        >
                          <cfg.Icon className="w-3 h-3" />
                          {cfg.label}
                        </span>
                      </td>
                      <td className="px-6 py-4">
                        <Link
                          href={`/admin/orders/${order.id}`}
                          className="flex items-center gap-1.5 text-gray-500 hover:text-white text-xs font-medium transition-colors opacity-0 group-hover:opacity-100"
                        >
                          <Eye className="w-3.5 h-3.5" />
                          View
                        </Link>
                      </td>
                    </tr>
                  )
                })
              )}
            </tbody>
          </table>
        </div>
      </motion.div>
    </div>
  )
}
