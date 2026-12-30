'use client'

import { motion } from 'framer-motion'
import Link from 'next/link'
import { Package, ArrowRight } from 'lucide-react'
import { bundles } from '@/data/bundles'
import { formatPrice } from '@/lib/utils'

const GOAL_COLORS: Record<string, string> = {
  bulk: 'bg-orange-500/20 text-orange-400 border-orange-500/30',
  cut: 'bg-sky-500/20 text-sky-400 border-sky-500/30',
  strength: 'bg-brand-red/20 text-brand-red border-brand-red/30',
  endurance: 'bg-green-500/20 text-green-400 border-green-500/30',
}

export default function BundlesSection() {
  return (
    <section className="py-20 px-4 bg-brand-dark relative overflow-hidden">
      {/* Background accent */}
      <div className="absolute inset-0 pointer-events-none">
        <div className="absolute top-0 right-0 w-[600px] h-[400px] bg-brand-volt/3 blur-[120px] rounded-full" />
      </div>

      <div className="relative max-w-7xl mx-auto">
        {/* Header */}
        <motion.div
          initial={{ opacity: 0, y: 20 }}
          whileInView={{ opacity: 1, y: 0 }}
          viewport={{ once: true }}
          transition={{ duration: 0.6 }}
          className="flex flex-col sm:flex-row sm:items-end justify-between gap-4 mb-12"
        >
          <div>
            <div className="flex items-center gap-2 mb-2">
              <Package className="w-4 h-4 text-brand-volt" />
              <p className="text-brand-volt text-xs font-bold uppercase tracking-[0.25em]">
                Save More
              </p>
            </div>
            <h2 className="font-display text-4xl md:text-5xl text-white tracking-wide">
              BUILD YOUR STACK
            </h2>
          </div>
          <Link
            href="/bundles"
            className="hidden sm:inline-flex items-center gap-2 text-sm text-gray-400 hover:text-white font-medium transition-colors"
          >
            All bundles <ArrowRight className="w-4 h-4" />
          </Link>
        </motion.div>

        {/* Bundle cards */}
        <div className="grid grid-cols-1 md:grid-cols-2 xl:grid-cols-4 gap-5">
          {bundles.map((bundle, i) => {
            const savings = bundle.originalPrice - bundle.bundlePrice
            const savingsPct = Math.round((savings / bundle.originalPrice) * 100)

            return (
              <motion.div
                key={bundle.id}
                initial={{ opacity: 0, y: 24 }}
                whileInView={{ opacity: 1, y: 0 }}
                viewport={{ once: true }}
                transition={{ delay: i * 0.1, duration: 0.5 }}
                className="group relative bg-brand-card border border-brand-border rounded-2xl overflow-hidden hover:border-brand-volt/40 transition-colors duration-300 flex flex-col"
              >
                {/* Savings badge */}
                <div className="absolute top-4 right-4 z-10 bg-brand-volt text-brand-dark text-xs font-black px-2.5 py-1 rounded-lg shadow-lg">
                  SAVE {savingsPct}%
                </div>

                {/* Image */}
                <div className="relative aspect-video overflow-hidden bg-brand-muted">
                  <img
                    src={bundle.image}
                    alt={bundle.name}
                    className="w-full h-full object-cover transition-transform duration-700 group-hover:scale-110"
                    loading="lazy"
                  />
                  <div className="absolute inset-0 bg-gradient-to-t from-brand-dark/80 via-transparent" />
                </div>

                {/* Content */}
                <div className="p-5 flex flex-col flex-1">
                  {/* Goal tag */}
                  <span
                    className={`inline-flex self-start px-2.5 py-1 rounded-lg text-[11px] font-bold uppercase tracking-wider border mb-3 ${
                      GOAL_COLORS[bundle.goal] ?? 'bg-brand-muted text-gray-400 border-brand-border'
                    }`}
                  >
                    {bundle.goal}
                  </span>

                  <h3 className="font-display text-xl text-white tracking-wide mb-2">{bundle.name}</h3>
                  <p className="text-gray-500 text-sm leading-relaxed mb-4 flex-1">
                    {bundle.description}
                  </p>

                  {/* Includes */}
                  <ul className="space-y-1 mb-4">
                    {bundle.includes.map((item) => (
                      <li key={item} className="flex items-center gap-2 text-xs text-gray-400">
                        <span className="w-1 h-1 bg-brand-volt rounded-full flex-shrink-0" />
                        {item}
                      </li>
                    ))}
                  </ul>

                  {/* Pricing */}
                  <div className="flex items-end justify-between mb-4">
                    <div>
                      <p className="text-gray-600 text-xs line-through">
                        {formatPrice(bundle.originalPrice)}
                      </p>
                      <p className="text-white font-bold text-2xl">{formatPrice(bundle.bundlePrice)}</p>
                    </div>
                    <div className="text-right">
                      <p className="text-brand-volt text-sm font-bold">
                        Save {formatPrice(savings)}
                      </p>
                    </div>
                  </div>

                  <Link
                    href={`/bundles/${bundle.slug}`}
                    className="flex items-center justify-center gap-2 py-3 bg-brand-volt text-brand-dark font-bold text-sm rounded-xl hover:bg-brand-volt/90 active:scale-95 transition-all"
                  >
                    Build This Stack
                    <ArrowRight className="w-4 h-4" />
                  </Link>
                </div>
              </motion.div>
            )
          })}
        </div>
      </div>
    </section>
  )
}
