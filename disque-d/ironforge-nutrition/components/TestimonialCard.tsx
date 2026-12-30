import { Star, BadgeCheck } from 'lucide-react'
import { Testimonial } from '@/types'

interface Props {
  testimonial: Testimonial
}

export default function TestimonialCard({ testimonial }: Props) {
  return (
    <div className="flex-shrink-0 w-80 bg-brand-card border border-brand-border rounded-2xl p-6 flex flex-col gap-4">
      {/* Stars */}
      <div className="flex gap-0.5">
        {Array.from({ length: 5 }).map((_, i) => (
          <Star
            key={i}
            className={`w-4 h-4 ${
              i < testimonial.rating ? 'fill-yellow-400 text-yellow-400' : 'fill-gray-700 text-gray-700'
            }`}
          />
        ))}
      </div>

      {/* Review text */}
      <p className="text-gray-300 text-sm leading-relaxed flex-1">"{testimonial.review}"</p>

      {/* Stat */}
      {testimonial.stat && (
        <div className="px-3 py-2 bg-brand-red/10 border border-brand-red/20 rounded-xl">
          <p className="text-brand-red text-xs font-bold">{testimonial.stat}</p>
        </div>
      )}

      {/* Author */}
      <div className="flex items-center gap-3 pt-2 border-t border-brand-border">
        <img
          src={testimonial.avatar}
          alt={testimonial.name}
          className="w-10 h-10 rounded-full object-cover border-2 border-brand-border"
        />
        <div className="flex-1 min-w-0">
          <div className="flex items-center gap-1">
            <p className="text-white font-semibold text-sm">{testimonial.name}</p>
            {testimonial.verified && (
              <BadgeCheck className="w-3.5 h-3.5 text-brand-volt flex-shrink-0" />
            )}
          </div>
          <p className="text-gray-600 text-xs">{testimonial.location}</p>
        </div>
      </div>
    </div>
  )
}
