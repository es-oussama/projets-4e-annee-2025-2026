'use client'

import { motion } from 'framer-motion'
import Link from 'next/link'
import { Package, ArrowRight, Star } from 'lucide-react'
import { bundles } from '@/data/bundles'
import { products } from '@/data/products'
import { formatPrice, getDiscount } from '@/lib/utils'
import { useCart } from '@/context/CartContext'

const GOAL_LABELS: Record<string, string> = {
  bulk: 'Best for Bulking',
  cut: 'Best for Cutting',
  strength: 'Best for Strength',
  endurance: 'Best for Endurance',
}

const GOAL_COLORS: Record<string, { bg: string; text: string; border: string }> = {
  bulk: { bg: 'bg-orange-500/15', text: 'text-orange-400', border: 'border-orange-500/30' },
  cut: { bg: 'bg-sky-500/15', text: 'text-sky-400', border: 'border-sky-500/30' },
  strength: { bg: 'bg-brand-red/15', text: 'text-brand-red', border: 'border-brand-red/30' },
  endurance: { bg: 'bg-green-500/15', text: 'text-green-400', border: 'border-green-500/30' },
}

export default function BundlesPage() {
  const { addItem } = useCart()

  const handleAddBundle = (bundle: (typeof bundles)[0]) => {
    const bundleProducts = bundle.productIds
      .map((id) => products.find((p) => p.id === id))
      .filter(Boolean) as typeof products

    bundleProducts.forEach((p) => {
      addItem(p, p.flavors[0], p.sizes[0])
    })
  }

  return (
    <div className="min-h-screen bg-brand-dark pt-20">
      {/* Hero banner */}
      <div className="relative py-20 px-4 overflow-hidden bg-brand-card border-b border-brand-border">
        <div className="absolute inset-0 bg-gradient-to-br from-brand-red/5 via-transparent to-brand-volt/5 pointer-events-none" />
        <div className="relative max-w-4xl mx-auto text-center">
          <div className="inline-flex items-center gap-2 mb-4 bg-brand-volt/10 border border-brand-volt/30 rounded-full px-4 py-2">
            <Package className="w-4 h-4 text-brand-volt" />
            <span className="text-brand-volt text-xs font-bold uppercase tracking-widest">
              Best Value
            </span>
          </div>
          <h1 className="font-display text-5xl md:text-7xl text-white tracking-wide mb-4">
            STACKS & BUNDLES
          </h1>
          <p className="text-gray-400 text-lg max-w-2xl mx-auto leading-relaxed">
            Curated supplement stacks engineered for your specific goal. Save up to 25% vs. buying
            individually. Every bundle contains our top-rated, synergistic products.
          </p>
        </div>
      </div>

      {/* Bundles */}
      <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-16">
        <div className="space-y-10">
          {bundles.map((bundle, i) => {
            const savings = bundle.originalPrice - bundle.bundlePrice
            const savingsPct = Math.round((savings / bundle.originalPrice) * 100)
            const goalColors = GOAL_COLORS[bundle.goal]
            const bundleProducts = bundle.productIds
              .map((id) => products.find((p) => p.id === id))
              .filter(Boolean) as typeof products

            return (
              <motion.div
                key={bundle.id}
                initial={{ opacity: 0, y: 30 }}
                whileInView={{ opacity: 1, y: 0 }}
                viewport={{ once: true }}
                transition={{ delay: i * 0.1, duration: 0.6 }}
                className="bg-brand-card border border-brand-border rounded-2xl overflow-hidden"
              >
                <div className={`grid grid-cols-1 lg:grid-cols-5`}>
                  {/* Image side */}
                  <div className="lg:col-span-2 relative overflow-hidden">
                    <img
                      src={bundle.image}
                      alt={bundle.name}
                      className="w-full h-full object-cover min-h-64 lg:min-h-0"
                    />
                    <div className="absolute inset-0 bg-gradient-to-r from-transparent to-brand-card/80 hidden lg:block" />

                    {/* Savings pill */}
                    <div className="absolute top-5 left-5 bg-brand-volt text-brand-dark text-sm font-black px-4 py-2 rounded-full shadow-lg">
                      SAVE {savingsPct}% — {formatPrice(savings)} OFF
                    </div>
                  </div>

                  {/* Content side */}
                  <div className="lg:col-span-3 p-8 flex flex-col gap-5">
                    {/* Goal badge + name */}
                    <div>
                      <span
                        className={`inline-flex px-3 py-1.5 rounded-lg text-xs font-bold uppercase tracking-widest border mb-3 ${goalColors.bg} ${goalColors.text} ${goalColors.border}`}
                      >
                        {GOAL_LABELS[bundle.goal]}
                      </span>
                      <h2 className="font-display text-3xl md:text-4xl text-white tracking-wide mb-2">
                        {bundle.name.toUpperCase()}
                      </h2>
                      <p className="text-gray-400 text-base leading-relaxed">{bundle.description}</p>
                    </div>

                    {/* Included products */}
                    <div className="grid grid-cols-1 sm:grid-cols-2 gap-3">
                      {bundleProducts.map((p) => (
                        <Link
                          key={p.id}
                          href={`/shop/${p.slug}`}
                          className="flex items-center gap-3 p-3 bg-brand-muted border border-brand-border hover:border-brand-border-light rounded-xl group transition-colors"
                        >
                          <img
                            src={p.images[0]}
                            alt={p.name}
                            className="w-12 h-12 rounded-lg object-cover flex-shrink-0"
                          />
                          <div className="flex-1 min-w-0">
                            <p className="text-white text-xs font-semibold line-clamp-2 group-hover:text-brand-red transition-colors">
                              {p.name}
                            </p>
                            <div className="flex items-center gap-1 mt-0.5">
                              <Star className="w-2.5 h-2.5 fill-yellow-400 text-yellow-400" />
                              <span className="text-gray-500 text-[10px]">{p.rating.toFixed(1)}</span>
                            </div>
                          </div>
                          <span className="text-gray-600 text-xs font-medium flex-shrink-0">
                            {formatPrice(p.salePrice ?? p.price)}
                          </span>
                        </Link>
                      ))}
                    </div>

                    {/* Pricing + CTA */}
                    <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-4 pt-2 border-t border-brand-border">
                      <div className="flex items-baseline gap-3">
                        <span className="font-display text-4xl text-white">
                          {formatPrice(bundle.bundlePrice)}
                        </span>
                        <div>
                          <p className="text-gray-500 text-sm line-through">
                            {formatPrice(bundle.originalPrice)}
                          </p>
                          <p className="text-brand-volt text-sm font-bold">
                            You save {formatPrice(savings)}
                          </p>
                        </div>
                      </div>

                      <div className="flex gap-3">
                        <button
                          onClick={() => handleAddBundle(bundle)}
                          className="flex items-center gap-2 px-6 py-3.5 bg-brand-red text-white font-bold rounded-xl hover:bg-brand-red-dark active:scale-95 transition-all shadow-lg shadow-brand-red/20"
                        >
                          Add Stack to Cart
                        </button>
                        <Link
                          href={`/bundles/${bundle.slug}`}
                          className="flex items-center gap-2 px-5 py-3.5 border border-brand-border text-gray-400 hover:text-white hover:border-brand-border-light rounded-xl text-sm font-medium transition-colors"
                        >
                          Details
                          <ArrowRight className="w-4 h-4" />
                        </Link>
                      </div>
                    </div>
                  </div>
                </div>
              </motion.div>
            )
          })}
        </div>

        {/* Custom stack CTA */}
        <motion.div
          initial={{ opacity: 0, y: 24 }}
          whileInView={{ opacity: 1, y: 0 }}
          viewport={{ once: true }}
          transition={{ duration: 0.6 }}
          className="mt-16 text-center p-12 bg-brand-muted border border-brand-border rounded-2xl relative overflow-hidden"
        >
          <div className="absolute inset-0 bg-gradient-to-br from-brand-red/5 to-brand-volt/5 pointer-events-none" />
          <div className="relative">
            <h2 className="font-display text-4xl text-white tracking-wide mb-3">
              BUILD A CUSTOM STACK
            </h2>
            <p className="text-gray-400 text-base max-w-xl mx-auto mb-8 leading-relaxed">
              Not sure which bundle fits your goals? Browse the full range and build your perfect stack
              from scratch. Our team is here to help.
            </p>
            <div className="flex flex-col sm:flex-row gap-4 justify-center">
              <Link
                href="/shop"
                className="inline-flex items-center justify-center gap-2 px-8 py-4 bg-brand-red text-white font-bold rounded-xl hover:bg-brand-red-dark active:scale-95 transition-all"
              >
                Browse All Products
                <ArrowRight className="w-4 h-4" />
              </Link>
              <a
                href="mailto:support@ironforge.com"
                className="inline-flex items-center justify-center gap-2 px-8 py-4 border border-brand-border text-gray-300 hover:text-white hover:border-brand-border-light rounded-xl font-medium transition-colors"
              >
                Get Expert Advice
              </a>
            </div>
          </div>
        </motion.div>
      </div>
    </div>
  )
}
