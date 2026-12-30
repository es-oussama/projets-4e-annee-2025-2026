export type Category =
  | 'whey-protein'
  | 'creatine'
  | 'pre-workout'
  | 'mass-gainers'
  | 'vitamins'
  | 'accessories'

export type Goal = 'bulk' | 'cut' | 'strength' | 'endurance'
export type Badge = 'Bestseller' | 'New' | 'Sale' | 'Limited' | 'Popular'

export interface Product {
  id: string
  name: string
  slug: string
  category: Category
  price: number
  salePrice?: number
  images: string[]
  description: string
  shortDescription: string
  ingredients: string
  nutritionFacts: string
  flavors: string[]
  sizes: string[]
  rating: number
  reviewCount: number
  stock: number
  badges: Badge[]
  goals: Goal[]
  brand: string
}

export interface CartItem {
  product: Product
  quantity: number
  selectedFlavor: string
  selectedSize: string
}

export interface Bundle {
  id: string
  name: string
  slug: string
  productIds: string[]
  originalPrice: number
  bundlePrice: number
  image: string
  description: string
  badge?: string
  goal: Goal
  includes: string[]
}

export interface Testimonial {
  id: string
  name: string
  location: string
  avatar: string
  rating: number
  review: string
  stat?: string
  verified: boolean
}

export interface CategoryInfo {
  id: Category
  label: string
  description: string
  image: string
  count: number
  accent: string
}
