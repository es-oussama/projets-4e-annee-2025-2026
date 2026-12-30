'use client'

import { motion } from 'framer-motion'
import Link from 'next/link'
import { Star, ShoppingCart } from 'lucide-react'
import { Product } from '@/types'
import { useCart } from '@/context/CartContext'
import { formatPrice, getDiscount } from '@/lib/utils'
import { cn } from '@/lib/utils'

const BADGE_STYLES: Record<string, string> = {
  Bestseller: 'bg-white text-brand-dark',
  New: 'bg-brand-volt text-brand-dark',
  Sale: 'bg-brand-red text-white',
  Limited: 'bg-orange-500 text-white',
  Popular: 'bg-purple-500 text-white',
}

interface Props {
  product: Product
  className?: string
}

export default function ProductCard({ product, className }: Props) {
  const { addItem } = useCart()
  const price = product.salePrice ?? product.price
  const isOnSale = Boolean(product.salePrice)
  const discount = isOnSale ? getDiscount(product.price, product.salePrice!) : 0

  return (
    <motion.div
      whileHover={{ y: -6 }}
      transition={{ type: 'spring', stiffness: 300, damping: 20 }}
      className={cn(
        'group relative flex flex-col bg-brand-card rounded-2xl overflow-hidden border border-brand-border hover:border-brand-red/40 transition-colors duration-300',
        className,
      )}
    >
      {/* Badges */}
      <div className="absolute top-3 left-3 z-10 flex flex-col gap-1.5">
        {product.badges.map((badge) => (
          <span
            key={badge}
            className={cn(
              'inline-block px-2.5 py-1 text-[10px] font-bold uppercase tracking-wider rounded-md',
              BADGE_STYLES[badge] ?? 'bg-brand-muted text-white',
            )}
          >
            {badge === 'Sale' && discount > 0 ? `-${discount}%` : badge}
          </span>
        ))}
      </div>

      {/* Image */}
      <Link href={`/shop/${product.slug}`} className="block relative overflow-hidden aspect-square bg-brand-muted">
        <img
          src={product.images[0]}
          alt={product.name}
          className="w-full h-full object-cover transition-transform duration-700 group-hover:scale-110"
          loading="lazy"
        />
        <div className="absolute inset-0 bg-gradient-to-t from-brand-dark/40 via-transparent to-transparent opacity-0 group-hover:opacity-100 transition-opacity duration-300" />
      </Link>

      {/* Body */}
      <div className="flex flex-col flex-1 p-4 gap-3">
        <div>
          <p className="text-gray-600 text-[11px] uppercase tracking-[0.15em] font-semibold mb-1">
            {product.category.replace('-', ' ')}
          </p>
          <Link href={`/shop/${product.slug}`}>
            <h3 className="text-white font-semibold text-sm leading-snug line-clamp-2 hover:text-brand-red transition-colors">
              {product.name}
            </h3>
          </Link>
        </div>

        {/* Rating */}
        <div className="flex items-center gap-1.5">
          <div className="flex">
            {Array.from({ length: 5 }).map((_, i) => (
              <Star
                key={i}
                className={cn(
                  'w-3 h-3',
                  i < Math.round(product.rating) ? 'fill-yellow-400 text-yellow-400' : 'fill-gray-700 text-gray-700',
                )}
              />
            ))}
          </div>
          <span className="text-gray-500 text-xs">
            {product.rating.toFixed(1)} ({product.reviewCount.toLocaleString('en-US')})
          </span>
        </div>

        {/* Price + CTA */}
        <div className="mt-auto flex items-center justify-between gap-2">
          <div className="flex flex-col">
            <span className="text-white font-bold text-base">{formatPrice(price)}</span>
            {isOnSale && (
              <span className="text-gray-500 text-xs line-through">{formatPrice(product.price)}</span>
            )}
          </div>
          <button
            onClick={() => addItem(product, product.flavors[0], product.sizes[0])}
            className="flex items-center gap-1.5 px-3 py-2 bg-brand-red/10 hover:bg-brand-red text-brand-red hover:text-white border border-brand-red/30 hover:border-brand-red rounded-xl text-xs font-bold tracking-wide transition-all duration-200 active:scale-95"
          >
            <ShoppingCart className="w-3.5 h-3.5" />
            Add
          </button>
        </div>
      </div>
    </motion.div>
  )
}
