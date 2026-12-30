'use client'

import { useState, use } from 'react'
import { notFound } from 'next/navigation'
import { motion } from 'framer-motion'
import { Star, ShoppingCart, Zap, Shield, Truck, RotateCcw, ChevronLeft, Minus, Plus } from 'lucide-react'
import Link from 'next/link'
import { getProductBySlug, products } from '@/data/products'
import { useCart } from '@/context/CartContext'
import ProductCard from '@/components/ProductCard'
import { formatPrice, getDiscount } from '@/lib/utils'

const TABS = ['Description', 'Nutrition Facts', 'Ingredients', 'Reviews']

interface Props {
  params: Promise<{ slug: string }>
}

export default function ProductPage({ params }: Props) {
  const { slug } = use(params)
  const product = getProductBySlug(slug)
  if (!product) notFound()

  const { addItem } = useCart()

  const [activeImage, setActiveImage] = useState(0)
  const [selectedFlavor, setSelectedFlavor] = useState(product.flavors[0])
  const [selectedSize, setSelectedSize] = useState(product.sizes[0])
  const [quantity, setQuantity] = useState(1)
  const [activeTab, setActiveTab] = useState('Description')
  const [added, setAdded] = useState(false)

  const price = product.salePrice ?? product.price
  const isOnSale = Boolean(product.salePrice)
  const discount = isOnSale ? getDiscount(product.price, product.salePrice!) : 0

  const handleAddToCart = () => {
    for (let i = 0; i < quantity; i++) {
      addItem(product, selectedFlavor, selectedSize)
    }
    setAdded(true)
    setTimeout(() => setAdded(false), 2000)
  }

  const related = products
    .filter((p) => p.category === product.category && p.id !== product.id)
    .slice(0, 4)

  return (
    <div className="min-h-screen bg-brand-dark pt-20">
      {/* Breadcrumb */}
      <div className="border-b border-brand-border">
        <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-4">
          <nav className="flex items-center gap-2 text-sm text-gray-500">
            <Link href="/" className="hover:text-white transition-colors">
              Home
            </Link>
            <span>/</span>
            <Link href="/shop" className="hover:text-white transition-colors">
              Shop
            </Link>
            <span>/</span>
            <span className="text-white line-clamp-1">{product.name}</span>
          </nav>
        </div>
      </div>

      <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-10">
        {/* Back button */}
        <Link
          href="/shop"
          className="inline-flex items-center gap-2 text-gray-500 hover:text-white text-sm mb-8 transition-colors"
        >
          <ChevronLeft className="w-4 h-4" />
          Back to Shop
        </Link>

        <div className="grid grid-cols-1 lg:grid-cols-2 gap-12">
          {/* Image gallery */}
          <div className="flex gap-4">
            {/* Thumbnails */}
            <div className="flex flex-col gap-2 w-16 flex-shrink-0">
              {product.images.map((img, i) => (
                <button
                  key={i}
                  onClick={() => setActiveImage(i)}
                  className={`w-16 h-16 rounded-lg overflow-hidden border-2 transition-colors ${
                    activeImage === i ? 'border-brand-red' : 'border-brand-border hover:border-brand-border-light'
                  }`}
                >
                  <img src={img} alt="" className="w-full h-full object-cover" />
                </button>
              ))}
            </div>

            {/* Main image */}
            <div className="flex-1 aspect-square rounded-2xl overflow-hidden bg-brand-muted relative group">
              <motion.img
                key={activeImage}
                src={product.images[activeImage]}
                alt={product.name}
                initial={{ opacity: 0 }}
                animate={{ opacity: 1 }}
                transition={{ duration: 0.3 }}
                className="w-full h-full object-cover transition-transform duration-500 group-hover:scale-105"
              />
              {product.badges.map((badge) => (
                <span
                  key={badge}
                  className={`absolute top-4 left-4 px-2.5 py-1 text-xs font-bold uppercase rounded-lg ${
                    badge === 'Sale'
                      ? 'bg-brand-red text-white'
                      : badge === 'New'
                      ? 'bg-brand-volt text-brand-dark'
                      : 'bg-white text-brand-dark'
                  }`}
                >
                  {badge === 'Sale' && discount ? `-${discount}%` : badge}
                </span>
              ))}
            </div>
          </div>

          {/* Product info */}
          <div className="flex flex-col gap-6">
            {/* Category + name */}
            <div>
              <p className="text-gray-500 text-xs uppercase tracking-[0.2em] font-semibold mb-2">
                {product.category.replace('-', ' ')} · {product.brand}
              </p>
              <h1 className="font-display text-3xl md:text-4xl text-white leading-tight tracking-wide mb-4">
                {product.name.toUpperCase()}
              </h1>

              {/* Rating */}
              <div className="flex items-center gap-3">
                <div className="flex items-center gap-1">
                  {Array.from({ length: 5 }).map((_, i) => (
                    <Star
                      key={i}
                      className={`w-4 h-4 ${
                        i < Math.round(product.rating)
                          ? 'fill-yellow-400 text-yellow-400'
                          : 'fill-gray-700 text-gray-700'
                      }`}
                    />
                  ))}
                </div>
                <span className="text-white font-semibold text-sm">{product.rating.toFixed(1)}</span>
                <span className="text-gray-500 text-sm">
                  ({product.reviewCount.toLocaleString()} reviews)
                </span>
              </div>
            </div>

            {/* Price */}
            <div className="flex items-baseline gap-3">
              <span className="text-white font-bold text-4xl">{formatPrice(price)}</span>
              {isOnSale && (
                <>
                  <span className="text-gray-500 text-xl line-through">{formatPrice(product.price)}</span>
                  <span className="bg-brand-red text-white text-sm font-bold px-2.5 py-1 rounded-lg">
                    -{discount}%
                  </span>
                </>
              )}
            </div>

            {/* Short description */}
            <p className="text-gray-400 text-base leading-relaxed">{product.shortDescription}</p>

            {/* Flavor selector */}
            {product.flavors.length > 1 && (
              <div>
                <p className="text-white text-sm font-semibold mb-3">
                  Flavor:{' '}
                  <span className="text-gray-400 font-normal">{selectedFlavor}</span>
                </p>
                <div className="flex flex-wrap gap-2">
                  {product.flavors.map((flavor) => (
                    <button
                      key={flavor}
                      onClick={() => setSelectedFlavor(flavor)}
                      className={`px-3 py-1.5 rounded-lg text-sm font-medium border transition-colors ${
                        selectedFlavor === flavor
                          ? 'bg-brand-red text-white border-brand-red'
                          : 'border-brand-border text-gray-400 hover:border-brand-border-light hover:text-white'
                      }`}
                    >
                      {flavor}
                    </button>
                  ))}
                </div>
              </div>
            )}

            {/* Size selector */}
            {product.sizes.length > 1 && (
              <div>
                <p className="text-white text-sm font-semibold mb-3">
                  Size: <span className="text-gray-400 font-normal">{selectedSize}</span>
                </p>
                <div className="flex flex-wrap gap-2">
                  {product.sizes.map((size) => (
                    <button
                      key={size}
                      onClick={() => setSelectedSize(size)}
                      className={`px-4 py-2 rounded-lg text-sm font-medium border transition-colors ${
                        selectedSize === size
                          ? 'bg-brand-red text-white border-brand-red'
                          : 'border-brand-border text-gray-400 hover:border-brand-border-light hover:text-white'
                      }`}
                    >
                      {size}
                    </button>
                  ))}
                </div>
              </div>
            )}

            {/* Quantity + CTA */}
            <div className="flex items-center gap-4">
              {/* Qty */}
              <div className="flex items-center gap-2 bg-brand-card border border-brand-border rounded-xl p-1.5">
                <button
                  onClick={() => setQuantity((q) => Math.max(1, q - 1))}
                  className="w-8 h-8 flex items-center justify-center text-gray-400 hover:text-white rounded-lg hover:bg-brand-muted transition-colors"
                >
                  <Minus className="w-4 h-4" />
                </button>
                <span className="text-white font-bold w-8 text-center text-lg">{quantity}</span>
                <button
                  onClick={() => setQuantity((q) => q + 1)}
                  className="w-8 h-8 flex items-center justify-center text-gray-400 hover:text-white rounded-lg hover:bg-brand-muted transition-colors"
                >
                  <Plus className="w-4 h-4" />
                </button>
              </div>

              {/* Add to cart */}
              <motion.button
                onClick={handleAddToCart}
                whileTap={{ scale: 0.97 }}
                className={`flex-1 flex items-center justify-center gap-2 py-4 rounded-xl font-bold text-base transition-all ${
                  added
                    ? 'bg-green-600 text-white'
                    : 'bg-brand-red text-white hover:bg-brand-red-dark shadow-lg shadow-brand-red/25 hover:shadow-brand-red/40'
                }`}
              >
                <ShoppingCart className="w-5 h-5" />
                {added ? 'Added to Cart!' : 'Add to Cart'}
              </motion.button>

              {/* Buy now */}
              <button className="flex items-center gap-2 px-6 py-4 border-2 border-brand-volt text-brand-volt rounded-xl font-bold text-base hover:bg-brand-volt hover:text-brand-dark transition-all">
                <Zap className="w-5 h-5 fill-current" />
                Buy Now
              </button>
            </div>

            {/* Trust badges */}
            <div className="grid grid-cols-3 gap-3 pt-2">
              {[
                { Icon: Truck, text: 'Free Shipping $75+' },
                { Icon: Shield, text: 'Secure Checkout' },
                { Icon: RotateCcw, text: '30-Day Returns' },
              ].map(({ Icon, text }) => (
                <div
                  key={text}
                  className="flex flex-col items-center gap-1.5 p-3 bg-brand-muted rounded-xl border border-brand-border text-center"
                >
                  <Icon className="w-4 h-4 text-gray-400" />
                  <span className="text-gray-500 text-[11px] font-medium leading-tight">{text}</span>
                </div>
              ))}
            </div>
          </div>
        </div>

        {/* Tabs */}
        <div className="mt-16">
          <div className="flex border-b border-brand-border mb-8 overflow-x-auto">
            {TABS.map((tab) => (
              <button
                key={tab}
                onClick={() => setActiveTab(tab)}
                className={`px-6 py-4 text-sm font-semibold whitespace-nowrap transition-colors border-b-2 -mb-px ${
                  activeTab === tab
                    ? 'border-brand-red text-white'
                    : 'border-transparent text-gray-500 hover:text-gray-300'
                }`}
              >
                {tab}
              </button>
            ))}
          </div>

          <div className="max-w-3xl">
            {activeTab === 'Description' && (
              <p className="text-gray-300 leading-relaxed text-base">{product.description}</p>
            )}
            {activeTab === 'Nutrition Facts' && (
              <div className="bg-brand-card border border-brand-border rounded-2xl p-6">
                <h3 className="text-white font-bold text-lg mb-4 pb-3 border-b-4 border-white">
                  Nutrition Facts
                </h3>
                <p className="text-gray-300 text-sm leading-relaxed whitespace-pre-line">
                  {product.nutritionFacts}
                </p>
              </div>
            )}
            {activeTab === 'Ingredients' && (
              <div>
                <h3 className="text-white font-semibold text-base mb-3">Full Ingredient List</h3>
                <p className="text-gray-400 text-sm leading-relaxed">{product.ingredients}</p>
                <div className="mt-6 p-4 bg-brand-card border border-brand-border rounded-xl">
                  <p className="text-gray-500 text-xs leading-relaxed">
                    <strong className="text-gray-300">Allergen Notice:</strong> Manufactured in a
                    facility that also processes milk, egg, soy, wheat, peanut, and tree nut products.
                    Consult your physician before using this product if you are pregnant, nursing, have
                    a medical condition, or are taking any medication.
                  </p>
                </div>
              </div>
            )}
            {activeTab === 'Reviews' && (
              <div>
                <div className="flex items-center gap-6 mb-8">
                  <div className="text-center">
                    <p className="font-display text-6xl text-white">{product.rating.toFixed(1)}</p>
                    <div className="flex justify-center gap-0.5 my-2">
                      {Array.from({ length: 5 }).map((_, i) => (
                        <Star
                          key={i}
                          className={`w-5 h-5 ${
                            i < Math.round(product.rating)
                              ? 'fill-yellow-400 text-yellow-400'
                              : 'fill-gray-700 text-gray-700'
                          }`}
                        />
                      ))}
                    </div>
                    <p className="text-gray-500 text-sm">
                      {product.reviewCount.toLocaleString()} reviews
                    </p>
                  </div>
                  <div className="flex-1 space-y-1.5">
                    {[5, 4, 3, 2, 1].map((stars) => {
                      const pct = stars >= Math.round(product.rating) ? (stars === 5 ? 72 : stars === 4 ? 20 : 5) : 3
                      return (
                        <div key={stars} className="flex items-center gap-3">
                          <span className="text-gray-500 text-xs w-4">{stars}</span>
                          <Star className="w-3 h-3 fill-yellow-400 text-yellow-400" />
                          <div className="flex-1 bg-brand-border rounded-full h-1.5 overflow-hidden">
                            <div
                              className="h-full bg-yellow-400 rounded-full"
                              style={{ width: `${pct}%` }}
                            />
                          </div>
                          <span className="text-gray-600 text-xs w-8">{pct}%</span>
                        </div>
                      )
                    })}
                  </div>
                </div>
                <p className="text-gray-500 text-sm">
                  Review display coming soon. We are aggregating verified purchase reviews.
                </p>
              </div>
            )}
          </div>
        </div>

        {/* Related products */}
        {related.length > 0 && (
          <div className="mt-20">
            <h2 className="font-display text-3xl text-white tracking-wide mb-8">
              YOU MAY ALSO LIKE
            </h2>
            <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-5">
              {related.map((p) => (
                <ProductCard key={p.id} product={p} />
              ))}
            </div>
          </div>
        )}
      </div>
    </div>
  )
}
