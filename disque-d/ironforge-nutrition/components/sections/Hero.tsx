'use client'

import { motion } from 'framer-motion'
import Link from 'next/link'
import { ChevronDown, Play } from 'lucide-react'

const STATS = [
  { value: '50K+', label: 'Athletes' },
  { value: '200+', label: 'Products' },
  { value: '4.9', label: 'Avg. Rating' },
  { value: '0', label: 'Compromises' },
]

export default function Hero() {
  return (
    <section className="relative min-h-screen flex items-center overflow-hidden">
      {/* Background */}
      <div className="absolute inset-0">
        <img
          src="https://images.unsplash.com/photo-1571019614242-c5c5dee9f50b?w=1920&q=80&fit=crop"
          alt="Athlete training"
          className="w-full h-full object-cover object-center"
        />
        {/* Multi-layer overlay for depth */}
        <div className="absolute inset-0 bg-brand-dark/75" />
        <div className="absolute inset-0 bg-gradient-to-r from-brand-dark via-brand-dark/60 to-transparent" />
        <div className="absolute inset-0 bg-gradient-to-t from-brand-dark via-transparent to-transparent" />
      </div>

      {/* Red vertical accent line */}
      <div className="absolute left-0 top-0 bottom-0 w-1 bg-gradient-to-b from-transparent via-brand-red to-transparent" />

      {/* Glow effects */}
      <div className="absolute top-1/3 -left-20 w-96 h-96 bg-brand-red/15 rounded-full blur-[120px] pointer-events-none" />
      <div className="absolute bottom-1/4 right-1/4 w-64 h-64 bg-brand-volt/10 rounded-full blur-[80px] pointer-events-none" />

      {/* Content */}
      <div className="relative z-10 w-full max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 pt-24 pb-20">
        <div className="max-w-4xl">
          {/* Eyebrow */}
          <motion.div
            initial={{ opacity: 0, y: -16 }}
            animate={{ opacity: 1, y: 0 }}
            transition={{ delay: 0.1, duration: 0.6 }}
            className="inline-flex items-center gap-2.5 bg-brand-red/10 border border-brand-red/30 backdrop-blur-sm rounded-full px-4 py-2 mb-8"
          >
            <span className="relative flex h-2 w-2">
              <span className="animate-ping absolute inline-flex h-full w-full rounded-full bg-brand-red opacity-75" />
              <span className="relative inline-flex rounded-full h-2 w-2 bg-brand-red" />
            </span>
            <span className="text-brand-red text-sm font-semibold tracking-wider uppercase">
              Premium Sports Nutrition
            </span>
          </motion.div>

          {/* Headline */}
          <motion.h1
            initial={{ opacity: 0, x: -30 }}
            animate={{ opacity: 1, x: 0 }}
            transition={{ delay: 0.25, duration: 0.8, ease: [0.25, 0.46, 0.45, 0.94] }}
            className="font-display text-[clamp(4rem,12vw,9rem)] leading-[0.88] tracking-tight mb-6"
          >
            <span className="text-white block">BUILD.</span>
            <span className="text-brand-red block">PUSH.</span>
            <span className="text-brand-volt block">DOMINATE.</span>
          </motion.h1>

          {/* Subheadline */}
          <motion.p
            initial={{ opacity: 0, y: 16 }}
            animate={{ opacity: 1, y: 0 }}
            transition={{ delay: 0.5, duration: 0.7 }}
            className="text-gray-300 text-xl md:text-2xl max-w-xl leading-relaxed mb-10"
          >
            Scientifically formulated supplements engineered for athletes who refuse to settle for average.
          </motion.p>

          {/* CTAs */}
          <motion.div
            initial={{ opacity: 0, y: 16 }}
            animate={{ opacity: 1, y: 0 }}
            transition={{ delay: 0.65, duration: 0.7 }}
            className="flex flex-wrap gap-4 mb-16"
          >
            <Link
              href="/shop"
              className="inline-flex items-center gap-2 px-8 py-4 bg-brand-red text-white font-bold text-base tracking-wider uppercase rounded-xl hover:bg-brand-red-dark active:scale-95 transition-all shadow-lg shadow-brand-red/30 hover:shadow-brand-red/50"
            >
              Shop Now
            </Link>
            <Link
              href="/bundles"
              className="inline-flex items-center gap-2 px-8 py-4 border-2 border-brand-volt text-brand-volt font-bold text-base tracking-wider uppercase rounded-xl hover:bg-brand-volt hover:text-brand-dark active:scale-95 transition-all"
            >
              <Play className="w-4 h-4 fill-current" />
              View Bundles
            </Link>
          </motion.div>

          {/* Stats */}
          <motion.div
            initial={{ opacity: 0 }}
            animate={{ opacity: 1 }}
            transition={{ delay: 0.85, duration: 0.8 }}
            className="flex flex-wrap gap-10"
          >
            {STATS.map((stat, i) => (
              <motion.div
                key={stat.label}
                initial={{ opacity: 0, y: 10 }}
                animate={{ opacity: 1, y: 0 }}
                transition={{ delay: 0.9 + i * 0.1 }}
                className="flex flex-col"
              >
                <span className="font-display text-3xl md:text-4xl text-white tracking-wide">
                  {stat.value}
                </span>
                <span className="text-gray-500 text-sm tracking-widest uppercase font-medium">
                  {stat.label}
                </span>
              </motion.div>
            ))}
          </motion.div>
        </div>
      </div>

      {/* Scroll indicator */}
      <motion.button
        animate={{ y: [0, 8, 0] }}
        transition={{ repeat: Infinity, duration: 2.5, ease: 'easeInOut' }}
        onClick={() => window.scrollTo({ top: window.innerHeight, behavior: 'smooth' })}
        className="absolute bottom-8 left-1/2 -translate-x-1/2 text-gray-500 hover:text-white transition-colors"
        aria-label="Scroll down"
      >
        <ChevronDown className="w-8 h-8" />
      </motion.button>
    </section>
  )
}
