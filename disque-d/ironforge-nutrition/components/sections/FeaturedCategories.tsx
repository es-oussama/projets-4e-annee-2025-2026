'use client'

import { motion } from 'framer-motion'
import CategoryCard from '@/components/CategoryCard'
import { CategoryInfo } from '@/types'

const CATEGORIES: CategoryInfo[] = [
  {
    id: 'whey-protein',
    label: 'Whey Protein',
    description: 'Build and repair muscle with premium protein',
    image: 'https://picsum.photos/seed/cat-whey/800/600',
    count: 5,
    accent: '#FF1F1F',
  },
  {
    id: 'creatine',
    label: 'Creatine',
    description: 'The most researched performance supplement',
    image: 'https://picsum.photos/seed/cat-creatine/800/600',
    count: 4,
    accent: '#D4FF00',
  },
  {
    id: 'pre-workout',
    label: 'Pre-Workout',
    description: 'Explosive energy and skin-splitting pumps',
    image: 'https://picsum.photos/seed/cat-preworkout/800/600',
    count: 4,
    accent: '#FF1F1F',
  },
  {
    id: 'mass-gainers',
    label: 'Mass Gainers',
    description: 'High-calorie formulas for serious bulk',
    image: 'https://picsum.photos/seed/cat-massgainer/800/600',
    count: 4,
    accent: '#FF6B35',
  },
  {
    id: 'vitamins',
    label: 'Vitamins & Health',
    description: 'Complete micronutrient support for athletes',
    image: 'https://picsum.photos/seed/cat-vitamins/800/600',
    count: 4,
    accent: '#4ADE80',
  },
  {
    id: 'accessories',
    label: 'Accessories',
    description: 'Gear built to last through the hardest sessions',
    image: 'https://picsum.photos/seed/cat-accessories/800/600',
    count: 5,
    accent: '#60A5FA',
  },
]

const container = {
  hidden: {},
  show: { transition: { staggerChildren: 0.08 } },
}

const item = {
  hidden: { opacity: 0, y: 24 },
  show: { opacity: 1, y: 0, transition: { duration: 0.5 } },
}

export default function FeaturedCategories() {
  return (
    <section className="py-20 px-4 bg-brand-dark">
      <div className="max-w-7xl mx-auto">
        {/* Header */}
        <motion.div
          initial={{ opacity: 0, y: 20 }}
          whileInView={{ opacity: 1, y: 0 }}
          viewport={{ once: true }}
          transition={{ duration: 0.6 }}
          className="flex flex-col sm:flex-row sm:items-end justify-between gap-4 mb-12"
        >
          <div>
            <p className="text-brand-red text-xs font-bold uppercase tracking-[0.25em] mb-2">
              Browse by Category
            </p>
            <h2 className="font-display text-4xl md:text-5xl text-white tracking-wide">
              FIND YOUR FUEL
            </h2>
          </div>
          <p className="text-gray-500 text-sm max-w-xs leading-relaxed">
            From muscle-building protein to recovery essentials — everything engineered for performance.
          </p>
        </motion.div>

        {/* Grid */}
        <motion.div
          variants={container}
          initial="hidden"
          whileInView="show"
          viewport={{ once: true, margin: '-50px' }}
          className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-4"
        >
          {CATEGORIES.map((cat) => (
            <motion.div key={cat.id} variants={item}>
              <CategoryCard category={cat} />
            </motion.div>
          ))}
        </motion.div>
      </div>
    </section>
  )
}
