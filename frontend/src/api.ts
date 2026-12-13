export type AppRole = 'ADMIN' | 'ACCOUNTANT'

export interface SessionUser {
  id: number
  username: string
  role: AppRole
}

interface ApiProblem {
  detail?: string
  code?: string
  fieldErrors?: Record<string, string>
}

export class ApiError extends Error {
  readonly status: number
  readonly code?: string

  constructor(status: number, message: string, code?: string) {
    super(message)
    this.name = 'ApiError'
    this.status = status
    this.code = code
  }
}

const API_BASE = '/api/v1'

// Bật dữ liệu mẫu: tạo file .env.local ở thư mục frontend, ghi VITE_USE_MOCK=true
export const USE_MOCK = import.meta.env.VITE_USE_MOCK === 'true'
// Thử giao diện của kế toán: thêm VITE_MOCK_ROLE=ACCOUNTANT vào .env.local
const MOCK_USER: SessionUser = {
  id: 0,
  username: 'demo',
  role: import.meta.env.VITE_MOCK_ROLE === 'ACCOUNTANT' ? 'ACCOUNTANT' : 'ADMIN',
}

async function request<T>(path: string, init: RequestInit = {}): Promise<T> {
  const headers = new Headers(init.headers)
  headers.set('Accept', 'application/json, application/problem+json')
  const response = await fetch(`${API_BASE}${path}`, {
    ...init,
    credentials: 'same-origin',
    headers,
  })

  if (!response.ok) {
    const problem = await response.json().catch(() => ({} as ApiProblem)) as ApiProblem
    throw new ApiError(
      response.status,
      problem.detail ?? 'Yêu cầu chưa thành công.',
      problem.code,
    )
  }

  if (response.status === 204) return undefined as T
  return response.json() as Promise<T>
}

function cookieValue(name: string): string | undefined {
  const prefix = `${name}=`
  const cookie = document.cookie.split('; ').find((item) => item.startsWith(prefix))
  return cookie ? decodeURIComponent(cookie.slice(prefix.length)) : undefined
}

async function csrfHeader(): Promise<Record<string, string>> {
  const csrf = await request<{ headerName: string; cookieName: string }>('/auth/csrf')
  const token = cookieValue('XSRF-TOKEN')
  if (!token) throw new Error('CSRF cookie was not set by the server.')
  return { [csrf.headerName]: token }
}

export async function getCurrentUser(): Promise<SessionUser | null> {
  if (USE_MOCK) return MOCK_USER
  try {
    return await request<SessionUser>('/auth/me')
  } catch (error) {
    if (error instanceof ApiError && error.status === 401) return null
    throw error
  }
}

export async function login(username: string, password: string): Promise<SessionUser> {
  if (USE_MOCK) return MOCK_USER
  const headers = await csrfHeader()
  return request<SessionUser>('/auth/login', {
    method: 'POST',
    headers: { ...headers, 'Content-Type': 'application/x-www-form-urlencoded' },
    body: new URLSearchParams({ username, password }).toString(),
  })
}

export async function logout(): Promise<void> {
  if (USE_MOCK) return
  const headers = await csrfHeader()
  await request<void>('/auth/logout', { method: 'POST', headers })
}

// ============================================================
// M4 - Quản lý căn hộ, cư dân, xe, chỉ số điện/nước
// Kiểu dữ liệu và endpoint theo báo cáo M2 (/api/v1/...).
// Chỗ ghi "CHƯA XÁC NHẬN" cần hỏi lại M2 trước khi nối API thật.
// ============================================================

export type Status = 'ACTIVE' | 'INACTIVE'

export interface Apartment { id: number; code: string; building: string; floor: number; areaM2: number; status: Status }
export type ApartmentInput = Omit<Apartment, 'id'>

export interface Person { id: number; displayName: string; status: Status }

// Chủ sở hữu căn hộ: mỗi căn hộ có tối đa một chủ sở hữu hiện hành; một người có thể sở hữu nhiều căn
export interface ApartmentOwner { apartmentId: number; personId: number; activeFrom: string; activeTo: string | null }
export type OwnerInput = Pick<ApartmentOwner, 'apartmentId' | 'personId' | 'activeFrom'>

