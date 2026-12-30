import type { Config } from 'tailwindcss'

const config: Config = {
  content: [
    './app/**/*.{ts,tsx}',
    './components/**/*.{ts,tsx}',
    './context/**/*.{ts,tsx}',
  ],
  theme: {
    extend: {
      colors: {
        brand: {
          red: '#FF1F1F',
          'red-dark': '#CC0000',
          'red-light': '#FF4444',
          volt: '#D4FF00',
          dark: '#080808',
          card: '#111111',
          muted: '#1a1a1a',
          border: '#222222',
          'border-light': '#333333',
        },
      },
      fontFamily: {
        display: ['var(--font-anton)', 'Impact', 'sans-serif'],
        body: ['var(--font-inter)', 'Arial', 'sans-serif'],
      },
      animation: {
        'ping-slow': 'ping 2s cubic-bezier(0,0,0.2,1) infinite',
      },
    },
  },
  plugins: [],
}

export default config
