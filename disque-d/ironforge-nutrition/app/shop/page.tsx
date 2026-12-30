'use client'

import { useState, useMemo } from 'react'
import { motion } from 'framer-motion'
import { SlidersHorizontal, ChevronDown, X } from 'lucide-react'
import ProductCard from '@/components/ProductCard'
import { products } from '@/data/products'
import { Category, Goal } from '@/types'

const CATEGORIES: { id: Category | 'all'; label: string }[] = [
  { id: 'all', label: 'All Products' },
  { id: 'whey-protein', label: 'Whey Protein' },
  { id: 'creatine', label: 'Creatine' },
  { id: 'pre-workout', label: 'Pre-Workout' },
  { id: 'mass-gainers', label: 'Mass Gainers' },
  { id: 'vitamins', label: 'Vitamins' },
  { id: 'accessories', label: 'Accessories' },
]

const GOALS: { id: Goal; label: string }[] = [
  { id: 'bulk', label: 'Bulk' },
  { id: 'cut', label: 'Cut' },
  { id: 'strength', label: 'Strength' },
  { id: 'endurance', label: 'Endurance' },
]

const SORTS = [
  { id: 'featured', label: 'Featured' },
  { id: 'price-asc', label: 'Price: Low to High' },
  { id: 'price-desc', label: 'Price: High to Low' },
  { id: 'rating', label: 'Best Rated' },
  { id: 'reviews', label: 'Most Reviewed' },
]