export interface Household {
  id: number; apartmentId: number; householdCode: string
  activeFrom: string; activeTo: string | null; status: Status
}
export interface HouseholdInput { apartmentId: number; householdCode: string; activeFrom: string }

export interface HouseholdResident {
  householdId: number; personId: number; relationship: string
  activeFrom: string; activeTo: string | null
}
export type ResidentInput = Pick<HouseholdResident, 'householdId' | 'personId' | 'relationship' | 'activeFrom'>

export interface Vehicle { id: number; householdId: number; vehicleType: string; plateNumber: string; status: Status }
export type VehicleInput = Omit<Vehicle, 'id' | 'status'>

// GET /fee-types do M3 cung cấp (có SANITATION, SERVICE, MANAGEMENT, PARKING, ELECTRICITY, WATER, CONTRIBUTION).
// Các trường code/name/unit đã được xác nhận (M3).
export interface FeeType { id: number; code: string; name: string; unit: string }
// CHƯA CÓ endpoint liệt kê kỳ thu: M3 chỉ có POST /billing-periods và GET /billing-periods/{id}/summary
// (thống kê tình trạng nộp, không dùng để chọn kỳ). Cần đề nghị bổ sung GET /billing-periods.
export interface BillingPeriod { id: number; name: string } // BE trả trường `name`

export interface MeterReading {
  id: number; apartmentId: number; feeTypeId: number; periodId: number
  previousValue: number; currentValue: number; readAt: string; usage: number
}
export type MeterReadingInput = Omit<MeterReading, 'id' | 'usage'>

export interface ManagementApi {
  listApartments(): Promise<Apartment[]>
  createApartment(data: ApartmentInput): Promise<Apartment>
  updateApartment(id: number, data: ApartmentInput): Promise<Apartment>
  deactivateApartment(id: number): Promise<Apartment>

  listOwners(apartmentId?: number): Promise<ApartmentOwner[]>
  addOwner(data: OwnerInput): Promise<ApartmentOwner>
  endOwner(apartmentId: number, personId: number, activeFrom: string, activeTo: string): Promise<ApartmentOwner>

  listPersons(q: string): Promise<Person[]>
  createPerson(displayName: string): Promise<Person>
  deactivatePerson(id: number): Promise<Person>

  listHouseholds(apartmentId?: number): Promise<Household[]>
  createHousehold(data: HouseholdInput): Promise<Household>
  listResidents(householdId: number): Promise<HouseholdResident[]>
  addResident(data: ResidentInput): Promise<HouseholdResident>
  endResident(householdId: number, personId: number, activeFrom: string, activeTo: string): Promise<HouseholdResident>

  listVehicles(): Promise<Vehicle[]>
  createVehicle(data: VehicleInput): Promise<Vehicle>
  updateVehicle(id: number, data: VehicleInput): Promise<Vehicle>
  deactivateVehicle(id: number): Promise<Vehicle>

  listFeeTypes(): Promise<FeeType[]>
  listPeriods(): Promise<BillingPeriod[]>
  listMeterReadings(): Promise<MeterReading[]>
  createMeterReading(data: MeterReadingInput): Promise<MeterReading>
  updateMeterReading(id: number, data: MeterReadingInput): Promise<MeterReading>
}

async function sendJson<T>(method: 'POST' | 'PUT' | 'PATCH', path: string, body?: unknown): Promise<T> {
  const headers = await csrfHeader()
  return request<T>(path, {
    method,
    headers: { ...headers, 'Content-Type': 'application/json' },
    body: body === undefined ? undefined : JSON.stringify(body),
  })
}

// Căn hộ: M2 cho biết dữ liệu có biến boolean `active`, trong khi báo cáo M2 ghi `status`.
// CHƯA XÁC NHẬN tên trường thật: nhận cả hai khi đọc, gửi cả hai khi ghi (Spring bỏ qua trường thừa).
type RawApartment = Omit<Apartment, 'status'> & { status?: Status; active?: boolean }

