import { describe, expect, it } from 'vitest'
import { render, screen } from '@testing-library/react'
import { StatusPill } from './ui'
import { money } from './ProductCard'

describe('shared marketplace UI', () => {
  it('shows the current workflow status', () => {
    render(<StatusPill value="PENDING" />)
    expect(screen.getByText('PENDING')).toBeInTheDocument()
  })
  it('formats marketplace prices in Indian rupees', () => {
    expect(money(1200)).toContain('1,200')
    expect(money(1200)).toContain('₹')
  })
})
