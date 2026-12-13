import { useState } from 'react'
import type { FormEvent } from 'react'
import type { Apartment, ApartmentInput, Person } from '../api'
import { api } from './client'
import { Field, StateBlock, StatusBadge, errorMessage, today, useCanEdit, useLoad } from './ui'

export default function ApartmentsView() {
  const { data, loading, error, reload } = useLoad(() => api.listApartments(), [])
  // Thông tin cho các cột chủ sở hữu, hộ hiện tại, số cư dân; lỗi ở đây không chặn bảng chính
  const extra = useLoad(async () => {
    const [owners, persons, households] = await Promise.all([api.listOwners(), api.listPersons(''), api.listHouseholds()])
    const activeHouseholds = households.filter((h) => h.status === 'ACTIVE')
    const residentLists = await Promise.all(activeHouseholds.map((h) => api.listResidents(h.id)))
    const counts = new Map<number, number>()
    activeHouseholds.forEach((h, index) => {
      counts.set(h.id, residentLists[index].filter((r) => r.activeTo === null).length)
    })
    return { owners, persons, households: activeHouseholds, counts }
  }, [])
  const canEdit = useCanEdit()
  const [q, setQ] = useState('')
  const [building, setBuilding] = useState('')
  const [statusFilter, setStatusFilter] = useState('')
  const [editing, setEditing] = useState<Apartment | 'new' | null>(null)
  const [ownerFor, setOwnerFor] = useState<Apartment | null>(null)
  const [actionError, setActionError] = useState('')

  // API căn hộ không có tham số tìm kiếm nên lọc ở phía giao diện
  const keyword = q.trim().toLowerCase()
  const buildings = Array.from(new Set((data ?? []).map((a) => a.building).filter(Boolean))).sort()
  const items = (data ?? []).filter(
    (a) =>
      `${a.code} ${a.building ?? ''}`.toLowerCase().includes(keyword) &&
      (building === '' || a.building === building) &&
      (statusFilter === '' || a.status === statusFilter),
  )

  const info = extra.data
  const ownerName = (apartmentId: number) => {
    if (extra.loading) return '…'
    const owner = info?.owners.find((o) => o.apartmentId === apartmentId && o.activeTo === null)
    return owner ? info?.persons.find((p) => p.id === owner.personId)?.displayName ?? `#${owner.personId}` : '—'
  }
  const householdOf = (apartmentId: number) => info?.households.find((h) => h.apartmentId === apartmentId)
  const residentCount = (apartmentId: number) => {
    if (extra.loading) return '…'
    const household = householdOf(apartmentId)
    return household ? String(info?.counts.get(household.id) ?? 0) : '—'
  }

  async function deactivate(apartment: Apartment) {
    if (!window.confirm(`Ngừng hoạt động căn hộ ${apartment.code}?`)) return
    setActionError('')
    try {
      await api.deactivateApartment(apartment.id)
      reload()
    } catch (reason) {
      setActionError(errorMessage(reason))
    }
  }

  // Kích hoạt lại = cập nhật căn hộ với trạng thái ACTIVE (CHƯA XÁC NHẬN M2 có cho phép qua PUT)
  async function reactivate(apartment: Apartment) {
    if (!window.confirm(`Kích hoạt lại căn hộ ${apartment.code}?`)) return
    setActionError('')
    try {
      const { id, ...rest } = apartment
      await api.updateApartment(id, { ...rest, status: 'ACTIVE' })
      reload()
    } catch (reason) {
      setActionError(errorMessage(reason))
    }
  }

  return (
    <section>
      <div className="mgmt-toolbar">
        <input
          aria-label="Tìm căn hộ"
          onChange={(event) => setQ(event.target.value)}
          placeholder="Tìm theo mã căn hộ hoặc tòa"
          type="search"
          value={q}
        />
        <Field label="Tòa">
          <select onChange={(e) => setBuilding(e.target.value)} value={building}>
            <option value="">Tất cả</option>
            {buildings.map((b) => <option key={b} value={b}>{b}</option>)}
          </select>
        </Field>
        <Field label="Trạng thái">
          <select onChange={(e) => setStatusFilter(e.target.value)} value={statusFilter}>
            <option value="">Tất cả</option>
            <option value="ACTIVE">Đang hoạt động</option>
            <option value="INACTIVE">Ngừng hoạt động</option>
          </select>
        </Field>
        {canEdit && <button className="button" onClick={() => setEditing('new')} type="button">Thêm căn hộ</button>}
      </div>

      {editing && canEdit && (
        <ApartmentForm
          initial={editing === 'new' ? null : editing}
          key={editing === 'new' ? 'new' : editing.id}
          onCancel={() => setEditing(null)}
          onSaved={() => { setEditing(null); reload() }}
        />
      )}
      {ownerFor && (
        <div className="mgmt-owner-panel">
          <OwnerPanel
            apartment={ownerFor}
            key={ownerFor.id}
            onChanged={extra.reload}
            onClose={() => setOwnerFor(null)}
            persons={info?.persons ?? []}
          />
        </div>
      )}
      {actionError && <p className="error-message" role="alert">{actionError}</p>}
      {extra.error && (
        <p className="mgmt-hint">Chưa tải được chủ sở hữu, hộ hiện tại và số cư dân: {extra.error}</p>
      )}

      <StateBlock
        empty={items.length === 0}
        emptyText={data?.length ? 'Không có căn hộ nào khớp từ khóa hoặc bộ lọc.' : 'Chưa có căn hộ nào. Chọn “Thêm căn hộ” để bắt đầu.'}
        error={error}
        loading={loading}
      >
        <div className="table-wrap">
          <table className="mgmt-table">
            <thead>
              <tr>
                <th>Mã căn hộ</th><th>Tòa</th><th>Tầng</th><th>Diện tích (m²)</th>
                <th>Chủ sở hữu</th><th>Hộ hiện tại</th><th>Số cư dân</th><th>Trạng thái</th><th />
              </tr>
            </thead>
            <tbody>
              {items.map((a) => (
                <tr key={a.id}>
                  <td>{a.code}</td>
                  <td>{a.building || '—'}</td>
                  <td>{a.floor ?? '—'}</td>
                  <td>{a.areaM2}</td>
                  <td>{ownerName(a.id)}</td>
                  <td>{householdOf(a.id)?.householdCode ?? '—'}</td>
                  <td>{residentCount(a.id)}</td>
                  <td><StatusBadge status={a.status} /></td>
                  <td className="mgmt-actions">
                    <button className="button button-secondary" onClick={() => setOwnerFor(a)} type="button">Chủ sở hữu</button>
                    {canEdit && (
                      <>
                        <button className="button button-secondary" onClick={() => setEditing(a)} type="button">Sửa</button>
                        {a.status === 'ACTIVE' ? (
                          <button className="button button-secondary" onClick={() => deactivate(a)} type="button">Ngừng</button>
                        ) : (
                          <button className="button button-secondary" onClick={() => reactivate(a)} type="button">Kích hoạt lại</button>
                        )}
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

function ApartmentForm(props: { initial: Apartment | null; onCancel: () => void; onSaved: () => void }) {
  const { initial } = props
  const [code, setCode] = useState(initial?.code ?? '')
  const [building, setBuilding] = useState(initial?.building ?? '')
  const [floor, setFloor] = useState(initial?.floor != null ? String(initial.floor) : '')
  const [areaM2, setAreaM2] = useState(initial ? String(initial.areaM2) : '')
  const [errors, setErrors] = useState<Record<string, string>>({})
  const [serverError, setServerError] = useState('')
  const [saving, setSaving] = useState(false)

  async function submit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    const next: Record<string, string> = {}
    const floorValue = Number(floor)
    const area = Number(areaM2)
    if (!code.trim()) next.code = 'Nhập mã căn hộ.'
    if (!building.trim()) next.building = 'Nhập tòa.'
    if (floor.trim() === '') next.floor = 'Nhập số tầng.'
    else if (!Number.isInteger(floorValue) || floorValue < 0) next.floor = 'Tầng phải là số nguyên không âm.'
    if (areaM2.trim() === '' || !(area > 0)) next.areaM2 = 'Diện tích phải lớn hơn 0.'
    setErrors(next)
    setServerError('')
    if (Object.keys(next).length > 0) return

    const payload: ApartmentInput = {
      code: code.trim(), building: building.trim(), floor: floorValue, areaM2: area,
      status: initial?.status ?? 'ACTIVE',
    }
    setSaving(true)
    try {
      if (initial) await api.updateApartment(initial.id, payload)
      else await api.createApartment(payload)
      props.onSaved()
    } catch (reason) {
      setServerError(errorMessage(reason, 'Chưa lưu được căn hộ. Vui lòng thử lại.'))
    } finally {
      setSaving(false)
    }
  }

  return (
    <form className="mgmt-form" noValidate onSubmit={submit}>
      <h2>{initial ? `Sửa căn hộ ${initial.code}` : 'Thêm căn hộ'}</h2>
      <div className="mgmt-form-grid">
        <Field error={errors.code} label="Mã căn hộ">
          <input onChange={(e) => setCode(e.target.value)} value={code} />
        </Field>
        <Field error={errors.building} label="Tòa">
          <input onChange={(e) => setBuilding(e.target.value)} value={building} />
        </Field>
        <Field error={errors.floor} label="Tầng">
          <input inputMode="numeric" onChange={(e) => setFloor(e.target.value)} value={floor} />
        </Field>
        <Field error={errors.areaM2} label="Diện tích (m²)">
          <input inputMode="decimal" onChange={(e) => setAreaM2(e.target.value)} value={areaM2} />
        </Field>
      </div>
      {serverError && <p className="error-message" role="alert">{serverError}</p>}
      <div className="mgmt-actions">
        <button className="button" disabled={saving} type="submit">{saving ? 'Đang lưu…' : 'Lưu căn hộ'}</button>
        <button className="button button-secondary" onClick={props.onCancel} type="button">Hủy</button>
      </div>
    </form>
  )
}

// Chủ sở hữu tách biệt với thành viên hộ cư trú. Mỗi căn hộ có tối đa một chủ sở hữu hiện hành,
// vì vậy muốn đổi chủ phải kết thúc sở hữu hiện tại rồi mới thêm người mới.
function OwnerPanel(props: { apartment: Apartment; persons: Person[]; onClose: () => void; onChanged: () => void }) {
  const canEdit = useCanEdit()
  const owners = useLoad(() => api.listOwners(props.apartment.id), [props.apartment.id])
  const current = owners.data?.find((o) => o.activeTo === null) ?? null
  const [personId, setPersonId] = useState('')
  const [activeFrom, setActiveFrom] = useState(today())
  const [endDate, setEndDate] = useState(today())
  const [errors, setErrors] = useState<Record<string, string>>({})
  const [serverError, setServerError] = useState('')
  const [saving, setSaving] = useState(false)
  const nameOf = (id: number) => props.persons.find((p) => p.id === id)?.displayName ?? `#${id}`

  async function addOwner(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    const next: Record<string, string> = {}
    if (!personId) next.personId = 'Chọn người sở hữu.'
    if (!activeFrom) next.activeFrom = 'Chọn ngày bắt đầu sở hữu.'
    setErrors(next)
    setServerError('')
    if (Object.keys(next).length > 0) return
    setSaving(true)
    try {
      await api.addOwner({ apartmentId: props.apartment.id, personId: Number(personId), activeFrom })
      setPersonId('')
      owners.reload()
      props.onChanged()
    } catch (reason) {
      setServerError(errorMessage(reason, 'Chưa thêm được chủ sở hữu.'))
    } finally {
      setSaving(false)
    }
  }

  async function endOwner(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    if (!current) return
    const next: Record<string, string> = {}
    if (!endDate) next.endDate = 'Chọn ngày kết thúc.'
    else if (endDate < current.activeFrom) next.endDate = `Ngày không được trước ngày bắt đầu sở hữu (${current.activeFrom}).`
    setErrors(next)
    setServerError('')
    if (Object.keys(next).length > 0) return
    setSaving(true)
    try {
      await api.endOwner(props.apartment.id, current.personId, current.activeFrom, endDate)
      owners.reload()
      props.onChanged()
    } catch (reason) {
      setServerError(errorMessage(reason, 'Chưa kết thúc được quyền sở hữu.'))
    } finally {
      setSaving(false)
    }
  }

  return (
    <section className="mgmt-card">
      <h2>Chủ sở hữu căn hộ {props.apartment.code}</h2>
      <StateBlock
        empty={(owners.data?.length ?? 0) === 0}
        emptyText="Căn hộ này chưa có chủ sở hữu."
        error={owners.error}
        loading={owners.loading}
      >
        <div className="table-wrap">
          <table className="mgmt-table">
            <thead><tr><th>Họ tên</th><th>Từ ngày</th><th>Đến ngày</th></tr></thead>
            <tbody>
              {owners.data?.map((o) => (
                <tr key={`${o.personId}-${o.activeFrom}`}>
                  <td>{nameOf(o.personId)}</td>
                  <td>{o.activeFrom}</td>
                  <td>{o.activeTo ?? 'Hiện tại'}</td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </StateBlock>

      {canEdit && !owners.loading && !owners.error && (
        current ? (
          <form className="mgmt-form" noValidate onSubmit={endOwner}>
            <p className="mgmt-hint">Chủ sở hữu hiện tại: {nameOf(current.personId)}. Kết thúc sở hữu trước khi đổi sang người khác.</p>
            <div className="mgmt-form-grid">
              <Field error={errors.endDate} label="Ngày kết thúc sở hữu">
                <input onChange={(e) => setEndDate(e.target.value)} type="date" value={endDate} />
              </Field>
            </div>
            {serverError && <p className="error-message" role="alert">{serverError}</p>}
            <div className="mgmt-actions">
              <button className="button" disabled={saving} type="submit">{saving ? 'Đang lưu…' : 'Kết thúc sở hữu'}</button>
            </div>
          </form>
        ) : (
          <form className="mgmt-form" noValidate onSubmit={addOwner}>
            <h2>Thêm chủ sở hữu</h2>
            <div className="mgmt-form-grid">
              <Field error={errors.personId} label="Người sở hữu">
                <select onChange={(e) => setPersonId(e.target.value)} value={personId}>
                  <option value="">Chọn nhân khẩu</option>
                  {props.persons.filter((p) => p.status === 'ACTIVE').map((p) => (
                    <option key={p.id} value={p.id}>{p.displayName}</option>
                  ))}
                </select>
              </Field>
              <Field error={errors.activeFrom} label="Sở hữu từ ngày">
                <input onChange={(e) => setActiveFrom(e.target.value)} type="date" value={activeFrom} />
              </Field>
            </div>
            {serverError && <p className="error-message" role="alert">{serverError}</p>}
            <div className="mgmt-actions">
              <button className="button" disabled={saving} type="submit">{saving ? 'Đang lưu…' : 'Thêm chủ sở hữu'}</button>
            </div>
          </form>
        )
      )}
      <div className="mgmt-actions">
        <button className="button button-secondary" onClick={props.onClose} type="button">Đóng</button>
      </div>
    </section>
  )
}