function toApartment(raw: RawApartment): Apartment {
  const { status, active, ...rest } = raw
  return { ...rest, status: status ?? (active === false ? 'INACTIVE' : 'ACTIVE') }
}

const apartmentBody = (d: ApartmentInput) => ({ ...d, active: d.status === 'ACTIVE' })

// Loại phí: nếu BE không trả `unit` thì dùng đơn vị mặc định của điện/nước để không hiện "undefined"
const UNIT_FALLBACK: Record<string, string> = { ELECTRICITY: 'kWh', WATER: 'm³' }
type RawFeeType = Omit<FeeType, 'unit'> & { unit?: string | null }
const toFeeType = (raw: RawFeeType): FeeType => ({ ...raw, unit: raw.unit || UNIT_FALLBACK[raw.code] || '' })

// Giả định: các endpoint danh sách trả về mảng JSON (CHƯA XÁC NHẬN, có thể có phân trang)
export const realApi: ManagementApi = {
  listApartments: async () => (await request<RawApartment[]>('/apartments')).map(toApartment),
  createApartment: async (d) => toApartment(await sendJson<RawApartment>('POST', '/apartments', apartmentBody(d))),
  updateApartment: async (id, d) =>
    toApartment(await sendJson<RawApartment>('PUT', `/apartments/${id}`, apartmentBody(d))),
  deactivateApartment: async (id) =>
    toApartment(await sendJson<RawApartment>('PATCH', `/apartments/${id}/deactivate`)),

  listOwners: (apartmentId) =>
    request(apartmentId === undefined ? '/apartment-owners' : `/apartments/${apartmentId}/owners`),
  addOwner: (d) => sendJson('POST', '/apartment-owners', d),
  endOwner: (apartmentId, personId, activeFrom, activeTo) =>
    sendJson(
      'PATCH',
      `/apartment-owners/${apartmentId}/${personId}/end?activeFrom=${encodeURIComponent(activeFrom)}&activeTo=${encodeURIComponent(activeTo)}`,
    ),

  listPersons: (q) => request(`/persons?q=${encodeURIComponent(q)}`),
  createPerson: (displayName) => sendJson('POST', '/persons', { displayName, status: 'ACTIVE' }),
  deactivatePerson: (id) => sendJson('PATCH', `/persons/${id}/deactivate`),

  listHouseholds: (apartmentId) =>
    request(apartmentId === undefined ? '/households' : `/households?apartmentId=${apartmentId}`),
  createHousehold: (d) => sendJson('POST', '/households', { ...d, status: 'ACTIVE' }),
  listResidents: (householdId) => request(`/households/${householdId}/residents`),
  addResident: (d) => sendJson('POST', '/household-residents', d),
  // M2 xác nhận: PATCH với tham số trên query (không có body). Bản ghi được xác định bởi
  // (householdId, personId, activeFrom); endpoint này chỉ dành cho ADMIN.
  endResident: (householdId, personId, activeFrom, activeTo) =>
    sendJson(
      'PATCH',
      `/household-residents/${householdId}/${personId}?activeFrom=${encodeURIComponent(activeFrom)}&activeTo=${encodeURIComponent(activeTo)}`,
    ),

  listVehicles: () => request('/vehicles'),
  createVehicle: (d) => sendJson('POST', '/vehicles', { ...d, status: 'ACTIVE' }),
  updateVehicle: (id, d) => sendJson('PUT', `/vehicles/${id}`, { ...d, status: 'ACTIVE' }),
  deactivateVehicle: (id) => sendJson('PATCH', `/vehicles/${id}/deactivate`),

  listFeeTypes: async () => (await request<RawFeeType[]>('/fee-types')).map(toFeeType), // M3 đã có endpoint
  listPeriods: () => request('/billing-periods'),     // CHƯA CÓ: cần đề nghị M2/M3 bổ sung
  listMeterReadings: () => request('/meter-readings'),
  createMeterReading: (d) => sendJson('POST', '/meter-readings', d),
  updateMeterReading: (id, d) => sendJson('PUT', `/meter-readings/${id}`, d),
}