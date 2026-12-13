import { ApiError } from '../api'
import type {
  Apartment, ApartmentOwner, BillingPeriod, FeeType, Household, HouseholdResident, ManagementApi,
  MeterReading, Person, Vehicle,
} from '../api'

// Dữ liệu mẫu trong bộ nhớ (mất khi tải lại trang). Luật kiểm tra mô phỏng
// theo báo cáo M2 để thử các trạng thái lỗi của giao diện.

const apartments: Apartment[] = [
  { id: 1, code: 'A-101', building: 'A', floor: 1, areaM2: 62.5, status: 'ACTIVE' },
  { id: 2, code: 'A-102', building: 'A', floor: 1, areaM2: 75, status: 'ACTIVE' },
  { id: 3, code: 'B-201', building: 'B', floor: 2, areaM2: 80.2, status: 'ACTIVE' },
  { id: 4, code: 'B-305', building: 'B', floor: 3, areaM2: 95, status: 'INACTIVE' },
]
const persons: Person[] = [
  { id: 1, displayName: 'Nguyễn Văn A', status: 'ACTIVE' },
  { id: 2, displayName: 'Trần Thị B', status: 'ACTIVE' },
  { id: 3, displayName: 'Lê Văn C', status: 'ACTIVE' },
  { id: 4, displayName: 'Phạm Thị D', status: 'ACTIVE' },
]
const owners: ApartmentOwner[] = [
  { apartmentId: 1, personId: 1, activeFrom: '2025-01-01', activeTo: null },
  { apartmentId: 2, personId: 3, activeFrom: '2025-03-01', activeTo: null },
  { apartmentId: 3, personId: 4, activeFrom: '2024-01-01', activeTo: '2025-12-31' },
]
const households: Household[] = [
  { id: 1, apartmentId: 1, householdCode: 'HH-A-101', activeFrom: '2025-01-01', activeTo: null, status: 'ACTIVE' },
  { id: 2, apartmentId: 2, householdCode: 'HH-A-102', activeFrom: '2025-03-01', activeTo: null, status: 'ACTIVE' },
]
const residents: HouseholdResident[] = [
  { householdId: 1, personId: 1, relationship: 'Chủ hộ', activeFrom: '2025-01-01', activeTo: null },
  { householdId: 1, personId: 2, relationship: 'Vợ/Chồng', activeFrom: '2025-01-01', activeTo: null },
  { householdId: 2, personId: 3, relationship: 'Chủ hộ', activeFrom: '2025-03-01', activeTo: null },
]
const vehicles: Vehicle[] = [
  { id: 1, householdId: 1, vehicleType: 'MOTORBIKE', plateNumber: '59X112345', status: 'ACTIVE' },
  { id: 2, householdId: 2, vehicleType: 'CAR', plateNumber: '51H99999', status: 'ACTIVE' },
]
const feeTypes: FeeType[] = [
  { id: 1, code: 'ELECTRICITY', name: 'Điện', unit: 'kWh' },
  { id: 2, code: 'WATER', name: 'Nước', unit: 'm³' },
  { id: 3, code: 'PARKING', name: 'Gửi xe', unit: 'xe' },
]
const periods: BillingPeriod[] = [
  { id: 1, name: 'Tháng 11/2026' },
  { id: 2, name: 'Tháng 12/2026' },
]
const readings: MeterReading[] = [
  { id: 1, apartmentId: 1, feeTypeId: 1, periodId: 1, previousValue: 1200, currentValue: 1325, readAt: '2026-11-28', usage: 125 },
  { id: 2, apartmentId: 2, feeTypeId: 1, periodId: 1, previousValue: 800, currentValue: 910, readAt: '2026-11-28', usage: 110 },
  { id: 3, apartmentId: 1, feeTypeId: 2, periodId: 1, previousValue: 300, currentValue: 312, readAt: '2026-11-28', usage: 12 },
]

let nextId = 100
const delay = () => new Promise((resolve) => setTimeout(resolve, 150))
const copy = <T extends object>(item: T): T => ({ ...item })
const conflict = (message: string) => new ApiError(409, message, 'CONFLICT')
const invalid = (message: string) => new ApiError(400, message, 'VALIDATION')
const normalizePlate = (plate: string) => plate.toUpperCase().replace(/[^A-Z0-9]/g, '')

function find<T extends { id: number }>(list: T[], id: number, name: string): T {
  const item = list.find((entry) => entry.id === id)
  if (!item) throw new ApiError(404, `Không tìm thấy ${name}.`, 'NOT_FOUND')
  return item
}

