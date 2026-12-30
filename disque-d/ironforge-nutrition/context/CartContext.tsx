'use client'

import { createContext, useContext, useState, useEffect, useCallback, ReactNode } from 'react'
import { CartItem, Product } from '@/types'

interface CartContextType {
  items: CartItem[]
  addItem: (product: Product, flavor?: string, size?: string) => void
  removeItem: (productId: string, flavor: string, size: string) => void
  updateQuantity: (productId: string, flavor: string, size: string, quantity: number) => void
  clearCart: () => void
  isOpen: boolean
  setIsOpen: (open: boolean) => void
  totalItems: number
  subtotal: number
  freeShippingThreshold: number
  freeShippingProgress: number
}

const CartContext = createContext<CartContextType | null>(null)

const FREE_SHIPPING_THRESHOLD = 75

export function CartProvider({ children }: { children: ReactNode }) {
  const [items, setItems] = useState<CartItem[]>([])
  const [isOpen, setIsOpen] = useState(false)
  const [hydrated, setHydrated] = useState(false)

  useEffect(() => {
    try {
      const saved = localStorage.getItem('ironforge-cart')
      if (saved) setItems(JSON.parse(saved))
    } catch {}
    setHydrated(true)
  }, [])

  useEffect(() => {
    if (hydrated) localStorage.setItem('ironforge-cart', JSON.stringify(items))
  }, [items, hydrated])

  const addItem = useCallback((product: Product, flavor = '', size = '') => {
    setItems((prev) => {
      const key = `${product.id}__${flavor}__${size}`
      const existing = prev.find(
        (i) => i.product.id === product.id && i.selectedFlavor === flavor && i.selectedSize === size,
      )
      if (existing) {
        return prev.map((i) =>
          i.product.id === product.id && i.selectedFlavor === flavor && i.selectedSize === size
            ? { ...i, quantity: i.quantity + 1 }
            : i,
        )
      }
      return [...prev, { product, quantity: 1, selectedFlavor: flavor, selectedSize: size }]
    })
    setIsOpen(true)
  }, [])

  const removeItem = useCallback((productId: string, flavor: string, size: string) => {
    setItems((prev) =>
      prev.filter(
        (i) => !(i.product.id === productId && i.selectedFlavor === flavor && i.selectedSize === size),
      ),
    )
  }, [])

  const updateQuantity = useCallback(
    (productId: string, flavor: string, size: string, quantity: number) => {
      if (quantity <= 0) {
        removeItem(productId, flavor, size)
        return
      }
      setItems((prev) =>
        prev.map((i) =>
          i.product.id === productId && i.selectedFlavor === flavor && i.selectedSize === size
            ? { ...i, quantity }
            : i,
        ),
      )
    },
    [removeItem],
  )

  const clearCart = useCallback(() => setItems([]), [])

  const totalItems = items.reduce((sum, i) => sum + i.quantity, 0)
  const subtotal = items.reduce((sum, i) => sum + (i.product.salePrice ?? i.product.price) * i.quantity, 0)
  const freeShippingProgress = Math.min((subtotal / FREE_SHIPPING_THRESHOLD) * 100, 100)

  return (
    <CartContext.Provider
      value={{
        items,
        addItem,
        removeItem,
        updateQuantity,
        clearCart,
        isOpen,
        setIsOpen,
        totalItems,
        subtotal,
        freeShippingThreshold: FREE_SHIPPING_THRESHOLD,
        freeShippingProgress,
      }}
    >
      {children}
    </CartContext.Provider>
  )
}

export function useCart() {
  const ctx = useContext(CartContext)
  if (!ctx) throw new Error('useCart must be used within CartProvider')
  return ctx
}
