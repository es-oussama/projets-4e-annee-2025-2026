import Link from 'next/link'
import { ArrowRight } from 'lucide-react'
import { CategoryInfo } from '@/types'

interface Props {
  category: CategoryInfo
}

export default function CategoryCard({ category }: Props) {
  return (
    <Link
      href={`/shop?category=${category.id}`}
      className="group relative overflow-hidden rounded-2xl aspect-[4/3] flex items-end block"
    >
      {/* Background image */}
      <img
        src={category.image}
        alt={category.label}
        className="absolute inset-0 w-full h-full object-cover transition-transform duration-700 group-hover:scale-110"
        loading="lazy"
      />

      {/* Gradient overlay */}
      <div
        className="absolute inset-0 transition-opacity duration-300"
        style={{
          background: `linear-gradient(to top, rgba(8,8,8,0.95) 0%, rgba(8,8,8,0.4) 50%, rgba(8,8,8,0.1) 100%)`,
        }}
      />

      {/* Accent line */}
      <div
        className="absolute top-0 left-0 right-0 h-0.5 transition-all duration-300 opacity-0 group-hover:opacity-100"
        style={{ background: category.accent }}
      />

      {/* Content */}
      <div className="relative z-10 p-5 w-full">
        <p className="text-gray-400 text-xs uppercase tracking-widest font-semibold mb-1">
          {category.count} products
        </p>
        <div className="flex items-center justify-between">
          <h3 className="text-white font-bold text-lg leading-tight" style={{ fontFamily: 'var(--font-display)' }}>
            {category.label}
          </h3>
          <div
            className="w-8 h-8 rounded-full flex items-center justify-center flex-shrink-0 translate-x-2 opacity-0 group-hover:translate-x-0 group-hover:opacity-100 transition-all duration-300"
            style={{ background: category.accent }}
          >
            <ArrowRight className="w-4 h-4 text-black" />
          </div>
        </div>
      </div>
    </Link>
  )
}
