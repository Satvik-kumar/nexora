import type { Config } from 'tailwindcss';

const config: Config = {
  content: ['./src/**/*.{js,ts,jsx,tsx,mdx}'],
  theme: {
    extend: {
      colors: {
        nexora: {
          indigo: '#1E1B4B',
          violet: '#6D28D9',
          teal: '#0D9488',
          bg: '#F8FAFC',
        },
      },
    },
  },
  plugins: [],
};
export default config;
