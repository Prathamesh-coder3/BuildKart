export type Role = 'BUYER' | 'SELLER' | 'ADMIN'
export type ApprovalStatus = 'PENDING' | 'APPROVED' | 'REJECTED'
export type RequestStatus = 'OPEN' | 'QUOTED' | 'ACCEPTED' | 'CANCELLED'
export type QuoteStatus = 'PENDING' | 'ACCEPTED' | 'REJECTED'
export interface User { id: number; fullName: string; email: string; phone: string; role: Role; enabled: boolean }
export interface AuthResponse { token: string; user: User }
export interface Category { id: number; name: string; slug: string; description?: string; active: boolean }
export interface Product { id: number; sellerId: number; sellerName: string; businessName: string; categoryId: number; categoryName: string; productName: string; description: string; brand?: string; price: number; unit: string; quantity: number; minimumOrderQuantity: number; city: string; active: boolean; createdAt: string }
export interface Page<T> { content: T[]; totalElements: number; totalPages: number; number: number; size: number }
export interface MaterialRequest { id: number; buyerId: number; buyerName: string; categoryId: number; categoryName: string; materialName: string; requestedQuantity: number; unit: string; deliveryCity: string; deliveryAddress?: string; additionalNotes?: string; status: RequestStatus; quoteCount: number; createdAt: string }
export interface Quote { id: number; requestId: number; sellerId: number; sellerName: string; businessName: string; sellerCity: string; productId: number; productName: string; unitPrice: number; requestedQuantity: number; materialTotal: number; deliveryCharge: number; totalCost: number; estimatedDeliveryDays: number; description?: string; status: QuoteStatus; createdAt: string }
export interface DashboardStats { totalUsers: number; totalBuyers: number; totalSellers: number; pendingSellerApprovals: number; totalProducts: number; totalOpenRequests: number; totalQuotations: number }
export interface PendingSeller { id: number; userId: number; fullName: string; email: string; phone: string; businessName: string; description?: string; businessAddress: string; city: string; state: string; approvalStatus: ApprovalStatus }
export interface AdminUser { id: number; fullName: string; email: string; phone: string; role: Role; enabled: boolean }
export interface SellerStatusDto { businessName: string; city: string; approvalStatus: ApprovalStatus }
