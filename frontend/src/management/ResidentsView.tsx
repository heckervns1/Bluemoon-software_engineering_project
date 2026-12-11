import { useState } from 'react'
import type { FormEvent } from 'react'
import type { Household, HouseholdResident, Person } from '../api'
import { api } from './client'
import { Field, StateBlock, StatusBadge, errorMessage, today, useDebounced, useLoad } from './ui'

export default function ResidentsView() {
  // version đổi mỗi khi nhân khẩu thay đổi để bảng cư dân theo căn hộ tải lại danh sách người
  const [version, setVersion] = useState(0)
  return (
    <div className="mgmt-stack">
      <HouseholdPanel key={version} />
      <PersonsPanel onChanged={() => setVersion((v) => v + 1)} />
    </div>
  )
}

function HouseholdPanel() {
  const apartments = useLoad(() => api.listApartments(), [])
  const persons = useLoad(() => api.listPersons(''), [])
  const [apartmentId, setApartmentId] = useState<number | null>(null)
  const households = useLoad(
    () => (apartmentId === null ? Promise.resolve([] as Household[]) : api.listHouseholds(apartmentId)),
    [apartmentId],
  )
  const household = households.data?.find((h) => h.status === 'ACTIVE') ?? null
  const residents = useLoad(
    () => (household ? api.listResidents(household.id) : Promise.resolve([] as HouseholdResident[])),
    [household?.id],
  )
  const apartment = apartments.data?.find((a) => a.id === apartmentId) ?? null
  const nameOf = (personId: number) => persons.data?.find((p) => p.id === personId)?.displayName ?? `#${personId}`

  return (
    <section className="mgmt-card">
      <h2>Cư dân theo căn hộ</h2>
      <StateBlock empty={false} emptyText="" error={apartments.error || persons.error} loading={apartments.loading || persons.loading}>
        <Field label="Căn hộ">
          <select
            onChange={(e) => setApartmentId(e.target.value ? Number(e.target.value) : null)}
            value={apartmentId ?? ''}
          >
            <option value="">Chọn căn hộ</option>
            {apartments.data?.filter((a) => a.status === 'ACTIVE').map((a) => (
              <option key={a.id} value={a.id}>{a.code}</option>
            ))}
          </select>
        </Field>

        {apartment && (
          <StateBlock empty={false} emptyText="" error={households.error} loading={households.loading}>
            {!household ? (
              <HouseholdForm apartmentCode={apartment.code} apartmentId={apartment.id} onSaved={households.reload} />
            ) : (
              <>
                <p className="mgmt-hint">Hộ {household.householdCode}, hiệu lực từ {household.activeFrom}.</p>
                <StateBlock
                  empty={(residents.data?.length ?? 0) === 0}
                  emptyText="Hộ này chưa có cư dân. Thêm cư dân ở form bên dưới."
                  error={residents.error}
                  loading={residents.loading}
                >
                  <div className="table-wrap">
                    <table className="mgmt-table">
                      <thead><tr><th>Họ tên</th><th>Quan hệ</th><th>Từ ngày</th><th>Đến ngày</th></tr></thead>
                      <tbody>
                        {residents.data?.map((r) => (
                          <tr key={`${r.personId}-${r.activeFrom}`}>
                            <td>{nameOf(r.personId)}</td>
                            <td>{r.relationship}</td>
                            <td>{r.activeFrom}</td>
                            <td>{r.activeTo ?? '—'}</td>
                          </tr>
                        ))}
                      </tbody>
                    </table>
                  </div>
                </StateBlock>
                <ResidentForm
                  household={household}
                  onSaved={residents.reload}
                  persons={(persons.data ?? []).filter((p) => p.status === 'ACTIVE')}
                />
              </>
            )}
          </StateBlock>
        )}
      </StateBlock>
    </section>
  )
}

function HouseholdForm(props: { apartmentId: number; apartmentCode: string; onSaved: () => void }) {
  const [householdCode, setHouseholdCode] = useState(`HH-${props.apartmentCode}`)
  const [activeFrom, setActiveFrom] = useState(today())
  const [errors, setErrors] = useState<Record<string, string>>({})
  const [serverError, setServerError] = useState('')
  const [saving, setSaving] = useState(false)

  async function submit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    const next: Record<string, string> = {}
    if (!householdCode.trim()) next.householdCode = 'Nhập mã hộ.'
    if (!activeFrom) next.activeFrom = 'Chọn ngày bắt đầu.'
    setErrors(next)
    setServerError('')
    if (Object.keys(next).length > 0) return
    setSaving(true)
    try {
      await api.createHousehold({ apartmentId: props.apartmentId, householdCode: householdCode.trim(), activeFrom })
      props.onSaved()
    } catch (reason) {
      setServerError(errorMessage(reason, 'Chưa tạo được hộ.'))
    } finally {
      setSaving(false)
    }
  }

  return (
    <form className="mgmt-form" noValidate onSubmit={submit}>
      <p className="mgmt-hint">Căn hộ {props.apartmentCode} chưa có hộ đang hoạt động. Tạo hộ để thêm cư dân.</p>
      <div className="mgmt-form-grid">
        <Field error={errors.householdCode} label="Mã hộ">
          <input onChange={(e) => setHouseholdCode(e.target.value)} value={householdCode} />
        </Field>
        <Field error={errors.activeFrom} label="Hiệu lực từ ngày">
          <input onChange={(e) => setActiveFrom(e.target.value)} type="date" value={activeFrom} />
        </Field>
      </div>
      {serverError && <p className="error-message" role="alert">{serverError}</p>}
      <div className="mgmt-actions">
        <button className="button" disabled={saving} type="submit">{saving ? 'Đang tạo…' : 'Tạo hộ'}</button>
      </div>
    </form>
  )
}

