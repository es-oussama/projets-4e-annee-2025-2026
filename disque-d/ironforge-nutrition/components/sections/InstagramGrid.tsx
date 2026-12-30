'use client'

import { motion } from 'framer-motion'

const IgIcon = ({ className }: { className?: string }) => (
  <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round" className={className}><rect x="2" y="2" width="20" height="20" rx="5" ry="5"/><path d="M16 11.37A4 4 0 1 1 12.63 8 4 4 0 0 1 16 11.37z"/><line x1="17.5" y1="6.5" x2="17.51" y2="6.5"/></svg>
)

const POSTS = [
  { seed: 'ig-post-1', caption: '@marcus_lifts' },
  { seed: 'ig-post-2', caption: '@sarah_cuts_iron' },
  { seed: 'ig-post-3', caption: '@jordan_powerhouse' },
  { seed: 'ig-post-4', caption: '@alex_r_fitness' },
  { seed: 'ig-post-5', caption: '@priya_shreds' },
  { seed: 'ig-post-6', caption: '@tyler_b_strong' },
  { seed: 'ig-post-7', caption: '@ironforge_official' },
  { seed: 'ig-post-8', caption: '@deadlift_queen' },
]

export default function IgIconGrid() {
  return (
    <section className="py-20 px-4 bg-brand-card">
      <div className="max-w-7xl mx-auto">
        {/* Header */}
        <motion.div
          initial={{ opacity: 0, y: 20 }}
          whileInView={{ opacity: 1, y: 0 }}
          viewport={{ once: true }}
          transition={{ duration: 0.6 }}
          className="text-center mb-10"
        >
          <div className="flex items-center justify-center gap-2 mb-3">
            <IgIcon className="w-5 h-5 text-pink-500" />
            <p className="text-pink-500 text-xs font-bold uppercase tracking-[0.25em]">
              @IronForgeNutrition
            </p>
          </div>
          <h2 className="font-display text-4xl md:text-5xl text-white tracking-wide mb-3">
            JOIN THE COMMUNITY
          </h2>
          <p className="text-gray-500 text-base max-w-md mx-auto">
            Tag <span className="text-white font-semibold">#IronForgeFamily</span> and get featured.
            Real athletes. Real results.
          </p>
        </motion.div>

        {/* Grid */}
        <div className="grid grid-cols-2 sm:grid-cols-4 gap-2 sm:gap-3">
          {POSTS.map((post, i) => (
            <motion.a
              key={post.seed}
              href="#"
              initial={{ opacity: 0, scale: 0.95 }}
              whileInView={{ opacity: 1, scale: 1 }}
              viewport={{ once: true }}
              transition={{ delay: i * 0.07, duration: 0.4 }}
              className={`group relative overflow-hidden rounded-xl bg-brand-muted ${
                i === 0 ? 'sm:col-span-2 sm:row-span-2' : ''
              }`}
            >
              <div className={`aspect-square ${i === 0 ? '' : ''}`}>
                <img
                  src={`https://picsum.photos/seed/${post.seed}/600/600`}
                  alt={post.caption}
                  className="w-full h-full object-cover transition-transform duration-700 group-hover:scale-110"
                  loading="lazy"
                />
              </div>

              {/* Hover overlay */}
              <div className="absolute inset-0 bg-brand-dark/60 opacity-0 group-hover:opacity-100 transition-opacity duration-300 flex items-center justify-center">
                <div className="flex flex-col items-center gap-2 text-white">
                  <IgIcon className="w-6 h-6" />
                  <span className="text-xs font-semibold">{post.caption}</span>
                </div>
              </div>
            </motion.a>
          ))}
        </div>

        {/* Follow CTA */}
        <motion.div
          initial={{ opacity: 0, y: 16 }}
          whileInView={{ opacity: 1, y: 0 }}
          viewport={{ once: true }}
          transition={{ delay: 0.5, duration: 0.6 }}
          className="text-center mt-8"
        >
          <a
            href="https://instagram.com"
            target="_blank"
            rel="noopener noreferrer"
            className="inline-flex items-center gap-2.5 px-8 py-4 border border-brand-border text-gray-300 hover:text-white hover:border-pink-500/50 hover:bg-pink-500/5 rounded-xl font-semibold text-sm transition-all"
          >
            <IgIcon className="w-4 h-4 text-pink-500" />
            Follow on IgIcon
          </a>
        </motion.div>
      </div>
    </section>
  )
}
