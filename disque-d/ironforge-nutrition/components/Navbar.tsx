'use client'

import { useState, useEffect } from 'react'
import Link from 'next/link'
import { motion, AnimatePresence } from 'framer-motion'
import { ShoppingCart, Search, Menu, X, Zap } from 'lucide-react'
import { useCart } from '@/context/CartContext'

const NAV_LINKS = [
  { href: '/shop', label: 'Shop' },
  { href: '/shop?category=all', label: 'Categories' },
  { href: '/bundles', label: 'Bundles' },
]

export default function Navbar() {
  const [scrolled, setScrolled] = useState(false)
  const [mobileOpen, setMobileOpen] = useState(false)
  const { totalItems, setIsOpen } = useCart()

  useEffect(() => {
    const onScroll = () => setScrolled(window.scrollY > 30)
    window.addEventListener('scroll', onScroll, { passive: true })
    return () => window.removeEventListener('scroll', onScroll)
  }, [])

  return (
    <header
      className={`fixed top-0 left-0 right-0 z-50 transition-all duration-500 ${
        scrolled
          ? 'bg-brand-dark/95 backdrop-blur-lg border-b border-brand-border shadow-xl shadow-black/60'
          : 'bg-transparent'
      }`}
    >
      <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
        <div className="flex items-center justify-between h-20">
          {/* Logo */}
          <Link href="/" className="flex items-center gap-2.5 group">
            <div className="w-9 h-9 bg-brand-red rounded-lg flex items-center justify-center group-hover:bg-brand-red-dark transition-colors">
              <Zap className="w-5 h-5 text-white fill-white" />
            </div>
            <div className="flex flex-col leading-none">
              <span className="font-display text-white text-xl tracking-widest">IRONFORGE</span>
              <span className="text-brand-red text-[9px] tracking-[0.3em] uppercase font-semibold">
                Nutrition
              </span>
            </div>
          </Link>

          {/* Desktop nav */}
          <nav className="hidden md:flex items-center gap-8">
            {NAV_LINKS.map((link) => (
              <Link
                key={link.href}
                href={link.href}
                className="text-gray-400 hover:text-white text-sm font-medium tracking-wide relative group"
              >
                {link.label}
                <span className="absolute -bottom-1 left-0 w-0 h-px bg-brand-red transition-all duration-300 group-hover:w-full" />
              </Link>
            ))}
            <Link
              href="/bundles"
              className="px-5 py-2 bg-brand-red text-white text-sm font-bold tracking-wide rounded-lg hover:bg-brand-red-dark active:scale-95"
            >
              Get Stacked
            </Link>
          </nav>

          {/* Actions */}
          <div className="flex items-center gap-3">
            <button
              aria-label="Search"
              className="text-gray-400 hover:text-white p-2 rounded-lg hover:bg-brand-muted transition-colors"
            >
              <Search className="w-5 h-5" />
            </button>

            <button
              aria-label="Open cart"
              onClick={() => setIsOpen(true)}
              className="relative text-gray-400 hover:text-white p-2 rounded-lg hover:bg-brand-muted transition-colors"
            >
              <ShoppingCart className="w-5 h-5" />
              <AnimatePresence>
                {totalItems > 0 && (
                  <motion.span
                    initial={{ scale: 0 }}
                    animate={{ scale: 1 }}
                    exit={{ scale: 0 }}
                    className="absolute -top-1 -right-1 bg-brand-red text-white text-[10px] font-bold rounded-full w-5 h-5 flex items-center justify-center leading-none"
                  >
                    {totalItems > 9 ? '9+' : totalItems}
                  </motion.span>
                )}
              </AnimatePresence>
            </button>

            <button
              aria-label="Toggle menu"
              onClick={() => setMobileOpen((v) => !v)}
              className="md:hidden text-gray-400 hover:text-white p-2 rounded-lg hover:bg-brand-muted transition-colors"
            >
              {mobileOpen ? <X className="w-6 h-6" /> : <Menu className="w-6 h-6" />}
            </button>
          </div>
        </div>
      </div>

      {/* Mobile menu */}
      <AnimatePresence>
        {mobileOpen && (
          <motion.div
            initial={{ opacity: 0, height: 0 }}
            animate={{ opacity: 1, height: 'auto' }}
            exit={{ opacity: 0, height: 0 }}
            transition={{ duration: 0.25 }}
            className="md:hidden bg-brand-card border-t border-brand-border overflow-hidden"
          >
            <div className="px-4 py-6 space-y-1">
              {NAV_LINKS.map((link) => (
                <Link
                  key={link.href}
                  href={link.href}
                  onClick={() => setMobileOpen(false)}
                  className="block px-4 py-3 text-gray-300 hover:text-white hover:bg-brand-muted rounded-lg text-base font-medium transition-colors"
                >
                  {link.label}
                </Link>
              ))}
              <Link
                href="/bundles"
                onClick={() => setMobileOpen(false)}
                className="block mt-3 px-4 py-3 bg-brand-red text-white text-base font-bold text-center rounded-lg hover:bg-brand-red-dark transition-colors"
              >
                Get Stacked
              </Link>
            </div>
          </motion.div>
        )}
      </AnimatePresence>
    </header>
  )
}
