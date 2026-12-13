import { ApiError } from '../api'

// ============================================================
// M5 - Khoản thu, thanh toán, công nợ & thống kê
// Gọi API thật của M3 (/api/v1/...), kiểu dữ liệu theo BillingDtos.java.
// ============================================================

export interface FeeTypeDto {
  id: number
  code: string
  name: string
  calculationBasis: 'PER_PERSON' | 'PER_AREA' | 'PER_VEHICLE' | 'PER_USAGE' | 'VOLUNTARY'
  mandatory: boolean
}

export interface BillingPeriodDto {
  id: number
  name: string
  feeTypeCode: string
  feeTypeName: string
  startsOn: string
  endsOn: string
  status: string
}

export interface ChargeItem {
  id: number
  householdId: number
  feeTypeCode: string
  periodId: number
  quantity: number
  unitRateSnapshotVnd: number
  amountDueVnd: number
  allocatedAmountVnd: number
  remainingBalanceVnd: number
  status: string
}

export interface GenerateResult {
  periodId: number
  createdCount: number
  totalAmountDueVnd: number
  charges: ChargeItem[]
  skippedWarnings: string[]
}

export interface PaymentDto {
  id: number
  householdId: number
  chargeId: number
  receivedAmountVnd: number
  method: string
  reference: string | null
  receivedAt: string
  recordedBy: number
  qrChannelInfo: string
}

export interface PeriodSummary {
  periodId: number
  periodName: string
  feeTypeCode: string
  totalChargesCount: number
  paidHouseholdsCount: number
  totalAmountDueVnd: number
  totalCollectedVnd: number
  totalRemainingVnd: number
}

export interface FeeRateDto {
  id: number
  feeTypeCode: string
  vehicleType: string | null
  unit: string
  amountVnd: number
  effectiveFrom: string
  effectiveTo: string | null
  status: string
}

export interface FeeRateInput {
  feeTypeCode: string
  vehicleType?: string
  unit: string
  amountVnd: number
  effectiveFrom: string
}

// Dữ liệu M2 dùng để hiển thị mã hộ / mã căn thay cho id
export interface HouseholdLite { id: number; apartmentId: number; householdCode: string; status: string }
export interface ApartmentLite { id: number; code: string; building: string | null }

const API_BASE = '/api/v1'

async function request<T>(path: string, init: RequestInit = {}): Promise<T> {
  const headers = new Headers(init.headers)
  headers.set('Accept', 'application/json, application/problem+json')
  const response = await fetch(`${API_BASE}${path}`, { ...init, credentials: 'same-origin', headers })
  if (!response.ok) {
    const problem = (await response.json().catch(() => ({}))) as { detail?: string; code?: string }
    throw new ApiError(response.status, problem.detail ?? 'Yêu cầu chưa thành công.', problem.code)
  }
  if (response.status === 204) return undefined as T
  return response.json() as Promise<T>
}

function cookieValue(name: string): string | undefined {
  const prefix = `${name}=`
  const cookie = document.cookie.split('; ').find((item) => item.startsWith(prefix))
  return cookie ? decodeURIComponent(cookie.slice(prefix.length)) : undefined
}

async function postJson<T>(path: string, body?: unknown): Promise<T> {
  const csrf = await request<{ headerName: string }>('/auth/csrf')
  const token = cookieValue('XSRF-TOKEN')
  if (!token) throw new ApiError(403, 'Không lấy được mã bảo vệ CSRF. Hãy tải lại trang.', 'CSRF_INVALID')
  return request<T>(path, {
    method: 'POST',
    headers: { [csrf.headerName]: token, 'Content-Type': 'application/json' },
    body: body === undefined ? undefined : JSON.stringify(body),
  })
}

export const billingApi = {
  listFeeTypes: () => request<FeeTypeDto[]>('/fee-types'),
  listFeeRates: () => request<FeeRateDto[]>('/fee-rates'),
  createFeeRate: (data: FeeRateInput) => postJson<FeeRateDto>('/fee-rates', data),

  listPeriods: () => request<BillingPeriodDto[]>('/billing-periods'),
  createPeriod: (data: { name: string; feeTypeCode: string; startsOn: string; endsOn: string }) =>
    postJson<BillingPeriodDto>('/billing-periods', data),
  // Chỉ ADMIN: đóng kỳ thu (CLOSED)
  closePeriod: (periodId: number) => postJson<BillingPeriodDto>(`/billing-periods/${periodId}/close`),
  // Chỉ ADMIN: lập khoản phải thu
  generateCharges: (periodId: number, data: { runDate?: string; voluntaryAmountsByHousehold?: Record<number, number> }) =>
    postJson<GenerateResult>(`/billing-periods/${periodId}/generate-charges`, data),

  // Không truyền periodId: lấy khoản phải thu của tất cả các kỳ
  listCharges: (periodId?: number) =>
    request<ChargeItem[]>(periodId === undefined ? '/charges' : `/charges?periodId=${periodId}`),
  getSummary: (periodId: number) => request<PeriodSummary>(`/billing-periods/${periodId}/summary`),

  // BR-06: chỉ một kênh QR duy nhất, số tiền phải đúng 100% số dư
  recordPayment: (data: { chargeId: number; receivedAmountVnd: number; reference?: string }) =>
    postJson<PaymentDto>('/payments', { ...data, method: 'STATIC_QR' }),

  listHouseholds: () => request<HouseholdLite[]>('/households'),
  listApartments: () => request<ApartmentLite[]>('/apartments'),
}
