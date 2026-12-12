import { useState } from 'react'
import type { FormEvent } from 'react'
import type { Apartment, ApartmentInput } from '../api'
import { api } from './client'
import { Field, StateBlock, StatusBadge, errorMessage, useCanEdit, useLoad } from './ui'

export default function ApartmentsView() {
  const { data, loading, error, reload } = useLoad(() => api.listApartments(), [])
  const canEdit = useCanEdit()
  const [q, setQ] = useState('')
  const [editing, setEditing] = useState<Apartment | 'new' | null>(null)
  const [actionError, setActionError] = useState('')

  // API căn hộ không có tham số tìm kiếm nên lọc ở phía giao diện
  const keyword = q.trim().toLowerCase()
  const items = (data ?? []).filter((a) => `${a.code} ${a.building}`.toLowerCase().includes(keyword))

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
      {actionError && <p className="error-message" role="alert">{actionError}</p>}

      <StateBlock
        empty={items.length === 0}
        emptyText={data?.length ? 'Không có căn hộ nào khớp từ khóa.' : 'Chưa có căn hộ nào. Chọn “Thêm căn hộ” để bắt đầu.'}
        error={error}
        loading={loading}
      >
        <div className="table-wrap">
          <table className="mgmt-table">
            <thead>
              <tr><th>Mã căn hộ</th><th>Tòa</th><th>Tầng</th><th>Diện tích (m²)</th><th>Trạng thái</th><th /></tr>
            </thead>
            <tbody>
              {items.map((a) => (
                <tr key={a.id}>
                  <td>{a.code}</td>
                  <td>{a.building || '—'}</td>
                  <td>{a.floor}</td>
                  <td>{a.areaM2}</td>
                  <td><StatusBadge status={a.status} /></td>
                  <td className="mgmt-actions">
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
  const [floor, setFloor] = useState(initial ? String(initial.floor) : '')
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
    if (floor.trim() === '' || !Number.isInteger(floorValue) || floorValue < 0) next.floor = 'Tầng phải là số nguyên không âm.'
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
        <Field label="Tòa">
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