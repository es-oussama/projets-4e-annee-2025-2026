'use client'

import { motion, AnimatePresence } from 'framer-motion'
import Link from 'next/link'
import { X, Minus, Plus, Trash2, ShoppingBag, ArrowRight, Truck } from 'lucide-react'
import { useCart } from '@/context/CartContext'
import { formatPrice } from '@/lib/utils'

export default function CartDrawer() {
  const { items, isOpen, setIsOpen, removeItem, updateQuantity, subtotal, freeShippingThreshold, freeShippingProgress } =
    useCart()

  const remaining = Math.max(freeShippingThreshold - subtotal, 0)

  return (
    <AnimatePresence>
      {isOpen && (
        <>
          {/* Backdrop */}
          <motion.div
            key="backdrop"
            initial={{ opacity: 0 }}
            animate={{ opacity: 1 }}
            exit={{ opacity: 0 }}
            onClick={() => setIsOpen(false)}
            className="fixed inset-0 bg-black/70 backdrop-blur-sm z-50"
          />

          {/* Drawer */}
          <motion.div
            key="drawer"
            initial={{ x: '100%' }}
            animate={{ x: 0 }}
            exit={{ x: '100%' }}
            transition={{ type: 'tween', ease: [0.32, 0.72, 0, 1], duration: 0.4 }}
            className="fixed top-0 right-0 bottom-0 w-full max-w-md bg-brand-card border-l border-brand-border z-50 flex flex-col shadow-2xl"
          >
            {/* Header */}
            <div className="flex items-center justify-between px-6 py-5 border-b border-brand-border">
              <div className="flex items-center gap-3">
                <ShoppingBag className="w-5 h-5 text-brand-red" />
                <h2 className="text-white font-bold text-lg">Your Cart</h2>
                {items.length > 0 && (
                  <span className="bg-brand-red text-white text-xs font-bold rounded-full px-2 py-0.5">
                    {items.reduce((s, i) => s + i.quantity, 0)}
                  </span>
                )}
              </div>
              <button
                onClick={() => setIsOpen(false)}
                className="text-gray-400 hover:text-white p-2 rounded-lg hover:bg-brand-muted transition-colors"
              >
                <X className="w-5 h-5" />
              </button>
            </div>

            {/* Free shipping bar */}
            {subtotal < freeShippingThreshold && (
              <div className="px-6 py-3 bg-brand-muted border-b border-brand-border">
                <div className="flex items-center gap-2 text-sm text-gray-300 mb-2">
                  <Truck className="w-4 h-4 text-brand-volt" />
                  <span>
                    Add{' '}
                    <span className="text-brand-volt font-semibold">{formatPrice(remaining)}</span>{' '}
                    for free shipping
                  </span>
                </div>
                <div className="w-full bg-brand-border rounded-full h-1.5 overflow-hidden">
                  <motion.div
                    initial={{ width: 0 }}
                    animate={{ width: `${freeShippingProgress}%` }}
                    transition={{ duration: 0.5, ease: 'easeOut' }}
                    className="h-full bg-brand-volt rounded-full"
                  />
                </div>
              </div>
            )}
            {subtotal >= freeShippingThreshold && (
              <div className="px-6 py-3 bg-brand-volt/10 border-b border-brand-volt/30 flex items-center gap-2">
                <Truck className="w-4 h-4 text-brand-volt" />
                <span className="text-brand-volt text-sm font-semibold">You qualify for free shipping!</span>
              </div>
            )}

            {/* Items */}
            <div className="flex-1 overflow-y-auto py-4 px-6 space-y-4">
              {items.length === 0 ? (
                <div className="flex flex-col items-center justify-center h-full text-center py-16">
                  <ShoppingBag className="w-16 h-16 text-brand-border mb-4" />
                  <p className="text-gray-400 font-medium text-lg mb-2">Your cart is empty</p>
                  <p className="text-gray-600 text-sm mb-6">Add some fuel to your training</p>
                  <button
                    onClick={() => setIsOpen(false)}
                    className="px-6 py-3 bg-brand-red text-white font-semibold rounded-lg hover:bg-brand-red-dark transition-colors"
                  >
                    Shop Now
                  </button>
                </div>
              ) : (
                items.map((item) => {
                  const price = item.product.salePrice ?? item.product.price
                  return (
                    <motion.div
                      key={`${item.product.id}__${item.selectedFlavor}__${item.selectedSize}`}
                      layout
                      initial={{ opacity: 0, y: 10 }}
                      animate={{ opacity: 1, y: 0 }}
                      exit={{ opacity: 0, x: 40 }}
                      className="flex gap-4 bg-brand-muted rounded-xl p-3"
                    >
                      <div className="w-20 h-20 rounded-lg overflow-hidden flex-shrink-0 bg-brand-border">
                        <img
                          src={item.product.images[0]}
                          alt={item.product.name}
                          className="w-full h-full object-cover"
                        />
                      </div>
                      <div className="flex-1 min-w-0">
                        <p className="text-white text-sm font-semibold line-clamp-2 leading-tight mb-1">
                          {item.product.name}
                        </p>
                        {item.selectedFlavor && (
                          <p className="text-gray-500 text-xs mb-0.5">{item.selectedFlavor}</p>
                        )}
                        {item.selectedSize && (
                          <p className="text-gray-500 text-xs mb-2">{item.selectedSize}</p>
                        )}
                        <div className="flex items-center justify-between">
                          <div className="flex items-center gap-2 bg-brand-card rounded-lg p-1">
                            <button
                              onClick={() =>
                                updateQuantity(
                                  item.product.id,
                                  item.selectedFlavor,
                                  item.selectedSize,
                                  item.quantity - 1,
                                )
                              }
                              className="w-6 h-6 flex items-center justify-center text-gray-400 hover:text-white rounded hover:bg-brand-muted transition-colors"
                            >
                              <Minus className="w-3 h-3" />
                            </button>
                            <span className="text-white text-sm font-bold w-5 text-center">
                              {item.quantity}
                            </span>
                            <button
                              onClick={() =>
                                updateQuantity(
                                  item.product.id,
                                  item.selectedFlavor,
                                  item.selectedSize,
                                  item.quantity + 1,
                                )
                              }
                              className="w-6 h-6 flex items-center justify-center text-gray-400 hover:text-white rounded hover:bg-brand-muted transition-colors"
                            >
                              <Plus className="w-3 h-3" />
                            </button>
                          </div>
                          <span className="text-white font-bold text-sm">
                            {formatPrice(price * item.quantity)}
                          </span>
                        </div>
                      </div>
                      <button
                        onClick={() =>
                          removeItem(item.product.id, item.selectedFlavor, item.selectedSize)
                        }
                        className="text-gray-600 hover:text-brand-red self-start p-1 rounded transition-colors"
                      >
                        <Trash2 className="w-4 h-4" />
                      </button>
                    </motion.div>
                  )
                })
              )}
            </div>

            {/* Footer */}
            {items.length > 0 && (
              <div className="px-6 py-6 border-t border-brand-border space-y-4">
                <div className="flex items-center justify-between text-sm">
                  <span className="text-gray-400">Subtotal</span>
                  <span className="text-white font-bold text-lg">{formatPrice(subtotal)}</span>
                </div>
                <p className="text-gray-600 text-xs text-center">Taxes and shipping calculated at checkout</p>
                <Link
                  href="/checkout"
                  onClick={() => setIsOpen(false)}
                  className="flex items-center justify-center gap-2 w-full py-4 bg-brand-red text-white font-bold text-base rounded-xl hover:bg-brand-red-dark active:scale-95 transition-all"
                >
                  Checkout
                  <ArrowRight className="w-4 h-4" />
                </Link>
                <button
                  onClick={() => setIsOpen(false)}
                  className="w-full py-3 text-gray-400 hover:text-white text-sm font-medium transition-colors"
                >
                  Continue Shopping
                </button>
              </div>
            )}
          </motion.div>
        </>
      )}
    </AnimatePresence>
  )
}
