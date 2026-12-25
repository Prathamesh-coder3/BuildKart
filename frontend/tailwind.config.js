import forms from '@tailwindcss/forms'
export default { content: ['./index.html', './src/**/*.{ts,tsx}'], theme: { extend: { colors: { ink: '#193451', blue: '#3168A8', paper: '#F4F6F9', success: '#21875B', warning: '#E69A32' } } }, plugins: [forms] }
