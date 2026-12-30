import { Truck, RotateCcw, FlaskConical, Users } from 'lucide-react'

const ITEMS = [
  { Icon: Truck, text: 'Free Shipping Over $75' },
  { Icon: RotateCcw, text: '30-Day Money Back Guarantee' },
  { Icon: FlaskConical, text: 'Third-Party Lab Certified' },
  { Icon: Users, text: '50,000+ Athletes & Counting' },
]

export default function TrustBar() {
  return (
    <div className="bg-brand-red relative overflow-hidden">
      {/* Diagonal pattern overlay */}
      <div
        className="absolute inset-0 opacity-10"
        style={{
          backgroundImage:
            'repeating-linear-gradient(-45deg, transparent, transparent 10px, rgba(255,255,255,0.3) 10px, rgba(255,255,255,0.3) 11px)',
        }}
      />
      <div className="relative max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
        <div className="grid grid-cols-2 lg:grid-cols-4 divide-x divide-white/20">
          {ITEMS.map(({ Icon, text }) => (
            <div
              key={text}
              className="flex items-center justify-center gap-2.5 py-4 px-4 text-white"
            >
              <Icon className="w-4 h-4 flex-shrink-0 opacity-90" />
              <span className="text-xs sm:text-sm font-semibold tracking-wide whitespace-nowrap">
                {text}
              </span>
            </div>
          ))}
        </div>
      </div>
    </div>
  )
}
