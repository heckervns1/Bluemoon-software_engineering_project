import { useState } from 'react'
import type { FormEvent } from 'react'
import type { Apartment, FeeType, MeterReading, MeterReadingInput } from '../api'
import { api } from './client'
import { Field, StateBlock, errorMessage, today, useCanEdit, useLoad } from './ui'

// /fee-types trả về mọi loại khoản thu; chỉ điện và nước có chỉ số để nhập
const METER_FEE_CODES = ['ELECTRICITY', 'WATER']

export default function MeterReadingsView() {
  const canEdit = useCanEdit()
  const feeTypes = useLoad(() => api.listFeeTypes(), [])
  const periods = useLoad(() => api.listPeriods(), [])
  const apartments = useLoad(() => api.listApartments(), [])
  const readings = useLoad(() => api.listMeterReadings(), [])
  const [pickedPeriod, setPickedPeriod] = useState<number | null>(null)
  const [pickedFee, setPickedFee] = useState<number | null>(null)
  const [editing, setEditing] = useState<MeterReading | 'new' | null>(null)

  const loading = feeTypes.loading || periods.loading || apartments.loading || readings.loading
  const error = feeTypes.error || periods.error || apartments.error || readings.error

  const meterFeeTypes = (feeTypes.data ?? []).filter((f) => METER_FEE_CODES.includes(f.code))

  // Mặc định: kỳ cuối danh sách và loại phí đầu tiên
  const periodId = pickedPeriod ?? periods.data?.[periods.data.length - 1]?.id ?? null
  const feeType = meterFeeTypes.find((f) => f.id === (pickedFee ?? meterFeeTypes[0]?.id)) ?? null
  const rows = (readings.data ?? []).filter((r) => r.periodId === periodId && r.feeTypeId === feeType?.id)
  const codeOf = (id: number) => apartments.data?.find((a) => a.id === id)?.code ?? `#${id}`

  return (
    <section>
      <StateBlock empty={!feeType || periodId === null} emptyText="Chưa có loại phí hoặc kỳ thu nào để nhập chỉ số." error={error} loading={loading}>
        <div className="mgmt-toolbar">
          <Field label="Kỳ thu">
            <select onChange={(e) => { setPickedPeriod(Number(e.target.value)); setEditing(null) }} value={periodId ?? ''}>
              {periods.data?.map((p) => <option key={p.id} value={p.id}>{p.label}</option>)}
            </select>
          </Field>
          <Field label="Loại chỉ số">
            <select onChange={(e) => { setPickedFee(Number(e.target.value)); setEditing(null) }} value={feeType?.id ?? ''}>
              {meterFeeTypes.map((f) => <option key={f.id} value={f.id}>{f.name} ({f.unit})</option>)}
            </select>
          </Field>
          {canEdit && <button className="button" onClick={() => setEditing('new')} type="button">Nhập chỉ số</button>}
        </div>

        {editing && canEdit && feeType && periodId !== null && (
          <ReadingForm
            all={readings.data ?? []}
            apartments={(apartments.data ?? []).filter((a) => a.status === 'ACTIVE')}
            feeType={feeType}
            initial={editing === 'new' ? null : editing}
            key={editing === 'new' ? 'new' : editing.id}
            onCancel={() => setEditing(null)}
            onSaved={() => { setEditing(null); readings.reload() }}
            periodId={periodId}
          />
        )}

        {rows.length === 0 ? (
          <div className="mgmt-note">Chưa có chỉ số nào trong kỳ này. Chọn “Nhập chỉ số” để thêm.</div>
        ) : (
          <div className="table-wrap">
            <table className="mgmt-table">
              <thead>
                <tr><th>Căn hộ</th><th>Chỉ số cũ</th><th>Chỉ số mới</th><th>Tiêu thụ ({feeType?.unit})</th><th>Ngày ghi</th><th /></tr>
              </thead>
              <tbody>
                {rows.map((r) => (
                  <tr key={r.id}>
                    <td>{codeOf(r.apartmentId)}</td>
                    <td>{r.previousValue}</td>
                    <td>{r.currentValue}</td>
                    <td>{r.usage}</td>
                    <td>{r.readAt}</td>
                    <td className="mgmt-actions">
                      {canEdit && (
                        <button className="button button-secondary" onClick={() => setEditing(r)} type="button">Sửa</button>
                      )}
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </StateBlock>
    </section>
  )
}

function ReadingForm(props: {
  initial: MeterReading | null; all: MeterReading[]; apartments: Apartment[]
  feeType: FeeType; periodId: number; onCancel: () => void; onSaved: () => void
}) {
  const { initial, feeType, periodId } = props
  const [apartmentId, setApartmentId] = useState(initial ? String(initial.apartmentId) : '')
  const [previous, setPrevious] = useState(initial ? String(initial.previousValue) : '')
  const [current, setCurrent] = useState(initial ? String(initial.currentValue) : '')
  const [readAt, setReadAt] = useState(initial?.readAt ?? today())
  const [errors, setErrors] = useState<Record<string, string>>({})
  const [serverError, setServerError] = useState('')
  const [saving, setSaving] = useState(false)

  // Gợi ý chỉ số cũ = chỉ số mới của kỳ liền trước (giả định mã kỳ tăng theo thời gian)
  function pickApartment(value: string) {
    setApartmentId(value)
    if (initial || !value) return
    const earlier = props.all
      .filter((r) => r.apartmentId === Number(value) && r.feeTypeId === feeType.id && r.periodId < periodId)
      .sort((a, b) => b.periodId - a.periodId)[0]
    setPrevious(String(earlier ? earlier.currentValue : 0))
  }

  const prevNum = Number(previous)
  const currNum = Number(current)
  const usage = previous.trim() !== '' && current.trim() !== '' && currNum >= prevNum ? currNum - prevNum : null

  async function submit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    const next: Record<string, string> = {}
    if (!apartmentId) next.apartmentId = 'Chọn căn hộ.'
    if (previous.trim() === '' || Number.isNaN(prevNum) || prevNum < 0) next.previous = 'Chỉ số cũ phải là số không âm.'
    if (current.trim() === '' || Number.isNaN(currNum)) next.current = 'Nhập chỉ số mới.'
    else if (!next.previous && currNum < prevNum) next.current = 'Chỉ số mới phải lớn hơn hoặc bằng chỉ số cũ.'
    if (!readAt) next.readAt = 'Chọn ngày ghi chỉ số.'
    if (!initial && apartmentId && props.all.some((r) => r.apartmentId === Number(apartmentId) && r.feeTypeId === feeType.id && r.periodId === periodId)) {
      next.apartmentId = 'Căn hộ này đã có chỉ số trong kỳ. Hãy dùng “Sửa” ở bảng.'
    }
    setErrors(next)
    setServerError('')
    if (Object.keys(next).length > 0) return

    const payload: MeterReadingInput = {
      apartmentId: Number(apartmentId), feeTypeId: feeType.id, periodId,
      previousValue: prevNum, currentValue: currNum, readAt,
    }
    setSaving(true)
    try {
      if (initial) await api.updateMeterReading(initial.id, payload)
      else await api.createMeterReading(payload)
      props.onSaved()
    } catch (reason) {
      setServerError(errorMessage(reason, 'Chưa lưu được chỉ số.'))
    } finally {
      setSaving(false)
    }
  }

  return (
    <form className="mgmt-form" noValidate onSubmit={submit}>
      <h2>{initial ? 'Sửa chỉ số' : `Nhập chỉ số ${feeType.name.toLowerCase()}`}</h2>
      <div className="mgmt-form-grid">
        <Field error={errors.apartmentId} label="Căn hộ">
          <select disabled={!!initial} onChange={(e) => pickApartment(e.target.value)} value={apartmentId}>
            <option value="">Chọn căn hộ</option>
            {props.apartments.map((a) => <option key={a.id} value={a.id}>{a.code}</option>)}
          </select>
        </Field>
        <Field error={errors.previous} label={`Chỉ số cũ (${feeType.unit})`}>
          <input inputMode="decimal" onChange={(e) => setPrevious(e.target.value)} value={previous} />
        </Field>
        <Field error={errors.current} label={`Chỉ số mới (${feeType.unit})`}>
          <input inputMode="decimal" onChange={(e) => setCurrent(e.target.value)} value={current} />
        </Field>
        <Field error={errors.readAt} label="Ngày ghi">
          <input onChange={(e) => setReadAt(e.target.value)} type="date" value={readAt} />
        </Field>
      </div>
      {usage !== null && <p className="mgmt-hint">Tiêu thụ: {usage} {feeType.unit}</p>}
      {serverError && <p className="error-message" role="alert">{serverError}</p>}
      <div className="mgmt-actions">
        <button className="button" disabled={saving} type="submit">{saving ? 'Đang lưu…' : 'Lưu chỉ số'}</button>
        <button className="button button-secondary" onClick={props.onCancel} type="button">Hủy</button>
      </div>
    </form>
  )
}