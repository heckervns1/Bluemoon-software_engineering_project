import { useState } from 'react'
import type { FormEvent } from 'react'
import type { Apartment, Household, Vehicle, VehicleInput } from '../api'
import { api } from './client'
import { Field, StateBlock, StatusBadge, errorMessage, useCanEdit, useLoad } from './ui'

// Loại xe theo M3: phí gửi xe được tính theo MOTORBIKE và CAR
const VEHICLE_TYPES = [
  { value: 'MOTORBIKE', label: 'Xe máy' },
  { value: 'CAR', label: 'Ô tô' },
]
const typeLabel = (value: string) => VEHICLE_TYPES.find((t) => t.value === value)?.label ?? value

export default function VehiclesView() {
  const vehicles = useLoad(() => api.listVehicles(), [])
  const apartments = useLoad(() => api.listApartments(), [])
  const households = useLoad(() => api.listHouseholds(), [])
  const canEdit = useCanEdit()
  const [q, setQ] = useState('')
  const [editing, setEditing] = useState<Vehicle | 'new' | null>(null)
  const [actionError, setActionError] = useState('')

  const loading = vehicles.loading || apartments.loading || households.loading
  const error = vehicles.error || apartments.error || households.error

  const apartmentCodeOf = (householdId: number) => {
    const household = households.data?.find((h) => h.id === householdId)
    return apartments.data?.find((a) => a.id === household?.apartmentId)?.code ?? '—'
  }

  // Lọc biển số ở giao diện để tránh lỗi bộ lọc kết hợp của API xe
  const keyword = q.replace(/[^a-z0-9]/gi, '').toUpperCase()
  const items = (vehicles.data ?? []).filter((v) => v.plateNumber.includes(keyword))

  async function deactivate(vehicle: Vehicle) {
    if (!window.confirm(`Ngừng đăng ký xe ${vehicle.plateNumber}?`)) return
    setActionError('')
    try {
      await api.deactivateVehicle(vehicle.id)
      vehicles.reload()
    } catch (reason) {
      setActionError(errorMessage(reason))
    }
  }

  return (
    <section>
      <div className="mgmt-toolbar">
        <input aria-label="Tìm biển số" onChange={(e) => setQ(e.target.value)} placeholder="Tìm theo biển số" type="search" value={q} />
        {canEdit && <button className="button" onClick={() => setEditing('new')} type="button">Đăng ký xe</button>}
      </div>

      {editing && canEdit && (
        <VehicleForm
          apartments={apartments.data ?? []}
          households={households.data ?? []}
          initial={editing === 'new' ? null : editing}
          key={editing === 'new' ? 'new' : editing.id}
          onCancel={() => setEditing(null)}
          onSaved={() => { setEditing(null); vehicles.reload() }}
        />
      )}
      {actionError && <p className="error-message" role="alert">{actionError}</p>}

      <StateBlock
        empty={items.length === 0}
        emptyText={vehicles.data?.length ? 'Không có xe nào khớp biển số.' : 'Chưa có xe nào được đăng ký.'}
        error={error}
        loading={loading}
      >
        <div className="table-wrap">
          <table className="mgmt-table">
            <thead><tr><th>Biển số</th><th>Loại xe</th><th>Căn hộ</th><th>Trạng thái</th><th /></tr></thead>
            <tbody>
              {items.map((v) => (
                <tr key={v.id}>
                  <td>{v.plateNumber}</td>
                  <td>{typeLabel(v.vehicleType)}</td>
                  <td>{apartmentCodeOf(v.householdId)}</td>
                  <td><StatusBadge status={v.status} /></td>
                  <td className="mgmt-actions">
                    {canEdit && v.status === 'ACTIVE' && (
                      <>
                        <button className="button button-secondary" onClick={() => setEditing(v)} type="button">Sửa</button>
                        <button className="button button-secondary" onClick={() => deactivate(v)} type="button">Ngừng</button>
                      </>
                    )}
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </StateBlock>
    </section>
  )
}

function VehicleForm(props: {
  initial: Vehicle | null; apartments: Apartment[]; households: Household[]
  onCancel: () => void; onSaved: () => void
}) {
  const { initial } = props
  // Xe thuộc hộ đang hoạt động của căn hộ; khi sửa vẫn giữ hộ hiện tại của xe
  const options = props.households
    .filter((h) => h.status === 'ACTIVE' || h.id === initial?.householdId)
    .map((h) => ({ id: h.id, label: `${props.apartments.find((a) => a.id === h.apartmentId)?.code ?? '?'} (hộ ${h.householdCode})` }))

  // Xe cũ có loại ngoài danh sách vẫn được giữ nguyên khi sửa
  const legacyTypes = initial && !VEHICLE_TYPES.some((t) => t.value === initial.vehicleType)
    ? [{ value: initial.vehicleType, label: initial.vehicleType }]
    : []
  const [householdId, setHouseholdId] = useState(initial ? String(initial.householdId) : '')
  const [vehicleType, setVehicleType] = useState(initial?.vehicleType ?? '')
  const [plateNumber, setPlateNumber] = useState(initial?.plateNumber ?? '')
  const [errors, setErrors] = useState<Record<string, string>>({})
  const [serverError, setServerError] = useState('')
  const [saving, setSaving] = useState(false)

  async function submit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    const next: Record<string, string> = {}
    if (!householdId) next.householdId = 'Chọn căn hộ (hộ đang hoạt động).'
    if (!vehicleType) next.vehicleType = 'Chọn loại xe.'
    if (!plateNumber.trim()) next.plateNumber = 'Nhập biển số.'
    else if (!/^[A-Za-z0-9 .\-]{4,15}$/.test(plateNumber.trim())) next.plateNumber = 'Biển số chỉ gồm chữ, số, dấu cách, dấu chấm hoặc gạch ngang (4–15 ký tự).'
    setErrors(next)
    setServerError('')
    if (Object.keys(next).length > 0) return

    const payload: VehicleInput = { householdId: Number(householdId), vehicleType: vehicleType.trim(), plateNumber: plateNumber.trim() }
    setSaving(true)
    try {
      if (initial) await api.updateVehicle(initial.id, payload)
      else await api.createVehicle(payload)
      props.onSaved()
    } catch (reason) {
      setServerError(errorMessage(reason, 'Chưa lưu được thông tin xe.'))
    } finally {
      setSaving(false)
    }
  }

  return (
    <form className="mgmt-form" noValidate onSubmit={submit}>
      <h2>{initial ? `Sửa xe ${initial.plateNumber}` : 'Đăng ký xe'}</h2>
      <div className="mgmt-form-grid">
        <Field error={errors.householdId} label="Căn hộ">
          <select onChange={(e) => setHouseholdId(e.target.value)} value={householdId}>
            <option value="">Chọn căn hộ</option>
            {options.map((o) => <option key={o.id} value={o.id}>{o.label}</option>)}
          </select>
        </Field>
        <Field error={errors.vehicleType} label="Loại xe">
          <select onChange={(e) => setVehicleType(e.target.value)} value={vehicleType}>
            <option value="">Chọn loại xe</option>
            {[...VEHICLE_TYPES, ...legacyTypes].map((t) => <option key={t.value} value={t.value}>{t.label}</option>)}
          </select>
        </Field>
        <Field error={errors.plateNumber} label="Biển số">
          <input onChange={(e) => setPlateNumber(e.target.value)} value={plateNumber} />
        </Field>
      </div>
      {serverError && <p className="error-message" role="alert">{serverError}</p>}
      <div className="mgmt-actions">
        <button className="button" disabled={saving} type="submit">{saving ? 'Đang lưu…' : 'Lưu xe'}</button>
        <button className="button button-secondary" onClick={props.onCancel} type="button">Hủy</button>
      </div>
    </form>
  )
}