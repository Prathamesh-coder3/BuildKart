import axios from 'axios'

export const api = axios.create({ baseURL: import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080/api', timeout: 15000 })
api.interceptors.request.use((config) => {
  const token = localStorage.getItem('buildkart_token')
  if (token) config.headers.Authorization = `Bearer ${token}`
  return config
})
export function errorMessage(error: unknown): string {
  if (axios.isAxiosError(error)) return error.response?.data?.message || error.message || 'Something went wrong. Please try again.'
  return error instanceof Error ? error.message : 'Something went wrong. Please try again.'
}
