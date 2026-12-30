'use client'

import { motion } from 'framer-motion'
import { FlaskConical, ShieldCheck, Dumbbell, Zap } from 'lucide-react'

const FEATURES = [
  {
    Icon: FlaskConical,
    title: 'Lab-Tested & Verified',
    description:
      'Every product is independently tested by NSF-certified labs. We publish the results. No secrets, no shortcuts.',
    color: '#FF1F1F',
    bg: 'bg-brand-red/10',
    border: 'border-brand-red/20',
  },
  {
    Icon: ShieldCheck,
    title: 'Zero Fillers, Zero BS',
    description:
      'Fully transparent ingredient labels with clinical doses. No proprietary blends hiding under-dosed ingredients.',
    color: '#D4FF00',
    bg: 'bg-brand-volt/10',
    border: 'border-brand-volt/20',
  },
  {
    Icon: Dumbbell,
    title: 'Made for Real Athletes',
    description:
      'Formulas developed with and for competitive athletes — powerlifters, bodybuilders, CrossFitters, and runners.',
    color: '#60A5FA',
    bg: 'bg-blue-500/10',
    border: 'border-blue-500/20',
  },
  {
    Icon: Zap,
    title: 'Fast & Free Delivery',
    description:
      'Orders over $75 ship free. Same-day dispatch on all orders placed before 2pm. Tracked delivery to your door.',
    color: '#4ADE80',
    bg: 'bg-green-500/10',
    border: 'border-green-500/20',
  },
]

export default function WhyChooseUs() {
  return (
    <section className="py-20 px-4 bg-brand-card relative overflow-hidden">
      {/* Grid pattern */}
      <div
        className="absolute inset-0 opacity-[0.03]"
        style={{
          backgroundImage:
            'linear-gradient(rgba(255,255,255,0.1) 1px, transparent 1px), linear-gradient(90deg, rgba(255,255,255,0.1) 1px, transparent 1px)',
          backgroundSize: '40px 40px',
        }}
      />

      <div className="relative max-w-7xl mx-auto">
        {/* Header */}
        <motion.div
          initial={{ opacity: 0, y: 20 }}
          whileInView={{ opacity: 1, y: 0 }}
          viewport={{ once: true }}
          transition={{ duration: 0.6 }}
          className="text-center mb-14"
        >
          <p className="text-brand-red text-xs font-bold uppercase tracking-[0.25em] mb-3">
            The IronForge Difference
          </p>
          <h2 className="font-display text-4xl md:text-6xl text-white tracking-wide mb-4">
            WHY CHOOSE US
          </h2>
          <p className="text-gray-500 text-lg max-w-xl mx-auto leading-relaxed">
            We built IronForge because we were tired of proprietary blends, under-dosed formulas, and
            brands that treat athletes like marketing targets.
          </p>
        </motion.div>

        {/* Feature cards */}
        <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-5">
          {FEATURES.map(({ Icon, title, description, color, bg, border }, i) => (
            <motion.div
              key={title}
              initial={{ opacity: 0, y: 24 }}
              whileInView={{ opacity: 1, y: 0 }}
              viewport={{ once: true }}
              transition={{ delay: i * 0.12, duration: 0.5 }}
              whileHover={{ y: -4 }}
              className={`relative p-6 rounded-2xl border ${bg} ${border} group`}
            >
              {/* Icon */}
              <div
                className="w-14 h-14 rounded-2xl flex items-center justify-center mb-5"
                style={{ background: `${color}15`, border: `1px solid ${color}30` }}
              >
                <Icon className="w-7 h-7" style={{ color }} />
              </div>

              <h3 className="text-white font-bold text-lg mb-3 leading-tight">{title}</h3>
              <p className="text-gray-500 text-sm leading-relaxed">{description}</p>

              {/* Accent corner */}
              <div
                className="absolute top-0 right-0 w-20 h-20 rounded-bl-2xl opacity-5 group-hover:opacity-10 transition-opacity"
                style={{ background: color }}
              />
            </motion.div>
          ))}
        </div>

        {/* Bottom CTA strip */}
        <motion.div
          initial={{ opacity: 0, y: 20 }}
          whileInView={{ opacity: 1, y: 0 }}
          viewport={{ once: true }}
          transition={{ delay: 0.4, duration: 0.6 }}
          className="mt-14 flex flex-col sm:flex-row items-center justify-between gap-6 p-8 bg-brand-muted border border-brand-border rounded-2xl"
        >
          <div>
            <h3 className="font-display text-2xl text-white tracking-wide mb-1">
              STILL NOT CONVINCED?
            </h3>
            <p className="text-gray-400 text-sm">
              Every order is backed by our 30-day no-questions-asked money-back guarantee.
            </p>
          </div>
          <a
            href="/shop"
            className="flex-shrink-0 px-8 py-4 bg-brand-red text-white font-bold text-sm tracking-wider uppercase rounded-xl hover:bg-brand-red-dark active:scale-95 transition-all shadow-lg shadow-brand-red/20"
          >
            Start Your Journey
          </a>
        </motion.div>
      </div>
    </section>
  )
}