export default function ShopPage() {
  const [category, setCategory] = useState<Category | 'all'>('all')
  const [goals, setGoals] = useState<Goal[]>([])
  const [sort, setSort] = useState('featured')
  const [maxPrice, setMaxPrice] = useState(200)
  const [filtersOpen, setFiltersOpen] = useState(false)

  const toggleGoal = (goal: Goal) =>
    setGoals((prev) => (prev.includes(goal) ? prev.filter((g) => g !== goal) : [...prev, goal]))

  const filtered = useMemo(() => {
    let list = [...products]
    if (category !== 'all') list = list.filter((p) => p.category === category)
    if (goals.length) list = list.filter((p) => goals.some((g) => p.goals.includes(g)))
    list = list.filter((p) => (p.salePrice ?? p.price) <= maxPrice)

    switch (sort) {
      case 'price-asc':
        list.sort((a, b) => (a.salePrice ?? a.price) - (b.salePrice ?? b.price))
        break
      case 'price-desc':
        list.sort((a, b) => (b.salePrice ?? b.price) - (a.salePrice ?? a.price))
        break
      case 'rating':
        list.sort((a, b) => b.rating - a.rating)
        break
      case 'reviews':
        list.sort((a, b) => b.reviewCount - a.reviewCount)
        break
    }
    return list
  }, [category, goals, sort, maxPrice])

  const activeFilters = (category !== 'all' ? 1 : 0) + goals.length + (maxPrice < 200 ? 1 : 0)

  return (
    <div className="min-h-screen bg-brand-dark pt-20">
      {/* Breadcrumb */}
      <div className="border-b border-brand-border">
        <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-4">
          <nav className="flex items-center gap-2 text-sm text-gray-500">
            <a href="/" className="hover:text-white transition-colors">
              Home
            </a>
            <span>/</span>
            <span className="text-white">Shop</span>
          </nav>
        </div>
      </div>

      <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8">
        {/* Page header */}
        <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-4 mb-8">
          <div>
            <h1 className="font-display text-3xl md:text-4xl text-white tracking-wide">
              ALL PRODUCTS
            </h1>
            <p className="text-gray-500 text-sm mt-1">
              {filtered.length} product{filtered.length !== 1 ? 's' : ''}
            </p>
          </div>

          <div className="flex items-center gap-3">
            {/* Sort */}
            <div className="relative">
              <select
                value={sort}
                onChange={(e) => setSort(e.target.value)}
                className="appearance-none bg-brand-card border border-brand-border text-white text-sm rounded-xl px-4 py-2.5 pr-9 focus:outline-none focus:border-brand-red cursor-pointer"
              >
                {SORTS.map((s) => (
                  <option key={s.id} value={s.id}>
                    {s.label}
                  </option>
                ))}
              </select>
              <ChevronDown className="absolute right-3 top-1/2 -translate-y-1/2 w-4 h-4 text-gray-500 pointer-events-none" />
            </div>

            {/* Filter toggle (mobile) */}
            <button
              onClick={() => setFiltersOpen((v) => !v)}
              className="flex items-center gap-2 px-4 py-2.5 bg-brand-card border border-brand-border text-white text-sm rounded-xl hover:border-brand-border-light transition-colors lg:hidden"
            >
              <SlidersHorizontal className="w-4 h-4" />
              Filters
              {activeFilters > 0 && (
                <span className="bg-brand-red text-white text-[10px] font-bold rounded-full w-4 h-4 flex items-center justify-center">
                  {activeFilters}
                </span>
              )}
            </button>
          </div>
        </div>

        <div className="flex gap-8">
          {/* Sidebar filters */}
          <aside
            className={`${
              filtersOpen ? 'flex' : 'hidden'
            } lg:flex flex-col w-64 flex-shrink-0 gap-8`}
          >
            {/* Category */}
            <div>
              <h3 className="text-white font-bold text-sm uppercase tracking-wider mb-4">Category</h3>
              <div className="space-y-1">
                {CATEGORIES.map((cat) => (
                  <button
                    key={cat.id}
                    onClick={() => setCategory(cat.id)}
                    className={`w-full flex items-center justify-between px-3 py-2 rounded-lg text-sm transition-colors ${
                      category === cat.id
                        ? 'bg-brand-red/15 text-brand-red border border-brand-red/30'
                        : 'text-gray-400 hover:text-white hover:bg-brand-muted'
                    }`}
                  >
                    {cat.label}
                    <span className="text-xs text-gray-600">
                      {cat.id === 'all'
                        ? products.length
                        : products.filter((p) => p.category === cat.id).length}
                    </span>
                  </button>
                ))}
              </div>
            </div>

            {/* Goal */}
            <div>
              <h3 className="text-white font-bold text-sm uppercase tracking-wider mb-4">Goal</h3>
              <div className="flex flex-wrap gap-2">
                {GOALS.map((goal) => (
                  <button
                    key={goal.id}
                    onClick={() => toggleGoal(goal.id)}
                    className={`px-3 py-1.5 rounded-lg text-xs font-semibold uppercase tracking-wide border transition-colors ${
                      goals.includes(goal.id)
                        ? 'bg-brand-red text-white border-brand-red'
                        : 'border-brand-border text-gray-400 hover:border-brand-border-light hover:text-white'
                    }`}
                  >
                    {goal.label}
                  </button>
                ))}
              </div>
            </div>

            {/* Price range */}
            <div>
              <div className="flex items-center justify-between mb-4">
                <h3 className="text-white font-bold text-sm uppercase tracking-wider">Max Price</h3>
                <span className="text-brand-red text-sm font-bold">${maxPrice}</span>
              </div>
              <input
                type="range"
                min={10}
                max={200}
                value={maxPrice}
                onChange={(e) => setMaxPrice(Number(e.target.value))}
                className="w-full accent-brand-red"
              />
              <div className="flex justify-between text-gray-600 text-xs mt-1">
                <span>$10</span>
                <span>$200</span>
              </div>
            </div>

            {/* Clear filters */}
            {activeFilters > 0 && (
              <button
                onClick={() => {
                  setCategory('all')
                  setGoals([])
                  setMaxPrice(200)
                }}
                className="flex items-center gap-2 text-sm text-brand-red hover:text-brand-red-light transition-colors"
              >
                <X className="w-4 h-4" />
                Clear all filters
              </button>
            )}
          </aside>

          {/* Product grid */}
          <div className="flex-1 min-w-0">
            {filtered.length === 0 ? (
              <div className="flex flex-col items-center justify-center py-24 text-center">
                <p className="text-gray-400 text-lg font-medium mb-2">No products found</p>
                <p className="text-gray-600 text-sm">Try adjusting your filters</p>
              </div>
            ) : (
              <motion.div
                layout
                className="grid grid-cols-1 sm:grid-cols-2 xl:grid-cols-3 2xl:grid-cols-4 gap-5"
              >
                {filtered.map((product) => (
                  <motion.div key={product.id} layout initial={{ opacity: 0 }} animate={{ opacity: 1 }}>
                    <ProductCard product={product} />
                  </motion.div>
                ))}
              </motion.div>
            )}
          </div>
        </div>
      </div>
    </div>
  )
}