export const mockApi: ManagementApi = {
  async listApartments() { await delay(); return apartments.map(copy) },
  async createApartment(data) {
    await delay()
    const code = data.code.trim().toUpperCase()
    if (!code) throw invalid('Mã căn hộ không được để trống.')
    if (data.areaM2 <= 0) throw invalid('Diện tích phải lớn hơn 0.')
    if (apartments.some((a) => a.code === code)) throw conflict('Mã căn hộ đã tồn tại.')
    const created: Apartment = { ...data, code, id: nextId++ }
    apartments.push(created)
    return copy(created)
  },
  async updateApartment(id, data) {
    await delay()
    const item = find(apartments, id, 'căn hộ')
    const code = data.code.trim().toUpperCase()
    if (apartments.some((a) => a.code === code && a.id !== id)) throw conflict('Mã căn hộ đã tồn tại.')
    Object.assign(item, data, { code })
    return copy(item)
  },
  async deactivateApartment(id) {
    await delay()
    const item = find(apartments, id, 'căn hộ')
    item.status = 'INACTIVE'
    return copy(item)
  },

  async listOwners(apartmentId) {
    await delay()
    return owners.filter((o) => apartmentId === undefined || o.apartmentId === apartmentId).map(copy)
  },
  async addOwner(data) {
    await delay()
    if (owners.some((o) => o.apartmentId === data.apartmentId && o.activeTo === null)) {
      throw conflict('Căn hộ đã có chủ sở hữu hiện tại. Hãy kết thúc sở hữu hiện tại trước.')
    }
    const created: ApartmentOwner = { ...data, activeTo: null }
    owners.push(created)
    return copy(created)
  },
  async endOwner(apartmentId, personId, activeFrom, activeTo) {
    await delay()
    const item = owners.find(
      (o) => o.apartmentId === apartmentId && o.personId === personId && o.activeFrom === activeFrom && o.activeTo === null,
    )
    if (!item) throw new ApiError(404, 'Không tìm thấy chủ sở hữu hiện tại.', 'NOT_FOUND')
    if (activeTo < item.activeFrom) throw invalid('Ngày kết thúc không được trước ngày bắt đầu sở hữu.')
    item.activeTo = activeTo
    return copy(item)
  },

  async listPersons(q) {
    await delay()
    const keyword = q.toLowerCase()
    return persons.filter((p) => p.displayName.toLowerCase().includes(keyword)).map(copy)
  },
  async createPerson(displayName) {
    await delay()
    if (!displayName.trim()) throw invalid('Họ tên không được để trống.')
    const created: Person = { id: nextId++, displayName: displayName.trim(), status: 'ACTIVE' }
    persons.push(created)
    return copy(created)
  },
  async deactivatePerson(id) {
    await delay()
    const item = find(persons, id, 'nhân khẩu')
    item.status = 'INACTIVE'
    return copy(item)
  },

  async listHouseholds(apartmentId) {
    await delay()
    return households.filter((h) => apartmentId === undefined || h.apartmentId === apartmentId).map(copy)
  },
  async createHousehold(data) {
    await delay()
    if (households.some((h) => h.apartmentId === data.apartmentId && h.status === 'ACTIVE')) {
      throw conflict('Căn hộ đã có hộ đang hoạt động.')
    }
    const created: Household = { ...data, id: nextId++, activeTo: null, status: 'ACTIVE' }
    households.push(created)
    return copy(created)
  },
  async listResidents(householdId) {
    await delay()
    return residents.filter((r) => r.householdId === householdId).map(copy)
  },
  async addResident(data) {
    await delay()
    if (residents.some((r) => r.householdId === data.householdId && r.personId === data.personId && r.activeFrom === data.activeFrom)) {
      throw conflict('Cư dân này đã được thêm vào hộ với cùng ngày bắt đầu.')
    }
    const created: HouseholdResident = { ...data, activeTo: null }
    residents.push(created)
    return copy(created)
  },
  async endResident(householdId, personId, activeFrom, activeTo) {
    await delay()
    const item = residents.find((r) => r.householdId === householdId && r.personId === personId && r.activeFrom === activeFrom)
    if (!item) throw new ApiError(404, 'Không tìm thấy bản ghi cư trú này.', 'NOT_FOUND')
    if (activeTo < item.activeFrom) throw invalid('Ngày kết thúc không được trước ngày bắt đầu cư trú.')
    item.activeTo = activeTo
    return copy(item)
  },

  async listVehicles() { await delay(); return vehicles.map(copy) },
  async createVehicle(data) {
    await delay()
    const plate = normalizePlate(data.plateNumber)
    if (!plate) throw invalid('Biển số không hợp lệ.')
    if (vehicles.some((v) => v.status === 'ACTIVE' && v.plateNumber === plate)) throw conflict('Biển số này đang được đăng ký.')
    const created: Vehicle = { ...data, plateNumber: plate, id: nextId++, status: 'ACTIVE' }
    vehicles.push(created)
    return copy(created)
  },
  async updateVehicle(id, data) {
    await delay()
    const item = find(vehicles, id, 'xe')
    const plate = normalizePlate(data.plateNumber)
    if (vehicles.some((v) => v.id !== id && v.status === 'ACTIVE' && v.plateNumber === plate)) throw conflict('Biển số này đang được đăng ký.')
    Object.assign(item, data, { plateNumber: plate })
    return copy(item)
  },
  async deactivateVehicle(id) {
    await delay()
    const item = find(vehicles, id, 'xe')
    item.status = 'INACTIVE'
    return copy(item)
  },

  async listFeeTypes() { await delay(); return feeTypes.map(copy) },
  async listPeriods() { await delay(); return periods.map(copy) },
  async listMeterReadings() { await delay(); return readings.map(copy) },
  async createMeterReading(data) {
    await delay()
    if (data.previousValue < 0) throw invalid('Chỉ số cũ không được âm.')
    if (data.currentValue < data.previousValue) throw invalid('Chỉ số mới phải lớn hơn hoặc bằng chỉ số cũ.')
    if (readings.some((r) => r.apartmentId === data.apartmentId && r.feeTypeId === data.feeTypeId && r.periodId === data.periodId)) {
      throw conflict('Căn hộ này đã có chỉ số cho kỳ và loại phí đã chọn.')
    }
    const created: MeterReading = { ...data, id: nextId++, usage: data.currentValue - data.previousValue }
    readings.push(created)
    return copy(created)
  },
  async updateMeterReading(id, data) {
    await delay()
    const item = find(readings, id, 'chỉ số')
    if (data.currentValue < data.previousValue) throw invalid('Chỉ số mới phải lớn hơn hoặc bằng chỉ số cũ.')
    Object.assign(item, data, { usage: data.currentValue - data.previousValue })
    return copy(item)
  },
}