'use client'

import { useState } from 'react'
import { motion, AnimatePresence } from 'framer-motion'
import { Mail, ArrowRight, Check } from 'lucide-react'

export default function NewsletterForm() {
  const [email, setEmail] = useState('')
  const [submitted, setSubmitted] = useState(false)
  const [loading, setLoading] = useState(false)

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault()
    if (!email) return
    setLoading(true)
    await new Promise((r) => setTimeout(r, 800))
    setLoading(false)
    setSubmitted(true)
  }

  return (
    <section className="py-20 px-4 relative overflow-hidden">
      {/* Background glow */}
      <div className="absolute inset-0 bg-brand-muted" />
      <div className="absolute top-0 left-1/2 -translate-x-1/2 w-[600px] h-[300px] bg-brand-red/5 blur-3xl rounded-full" />
      <div className="absolute bottom-0 left-1/4 w-[400px] h-[200px] bg-brand-volt/5 blur-3xl rounded-full" />

      <div className="relative max-w-2xl mx-auto text-center">
        <motion.div
          initial={{ opacity: 0, y: 20 }}
          whileInView={{ opacity: 1, y: 0 }}
          viewport={{ once: true }}
          transition={{ duration: 0.6 }}
        >
          <div className="inline-flex items-center justify-center w-14 h-14 bg-brand-red/10 border border-brand-red/20 rounded-2xl mb-6">
            <Mail className="w-7 h-7 text-brand-red" />
          </div>

          <h2 className="font-display text-4xl md:text-5xl text-white mb-3 tracking-wide">
            GET 10% OFF
          </h2>
          <p className="text-gray-400 text-lg mb-2">Your First Order</p>
          <p className="text-gray-600 text-sm mb-8 max-w-md mx-auto">
            Join 50,000+ athletes. Get exclusive deals, new product drops, training tips, and your
            welcome discount — straight to your inbox.
          </p>

          <AnimatePresence mode="wait">
            {submitted ? (
              <motion.div
                key="success"
                initial={{ opacity: 0, scale: 0.9 }}
                animate={{ opacity: 1, scale: 1 }}
                className="flex flex-col items-center gap-3"
              >
                <div className="w-16 h-16 bg-green-500/20 border border-green-500/30 rounded-full flex items-center justify-center">
                  <Check className="w-8 h-8 text-green-400" />
                </div>
                <p className="text-white font-bold text-lg">You are in!</p>
                <p className="text-gray-400 text-sm">
                  Check your inbox for your 10% off code.
                </p>
              </motion.div>
            ) : (
              <motion.form
                key="form"
                onSubmit={handleSubmit}
                className="flex flex-col sm:flex-row gap-3 max-w-md mx-auto"
              >
                <input
                  type="email"
                  value={email}
                  onChange={(e) => setEmail(e.target.value)}
                  placeholder="Enter your email address"
                  required
                  className="flex-1 px-5 py-4 bg-brand-card border border-brand-border rounded-xl text-white placeholder-gray-600 text-sm focus:outline-none focus:border-brand-red transition-colors"
                />
                <button
                  type="submit"
                  disabled={loading}
                  className="flex items-center justify-center gap-2 px-6 py-4 bg-brand-red text-white font-bold rounded-xl hover:bg-brand-red-dark active:scale-95 transition-all disabled:opacity-60 whitespace-nowrap"
                >
                  {loading ? (
                    <span className="w-5 h-5 border-2 border-white/30 border-t-white rounded-full animate-spin" />
                  ) : (
                    <>
                      Get 10% Off
                      <ArrowRight className="w-4 h-4" />
                    </>
                  )}
                </button>
              </motion.form>
            )}
          </AnimatePresence>

          <p className="text-gray-700 text-xs mt-5">
            No spam. Unsubscribe anytime. We respect your privacy.
          </p>
        </motion.div>
      </div>
    </section>
  )
}
