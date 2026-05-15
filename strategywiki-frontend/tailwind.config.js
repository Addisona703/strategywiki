/** @type {import('tailwindcss').Config} */
export default {
  content: ['./index.html', './src/**/*.{vue,ts}'],
  theme: {
    extend: {
      fontFamily: {
        sans: ['Inter', 'ui-sans-serif', 'system-ui', 'sans-serif'],
      },
      colors: {
        ink: '#18212f',
        harbor: '#0f5e72',
        brass: '#b8832f',
        parchment: '#f4efe3',
        moss: '#54724a',
      },
    },
  },
  plugins: [],
}
