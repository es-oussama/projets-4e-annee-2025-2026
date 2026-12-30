import Hero from '@/components/sections/Hero'
import TrustBar from '@/components/sections/TrustBar'
import FeaturedCategories from '@/components/sections/FeaturedCategories'
import BestSellers from '@/components/sections/BestSellers'
import BundlesSection from '@/components/sections/BundlesSection'
import WhyChooseUs from '@/components/sections/WhyChooseUs'
import Testimonials from '@/components/sections/Testimonials'
import InstagramGrid from '@/components/sections/InstagramGrid'
import NewsletterForm from '@/components/NewsletterForm'

export default function HomePage() {
  return (
    <>
      <Hero />
      <TrustBar />
      <FeaturedCategories />
      <BestSellers />
      <BundlesSection />
      <WhyChooseUs />
      <Testimonials />
      <InstagramGrid />
      <NewsletterForm />
    </>
  )
}