function ResidentForm(props: { household: Household; persons: Person[]; onSaved: () => void }) {
  const [personId, setPersonId] = useState('')
  const [relationship, setRelationship] = useState('')
  const [activeFrom, setActiveFrom] = useState(today())
  const [errors, setErrors] = useState<Record<string, string>>({})
  const [serverError, setServerError] = useState('')
  const [saving, setSaving] = useState(false)

  async function submit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    const next: Record<string, string> = {}
    if (!personId) next.personId = 'Chọn nhân khẩu.'
    if (!relationship.trim()) next.relationship = 'Nhập quan hệ với chủ hộ.'
    if (!activeFrom) next.activeFrom = 'Chọn ngày bắt đầu cư trú.'
    setErrors(next)
    setServerError('')
    if (Object.keys(next).length > 0) return
    setSaving(true)
    try {
      await api.addResident({
        householdId: props.household.id, personId: Number(personId),
        relationship: relationship.trim(), activeFrom,
      })
      setPersonId('')
      setRelationship('')
      props.onSaved()
    } catch (reason) {
      setServerError(errorMessage(reason, 'Chưa thêm được cư dân.'))
    } finally {
      setSaving(false)
    }
  }

  return (
    <form className="mgmt-form" noValidate onSubmit={submit}>
      <h2>Thêm cư dân vào hộ</h2>
      <div className="mgmt-form-grid">
        <Field error={errors.personId} label="Nhân khẩu">
          <select onChange={(e) => setPersonId(e.target.value)} value={personId}>
            <option value="">Chọn nhân khẩu</option>
            {props.persons.map((p) => <option key={p.id} value={p.id}>{p.displayName}</option>)}
          </select>
        </Field>
        <Field error={errors.relationship} label="Quan hệ với chủ hộ">
          <input onChange={(e) => setRelationship(e.target.value)} value={relationship} />
        </Field>
        <Field error={errors.activeFrom} label="Cư trú từ ngày">
          <input onChange={(e) => setActiveFrom(e.target.value)} type="date" value={activeFrom} />
        </Field>
      </div>
      {serverError && <p className="error-message" role="alert">{serverError}</p>}
      <div className="mgmt-actions">
        <button className="button" disabled={saving} type="submit">{saving ? 'Đang thêm…' : 'Thêm cư dân'}</button>
      </div>
    </form>
  )
}

function PersonsPanel({ onChanged }: { onChanged: () => void }) {
  const [q, setQ] = useState('')
  const debounced = useDebounced(q)
  const { data, loading, error, reload } = useLoad(() => api.listPersons(debounced.trim()), [debounced])
  const [name, setName] = useState('')
  const [nameError, setNameError] = useState('')
  const [serverError, setServerError] = useState('')

  async function add(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    setServerError('')
    if (!name.trim()) { setNameError('Nhập họ tên.'); return }
    setNameError('')
    try {
      await api.createPerson(name.trim())
      setName('')
      reload()
      onChanged()
    } catch (reason) {
      setServerError(errorMessage(reason, 'Chưa thêm được nhân khẩu.'))
    }
  }

  async function deactivate(person: Person) {
    if (!window.confirm(`Ngừng hoạt động ${person.displayName}?`)) return
    setServerError('')
    try {
      await api.deactivatePerson(person.id)
      reload()
      onChanged()
    } catch (reason) {
      setServerError(errorMessage(reason))
    }
  }

  return (
    <section className="mgmt-card">
      <h2>Danh sách nhân khẩu</h2>
      <form className="mgmt-toolbar" noValidate onSubmit={add}>
        <Field error={nameError} label="Họ tên nhân khẩu mới">
          <input onChange={(e) => setName(e.target.value)} value={name} />
        </Field>
        <button className="button" type="submit">Thêm nhân khẩu</button>
      </form>
      <div className="mgmt-toolbar">
        <input aria-label="Tìm nhân khẩu" onChange={(e) => setQ(e.target.value)} placeholder="Tìm theo họ tên" type="search" value={q} />
      </div>
      {serverError && <p className="error-message" role="alert">{serverError}</p>}
      <StateBlock
        empty={(data?.length ?? 0) === 0}
        emptyText={debounced ? 'Không có nhân khẩu nào khớp từ khóa.' : 'Chưa có nhân khẩu nào.'}
        error={error}
        loading={loading}
      >
        <div className="table-wrap">
          <table className="mgmt-table">
            <thead><tr><th>Họ tên</th><th>Trạng thái</th><th /></tr></thead>
            <tbody>
              {data?.map((p) => (
                <tr key={p.id}>
                  <td>{p.displayName}</td>
                  <td><StatusBadge status={p.status} /></td>
                  <td className="mgmt-actions">
                    {p.status === 'ACTIVE' && (
                      <button className="button button-secondary" onClick={() => deactivate(p)} type="button">Ngừng</button>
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