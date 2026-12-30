# IronForge Nutrition — E-Commerce Frontend

A modern, high-converting bodybuilding supplements e-commerce frontend built with Next.js 16, Tailwind CSS v3, Framer Motion, and TypeScript.

## Quick Start

> **Requirements:** Node.js ≥ 20 (project uses Next.js 16). Use `nvm use 23` if you have nvm.

```bash
# Install dependencies
npm install

# Start dev server
npm run dev
```

Open [http://localhost:3000](http://localhost:3000).

**Windows note:** The project lives at `D:\ironforge-nutrition` because C: drive was full. Run the dev server from `D:\ironforge-nutrition` using Node.js 20+.

## Tech Stack

| Tool | Version | Purpose |
|---|---|---|
| **Next.js** | 16 | App Router, SSR/SSG |
| **React** | 19 | UI library |
| **TypeScript** | 5 | Type safety |
| **Tailwind CSS** | v3 | Utility-first styling |
| **Framer Motion** | 12 | Animations & transitions |
| **Lucide React** | 1.x | Icon system |
| **Zustand / Context** | — | Cart state (localStorage) |

## Project Structure

```
ironforge-nutrition/
├── app/
│   ├── layout.tsx              # Root layout — fonts, CartProvider, Navbar, Footer
│   ├── page.tsx                # Homepage (all sections composed here)
│   ├── globals.css             # Tailwind base + global styles
│   ├── shop/
│   │   ├── page.tsx            # Shop — sidebar filters, sort, product grid
│   │   └── [slug]/
│   │       └── page.tsx        # Product detail — gallery, variants, tabs
│   └── bundles/
│       └── page.tsx            # Bundles — stack cards + savings calculator
│
├── components/
│   ├── Navbar.tsx              # Sticky navbar — transparent → solid on scroll
│   ├── Footer.tsx              # Multi-column footer with social links
│   ├── CartDrawer.tsx          # Slide-in cart drawer — free shipping bar
│   ├── ProductCard.tsx         # Reusable product card with add-to-cart
│   ├── CategoryCard.tsx        # Category grid card with hover animation
│   ├── TestimonialCard.tsx     # Review card with transformation stats
│   ├── NewsletterForm.tsx      # Email capture with success state
│   └── sections/
│       ├── Hero.tsx            # Full-screen hero with animated headline
│       ├── TrustBar.tsx        # Red trust badges bar
│       ├── FeaturedCategories.tsx  # 6-card category grid
│       ├── BestSellers.tsx     # Horizontal scroll carousel
│       ├── BundlesSection.tsx  # 4-column bundle cards
│       ├── WhyChooseUs.tsx     # 4 feature blocks + CTA strip
│       ├── Testimonials.tsx    # Horizontal testimonial carousel
│       └── InstagramGrid.tsx   # 8-tile IG community grid
│
├── context/
│   └── CartContext.tsx         # Cart state — persisted to localStorage
│
├── data/
│   ├── products.ts             # 26 mock products across 6 categories
│   ├── bundles.ts              # 4 curated bundles with savings
│   └── testimonials.ts         # 6 verified customer testimonials
│
├── lib/
│   └── utils.ts                # cn(), formatPrice(), getDiscount()
│
├── tailwind.config.ts          # Custom brand colors + fonts
└── types/
    └── index.ts                # All TypeScript interfaces
```

## Design System

| Token | Value | Usage |
|---|---|---|
| `brand-red` | `#FF1F1F` | Primary CTA, accents, badges |
| `brand-volt` | `#D4FF00` | Secondary accent, savings badges |
| `brand-dark` | `#080808` | Primary background |
| `brand-card` | `#111111` | Card backgrounds |
| `brand-muted` | `#1a1a1a` | Hover states, subtle sections |
| `brand-border` | `#222222` | Default borders |
| Font (Display) | Anton | Hero headings, section titles |
| Font (Body) | Inter | Body copy, UI elements |

## Pages

| Route | Description |
|---|---|
| `/` | Homepage — Hero, Trust Bar, Categories, Best Sellers, Bundles, Why Us, Testimonials, IG Grid, Newsletter |
| `/shop` | Product grid with sidebar filters (category, goal, max price) + sort dropdown |
| `/shop/[slug]` | Product detail — image gallery, flavor/size pickers, quantity, tabs, related products |
| `/bundles` | All bundles with savings calculator and "add entire stack" functionality |

## Key Features

- **Cart persists to localStorage** — survives page refresh
- **Cart drawer** slides in automatically on add-to-cart with free-shipping progress bar
- **Filters** in `/shop` are fully reactive (category, goal, price range)
- **Mobile responsive** — hamburger nav, horizontal scroll carousels, stacked grids
- **Framer Motion** — scroll-triggered fade-ins, hover lift effects, animated cart badge
- **Server-ready** — all data in `/data/*.ts`, easy to swap with API calls

## Extending the Project

### Connect a real backend
Replace the imports from `/data/products.ts` with `fetch()` calls in async server components:
```tsx
// Before (mock)
import { products } from '@/data/products'

// After (API)
const products = await fetch('/api/products').then(r => r.json())
```

### Add Shopify
Install `@shopify/storefront-api-client` and replace data files with Storefront API queries.

### Add checkout
Integrate Stripe Elements or redirect to Shopify checkout. The cart context already calculates subtotals correctly.
