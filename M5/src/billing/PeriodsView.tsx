import { useState } from 'react'
import type { FormEvent } from 'react'
import { Field, StateBlock, errorMessage, today, useLoad } from '../management/ui'
import { billingApi } from './billingApi'
import type { BillingPeriodDto, FeeRateDto, FeeTypeDto, GenerateResult } from './billingApi'
import {
  ChargeStatusBadge, PeriodStatusBadge, formatDate, useHouseholdNames, vnd,
} from './shared'

// Màn hình khoản thu & kỳ thu (Wireframe §5): tạo kỳ, cấu hình đơn giá, lập khoản phải thu.
// Lập khoản phải thu và đóng kỳ: chỉ ADMIN (quyết định của nhóm).
type SubView = 'periods' | 'rates' | 'notes'
const SUB_VIEWS: { id: SubView; label: string }[] = [
  { id: 'periods', label: 'Kỳ thu' },
  { id: 'rates', label: 'Cấu hình đơn giá' },
  { id: 'notes', label: 'ⓘ Lưu ý về kỳ thu' },
]

export default function PeriodsView(props: { isAdmin: boolean }) {
  const feeTypes = useLoad(() => billingApi.listFeeTypes(), [])
  const periods = useLoad(() => billingApi.listPeriods(), [])
  const rates = useLoad(() => billingApi.listFeeRates(), [])
  const [view, setView] = useState<SubView>('periods')
  const [showPeriodForm, setShowPeriodForm] = useState(false)
  const [showRateForm, setShowRateForm] = useState(false)
  const [generating, setGenerating] = useState<BillingPeriodDto | null>(null)
  const [viewing, setViewing] = useState<number | null>(null)
  const [tick, setTick] = useState(0)
  // Đếm số khoản phải thu của từng kỳ: kỳ đã lập (>= 1 khoản) thì ẩn nút "Lập khoản phải thu"
  const allCharges = useLoad(() => billingApi.listCharges(), [tick])
  const chargeCount = new Map<number, number>()
  for (const c of allCharges.data ?? []) chargeCount.set(c.periodId, (chargeCount.get(c.periodId) ?? 0) + 1)
  const [closeError, setCloseError] = useState('')

  async function closePeriod(p: BillingPeriodDto) {
    if (!window.confirm(`Đóng kỳ “${p.name}”? Sau khi đóng sẽ không lập thêm khoản phải thu và không sửa chỉ số của kỳ này. Thao tác không hoàn tác được.`)) return
    setCloseError('')
    try {
      await billingApi.closePeriod(p.id)
      if (generating?.id === p.id) setGenerating(null)
      periods.reload()
    } catch (reason) {
      setCloseError(errorMessage(reason))
    }
  }

  return (
    <section className="mgmt-stack">
      {/* Mục con: Kỳ thu | Cấu hình đơn giá | Lưu ý — mỗi mục chỉ hiện nội dung của mục đó */}
      <div className="bill-subtabs" role="tablist" aria-label="Chọn mục">
        {SUB_VIEWS.map((v) => (
          <button
            aria-selected={view === v.id}
            className={view === v.id ? 'bill-subtab bill-subtab-active' : 'bill-subtab'}
            key={v.id}
            onClick={() => setView(v.id)}
            role="tab"
            type="button"
          >
            {v.label}
          </button>
        ))}
      </div>

      {view === 'notes' && <PeriodNotes />}

      {view === 'rates' && (
        <>
          {(
            <div className="mgmt-toolbar">
              <button className="button" onClick={() => setShowRateForm(!showRateForm)} type="button">
                {showRateForm ? 'Ẩn form thêm đơn giá' : 'Thêm đơn giá'}
              </button>
            </div>
          )}
          {showRateForm && (
            <FeeRateForm
              chargeCount={chargeCount}
              feeTypes={feeTypes.data ?? []}
              onDone={() => setShowRateForm(false)}
              onSaved={rates.reload}
              periods={periods.data ?? []}
              rates={rates.data ?? []}
            />
          )}
          <RatesTable
            error={rates.error}
            feeTypes={feeTypes.data ?? []}
            loading={rates.loading}
            rates={rates.data ?? []}
            reload={rates.reload}
          />
        </>
      )}

      {view === 'periods' && (
        <>
          <div>
            <div className="mgmt-toolbar">
              <button className="button" onClick={() => setShowPeriodForm(!showPeriodForm)} type="button">
                {showPeriodForm ? 'Ẩn form tạo kỳ' : 'Tạo kỳ thu'}
              </button>
            </div>
            {!props.isAdmin && (
              <p className="mgmt-hint bill-role-note">Tài khoản kế toán xem được kỳ thu và khoản phải thu; chỉ quản trị viên được lập khoản phải thu và đóng kỳ.</p>
            )}
            {closeError && <p className="error-message" role="alert">{closeError}</p>}
            {showPeriodForm && (
              <PeriodForm
                feeTypes={feeTypes.data ?? []}
                onCancel={() => setShowPeriodForm(false)}
                onSaved={() => { setShowPeriodForm(false); periods.reload() }}
              />
            )}
        <StateBlock
          empty={(periods.data ?? []).length === 0}
          emptyText="Chưa có kỳ thu nào. Chọn “Tạo kỳ thu” để bắt đầu."
          error={periods.error || feeTypes.error}
          loading={periods.loading}
        >
          <div className="table-wrap">
            <table className="mgmt-table">
              <thead>
                <tr><th>Tên kỳ/đợt</th><th>Loại thu</th><th>Thời gian</th><th>Trạng thái</th><th>Khoản phải thu</th><th /></tr>
              </thead>
              <tbody>
                {(periods.data ?? []).map((p) => {
                  const count = chargeCount.get(p.id) ?? 0
                  const generated = count > 0
                  return (
                  <tr key={p.id}>
                    <td>{p.name}</td>
                    <td>{p.feeTypeName}</td>
                    <td>{formatDate(p.startsOn)} – {formatDate(p.endsOn)}</td>
                    <td><PeriodStatusBadge status={p.status} /></td>
                    <td>
                      {allCharges.loading
                        ? '…'
                        : generated
                          ? <span className="mgmt-badge">Đã lập · {count} khoản</span>
                          : <span className="mgmt-badge bill-badge-due">Chưa lập</span>}
                      {!generated && p.status !== 'CLOSED' && !rates.loading && (() => {
                        const lack = missingRatesForPeriod(p, feeTypes.data ?? [], rates.data ?? [])
                        return lack.length > 0
                          ? <span className="mgmt-badge bill-badge-error" title={`Không có đơn giá hiệu lực tại ngày bắt đầu kỳ ${formatDate(p.startsOn)}. Xem mục “Cấu hình đơn giá”.`}>Thiếu đơn giá{lack[0] === '' ? '' : `: ${lack.join(', ')}`}</span>
                          : null
                      })()}
                    </td>
                    <td className="mgmt-actions">
                      {/* Chưa lập thì danh sách trống: chỉ hiện nút Xem khi kỳ đã có khoản phải thu */}
                      {generated && (
                        <button className="button button-secondary" onClick={() => setViewing(p.id)} type="button">Xem khoản thu</button>
                      )}
                      {props.isAdmin && p.status !== 'CLOSED' && (
                        <>
                          {/* Mỗi kỳ chỉ lập một lần: đã có khoản phải thu thì chỉ còn Xem và Đóng kỳ */}
                          {!generated && !allCharges.loading && (
                            <button className="button" onClick={() => { setGenerating(p); setViewing(null) }} type="button">Lập khoản phải thu</button>
                          )}
                          <button className="button button-secondary" onClick={() => closePeriod(p)} type="button">Đóng kỳ</button>
                        </>
                      )}
                    </td>
                  </tr>
                  )
                })}
              </tbody>
            </table>
          </div>
        </StateBlock>
          </div>

      {generating && (
        <GeneratePanel
          feeType={feeTypes.data?.find((f) => f.code === generating.feeTypeCode) ?? null}
          key={generating.id}
          onClose={() => setGenerating(null)}
          onGenerated={(result) => { setTick((t) => t + 1); if (result.createdCount > 0) setViewing(result.periodId) }}
          period={generating}
        />
      )}

      {viewing !== null && (
        <ChargesOfPeriod
          key={`${viewing}-${tick}`}
          period={(periods.data ?? []).find((p) => p.id === viewing) ?? null}
        />
      )}
        </>
      )}
    </section>
  )
}

function PeriodForm(props: { feeTypes: FeeTypeDto[]; onCancel: () => void; onSaved: () => void }) {
  const [name, setName] = useState('')
  const [feeTypeCode, setFeeTypeCode] = useState(props.feeTypes[0]?.code ?? '')
  const [startsOn, setStartsOn] = useState(today())
  const [endsOn, setEndsOn] = useState(today())
  const [error, setError] = useState('')
  const [saving, setSaving] = useState(false)

  async function submit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    setError('')
    if (!name.trim()) { setError('Tên kỳ thu không được để trống.'); return }
    if (endsOn < startsOn) { setError('Ngày kết thúc không được trước ngày bắt đầu.'); return }
    setSaving(true)
    try {
      await billingApi.createPeriod({ name: name.trim(), feeTypeCode, startsOn, endsOn })
      props.onSaved()
    } catch (reason) {
      setError(errorMessage(reason))
    } finally {
      setSaving(false)
    }
  }

  return (
    <form className="mgmt-form" onSubmit={submit}>
      <h2>Tạo kỳ thu</h2>
      <div className="mgmt-form-grid">
        <Field label="Tên kỳ/đợt">
          <input onChange={(e) => setName(e.target.value)} placeholder="Ví dụ: Phí dịch vụ T12/2026" value={name} />
        </Field>
        <Field label="Loại khoản thu">
          <select onChange={(e) => setFeeTypeCode(e.target.value)} value={feeTypeCode}>
            {props.feeTypes.map((f) => <option key={f.code} value={f.code}>{f.name}</option>)}
          </select>
        </Field>
        <Field label="Từ ngày"><input onChange={(e) => setStartsOn(e.target.value)} type="date" value={startsOn} /></Field>
        <Field label="Đến ngày"><input onChange={(e) => setEndsOn(e.target.value)} type="date" value={endsOn} /></Field>
      </div>
      {error && <p className="error-message" role="alert">{error}</p>}
      <div className="mgmt-actions">
        <button className="button" disabled={saving} type="submit">{saving ? 'Đang lưu…' : 'Lưu kỳ thu'}</button>
        <button className="button button-secondary" onClick={props.onCancel} type="button">Hủy</button>
      </div>
    </form>
  )
}

// Đơn vị gợi ý theo loại phí (khớp dữ liệu mẫu của M3)
const DEFAULT_UNIT: Record<string, string> = {
  SANITATION: 'VND/người/năm',
  SERVICE: 'VND/m2/tháng',
  MANAGEMENT: 'VND/m2/tháng',
  PARKING: 'VND/xe/tháng',
  ELECTRICITY: 'VND/kWh',
  WATER: 'VND/m3',
}

function FeeRateForm(props: {
  feeTypes: FeeTypeDto[]
  periods: BillingPeriodDto[]
  rates: FeeRateDto[]
  chargeCount: Map<number, number>
  onDone: () => void
  onSaved: () => void
}) {
  const rated = props.feeTypes.filter((f) => f.calculationBasis !== 'VOLUNTARY')
  const [feeTypeCode, setFeeTypeCode] = useState(rated.find((f) => f.code === 'ELECTRICITY')?.code ?? rated[0]?.code ?? '')
  const [vehicleType, setVehicleType] = useState('MOTORBIKE')
  const [unit, setUnit] = useState(DEFAULT_UNIT[feeTypeCode] ?? '')
  const [amount, setAmount] = useState('')
  const [effectiveFrom, setEffectiveFrom] = useState(today())
  const [error, setError] = useState('')
  const [done, setDone] = useState('')
  const [saving, setSaving] = useState(false)
  const isParking = feeTypeCode === 'PARKING'
  // Kỳ chưa đóng, chưa lập, cùng loại phí, bắt đầu TRƯỚC ngày hiệu lực mới -> sẽ mất đơn giá khi lưu
  const affected = props.periods
    .filter((p) => p.feeTypeCode === feeTypeCode && p.status !== 'CLOSED' && !(props.chargeCount.get(p.id) ?? 0))
    .filter((p) => p.startsOn < effectiveFrom)
    .filter(() => props.rates.some((r) =>
      r.feeTypeCode === feeTypeCode && r.status === 'ACTIVE' && (!isParking || r.vehicleType === vehicleType)))
    .sort((a, b) => a.startsOn.localeCompare(b.startsOn))

  async function submit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    setError('')
    setDone('')
    const amountVnd = Number(amount)
    if (!Number.isInteger(amountVnd) || amountVnd < 0) { setError('Đơn giá phải là số nguyên không âm.'); return }
    if (!unit.trim()) { setError('Đơn vị không được để trống.'); return }
    setSaving(true)
    try {
      await billingApi.createFeeRate({
        feeTypeCode, unit: unit.trim(), amountVnd, effectiveFrom,
        ...(isParking ? { vehicleType } : {}),
      })
      setDone('Đã lưu đơn giá. Các khoản phải thu đã lập trước đó giữ nguyên số tiền cũ.')
      props.onSaved()
      setAmount('')
    } catch (reason) {
      setError(errorMessage(reason))
    } finally {
      setSaving(false)
    }
  }

  return (
    <form className="mgmt-form" onSubmit={submit}>
      <h2>Cấu hình đơn giá</h2>
      <p className="mgmt-hint">Điện và nước chưa có đơn giá mặc định: cần cấu hình trước khi lập khoản phải thu.</p>
      {affected.length > 0 && (
        <div className="bill-note bill-note-warn">
          <strong>Cẩn thận: ngày “Hiệu lực từ” muộn hơn ngày bắt đầu của kỳ chưa lập</strong>
          <p className="bill-note-text">
            Khi lưu, đơn giá đang dùng sẽ bị chuyển sang “Đã thay thế” ngay. Các kỳ dưới đây bắt đầu <b>trước</b> {formatDate(effectiveFrom)} nên sẽ
            <b> không lập được khoản phải thu</b> (lỗi “Chưa cấu hình đơn giá hiệu lực”):
          </p>
          <ul>{affected.map((p) => <li key={p.id}>{p.name} (bắt đầu {formatDate(p.startsOn)})</li>)}</ul>
          <p className="bill-note-text">Nên chọn “Hiệu lực từ” ≤ {formatDate(affected[0].startsOn)}, hoặc lập khoản phải thu cho các kỳ đó trước rồi mới đổi đơn giá.</p>
        </div>
      )}
      <div className="mgmt-form-grid">
        <Field label="Loại khoản thu">
          <select onChange={(e) => { setFeeTypeCode(e.target.value); setUnit(DEFAULT_UNIT[e.target.value] ?? '') }} value={feeTypeCode}>
            {rated.map((f) => <option key={f.code} value={f.code}>{f.name}</option>)}
          </select>
        </Field>
        {isParking && (
          <Field label="Loại xe">
            <select onChange={(e) => setVehicleType(e.target.value)} value={vehicleType}>
              <option value="MOTORBIKE">Xe máy</option>
              <option value="CAR">Ô tô</option>
            </select>
          </Field>
        )}
        <Field label="Đơn vị"><input onChange={(e) => setUnit(e.target.value)} value={unit} /></Field>
        <Field label="Đơn giá (VND)"><input inputMode="numeric" onChange={(e) => setAmount(e.target.value)} value={amount} /></Field>
        <Field label="Hiệu lực từ"><input onChange={(e) => setEffectiveFrom(e.target.value)} type="date" value={effectiveFrom} /></Field>
      </div>
      {error && <p className="error-message" role="alert">{error}</p>}
      {done && <p className="bill-success" role="status">{done}</p>}
      <div className="mgmt-actions">
        <button className="button" disabled={saving} type="submit">{saving ? 'Đang lưu…' : 'Lưu đơn giá'}</button>
        <button className="button button-secondary" onClick={props.onDone} type="button">Đóng</button>
      </div>
    </form>
  )
}

function GeneratePanel(props: {
  period: BillingPeriodDto; feeType: FeeTypeDto | null; onClose: () => void; onGenerated: (result: GenerateResult) => void
}) {
  const voluntary = props.feeType?.calculationBasis === 'VOLUNTARY'
  const households = useLoad(() => billingApi.listHouseholds(), [])
  const { nameOf } = useHouseholdNames()
  const [runDate, setRunDate] = useState(props.period.endsOn)
  const [amounts, setAmounts] = useState<Record<number, string>>({})
  const [result, setResult] = useState<GenerateResult | null>(null)
  const [error, setError] = useState('')
  const [running, setRunning] = useState(false)

  async function run() {
    setError('')
    const voluntaryAmountsByHousehold: Record<number, number> = {}
    if (voluntary) {
      for (const [id, value] of Object.entries(amounts)) {
        const n = Number(value)
        if (value.trim() && (!Number.isInteger(n) || n <= 0)) { setError('Số tiền đóng góp phải là số nguyên dương.'); return }
        if (n > 0) voluntaryAmountsByHousehold[Number(id)] = n
      }
      if (Object.keys(voluntaryAmountsByHousehold).length === 0) { setError('Nhập số tiền cho ít nhất một hộ.'); return }
    }
    if (!window.confirm(`Lập khoản phải thu cho kỳ “${props.period.name}”?\n\nMỗi kỳ chỉ lập được MỘT lần và không hoàn tác được. Hộ bị bỏ qua vì thiếu dữ liệu sẽ không lập bổ sung được trong kỳ này.`)) return
    setRunning(true)
    try {
      const generated = await billingApi.generateCharges(props.period.id, { runDate, ...(voluntary ? { voluntaryAmountsByHousehold } : {}) })
      setResult(generated)
      props.onGenerated(generated)
    } catch (reason) {
      setError(errorMessage(reason))
    } finally {
      setRunning(false)
    }
  }

  return (
    <div className="mgmt-card">
      <h2>Lập khoản phải thu · {props.period.name}</h2>
      {!result && (
        <>
          {props.feeType && <FeeTypeNote feeType={props.feeType} />}
          <div className="mgmt-form-grid">
            <Field label="Ngày chạy (ảnh hưởng phí vệ sinh: người mới đến tính từ ngày 28)">
              <input onChange={(e) => setRunDate(e.target.value)} type="date" value={runDate} />
            </Field>
          </div>
          {voluntary && (
            <StateBlock empty={(households.data ?? []).length === 0} emptyText="Chưa có hộ nào." error={households.error} loading={households.loading}>
              <p className="mgmt-hint">Đóng góp tự nguyện: nhập số tiền cho từng hộ, để trống nếu hộ không đóng góp.</p>
              <div className="table-wrap">
                <table className="mgmt-table">
                  <thead><tr><th>Hộ</th><th>Căn hộ</th><th>Số tiền (VND)</th></tr></thead>
                  <tbody>
                    {(households.data ?? []).filter((h) => h.status === 'ACTIVE').map((h) => (
                      <tr key={h.id}>
                        <td>{h.householdCode}</td>
                        <td>{nameOf(h.id).apartment}</td>
                        <td>
                          <input
                            aria-label={`Số tiền đóng góp của hộ ${h.householdCode}`}
                            inputMode="numeric"
                            onChange={(e) => setAmounts({ ...amounts, [h.id]: e.target.value })}
                            value={amounts[h.id] ?? ''}
                          />
                        </td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
            </StateBlock>
          )}
          <div className="bill-note bill-note-warn">
            <strong>Mỗi kỳ chỉ lập được một lần</strong>
            <ul>
              <li>Sau khi lập, số tiền của từng hộ được <b>chốt</b>; sửa dữ liệu hay đơn giá sau đó không làm thay đổi kỳ này.</li>
              <li>Hộ bị bỏ qua vì thiếu dữ liệu <b>không lập bổ sung được trong cùng kỳ</b>. Hãy kiểm tra đủ dữ liệu trước khi bấm.</li>
              {props.feeType && <li><b>Nếu cần thu bổ sung sau này:</b> {SUPPLEMENT_NOTES[props.feeType.calculationBasis]}</li>}
            </ul>
          </div>
          {error && <p className="error-message" role="alert">{error}</p>}
          <div className="mgmt-actions">
            <button className="button" disabled={running} onClick={run} type="button">{running ? 'Đang lập…' : 'Xác nhận lập khoản phải thu'}</button>
            <button className="button button-secondary" onClick={props.onClose} type="button">Hủy</button>
          </div>
        </>
      )}
      {result && (
        <>
          <p className="bill-success" role="status">
            Đã lập {result.createdCount} khoản phải thu, tổng {vnd(result.totalAmountDueVnd)}.
          </p>
          {result.skippedWarnings.length > 0 && (
            <div className="bill-warnings">
              <strong>Hộ/căn hộ được bỏ qua ({result.skippedWarnings.length}):</strong>
              <ul>{result.skippedWarnings.map((w) => <li key={w}>{w}</li>)}</ul>
            </div>
          )}
          {result.createdCount === 0 ? (
            <div className="bill-note">
              <strong>Chưa tạo được khoản nào</strong>
              <p className="bill-note-text">Kỳ này vẫn ở trạng thái “Chưa lập”. Bổ sung dữ liệu còn thiếu (xem danh sách trên) rồi bấm “Lập khoản phải thu” lại.</p>
            </div>
          ) : result.skippedWarnings.length > 0 && props.feeType ? (
            <div className="bill-note bill-note-warn">
              <strong>Muốn thu thêm các hộ bị bỏ qua?</strong>
              <p className="bill-note-text">Kỳ này đã lập nên không lập lại được. {SUPPLEMENT_NOTES[props.feeType.calculationBasis]}</p>
            </div>
          ) : null}
          <div className="mgmt-actions">
            <button className="button button-secondary" onClick={props.onClose} type="button">Đóng</button>
          </div>
        </>
      )}
    </div>
  )
}

function ChargesOfPeriod(props: { period: BillingPeriodDto | null }) {
  const periodId = props.period?.id ?? null
  const charges = useLoad(() => (periodId === null ? Promise.resolve([]) : billingApi.listCharges(periodId)), [periodId])
  const { nameOf } = useHouseholdNames()
  if (!props.period) return null

  return (
    <div className="mgmt-card">
      <div className="bill-card-head">
        <h2>Khoản phải thu · {props.period.name}</h2>
        <button className="button button-secondary" onClick={charges.reload} type="button">Tải lại</button>
      </div>
      <StateBlock
        empty={(charges.data ?? []).length === 0}
        emptyText="Kỳ này chưa có khoản phải thu. Chọn “Lập khoản phải thu”."
        error={charges.error}
        loading={charges.loading}
      >
        <div className="table-wrap">
          <table className="mgmt-table">
            <thead>
              <tr><th>Căn hộ</th><th>Hộ</th><th>Số lượng</th><th>Đơn giá (snapshot)</th><th>Phải thu</th><th>Đã nộp</th><th>Còn lại</th><th>Trạng thái</th></tr>
            </thead>
            <tbody>
              {(charges.data ?? []).map((c) => {
                const n = nameOf(c.householdId)
                return (
                  <tr key={c.id}>
                    <td>{n.apartment}</td>
                    <td>{n.household}</td>
                    <td>{c.quantity}</td>
                    <td>{vnd(c.unitRateSnapshotVnd)}</td>
                    <td>{vnd(c.amountDueVnd)}</td>
                    <td>{vnd(c.allocatedAmountVnd)}</td>
                    <td>{vnd(c.remainingBalanceVnd)}</td>
                    <td><ChargeStatusBadge charge={c} /></td>
                  </tr>
                )
              })}
            </tbody>
          </table>
        </div>
      </StateBlock>
    </div>
  )
}

// Giống engine M3 (FeeRateRepository.findActiveRates): đơn giá ACTIVE và còn hiệu lực tại ngày onDate
function rateUsableOn(r: FeeRateDto, feeTypeCode: string, onDate: string, vehicleType?: string) {
  return r.feeTypeCode === feeTypeCode
    && r.status === 'ACTIVE'
    && r.effectiveFrom <= onDate
    && (!r.effectiveTo || r.effectiveTo >= onDate)
    && (vehicleType === undefined || r.vehicleType === vehicleType)
}

// Trả về danh sách thiếu: [''] nếu thiếu đơn giá chung; với gửi xe trả tên loại xe còn thiếu
function missingRatesForPeriod(p: BillingPeriodDto, feeTypes: FeeTypeDto[], rates: FeeRateDto[]): string[] {
  const type = feeTypes.find((f) => f.code === p.feeTypeCode)
  if (!type || type.calculationBasis === 'VOLUNTARY') return []
  if (type.calculationBasis === 'PER_VEHICLE') {
    return (['MOTORBIKE', 'CAR'] as const)
      .filter((v) => !rates.some((r) => rateUsableOn(r, p.feeTypeCode, p.startsOn, v)))
      .map((v) => VEHICLE_NAME[v])
  }
  return rates.some((r) => rateUsableOn(r, p.feeTypeCode, p.startsOn)) ? [] : ['']
}

const VEHICLE_NAME: Record<string, string> = { MOTORBIKE: 'Xe máy', CAR: 'Ô tô' }

// Trạng thái hiển thị khớp cách engine M3 chọn đơn giá (findActiveRates):
// chỉ đơn giá status ACTIVE và còn hiệu lực tại ngày bắt đầu kỳ mới được dùng.
function rateState(r: FeeRateDto, onDate: string): { label: string; current: boolean; off: boolean } {
  if (r.status !== 'ACTIVE') return { label: 'Đã thay thế', current: false, off: true }
  if (r.effectiveFrom > onDate) return { label: 'Sắp áp dụng', current: false, off: false }
  if (r.effectiveTo && r.effectiveTo < onDate) return { label: 'Hết hiệu lực', current: false, off: true }
  return { label: 'Đang áp dụng', current: true, off: false }
}

function RatesTable(props: {
  rates: FeeRateDto[]
  feeTypes: FeeTypeDto[]
  loading: boolean
  error: string
  reload: () => void
}) {
  const [showHistory, setShowHistory] = useState(false)
  const now = today()
  const typeName = (code: string) => props.feeTypes.find((f) => f.code === code)?.name ?? code
  const rows = props.rates.filter((r) => showHistory || !rateState(r, now).off)
  // Loại thu tính theo đơn giá nhưng chưa có đơn giá đang áp dụng (thường là điện, nước)
  const missing = props.feeTypes.filter((f) =>
    f.calculationBasis !== 'VOLUNTARY' && !props.rates.some((r) => r.feeTypeCode === f.code && rateState(r, now).current))

  return (
    <div className="mgmt-card">
      <div className="bill-card-head">
        <h2>Bảng đơn giá</h2>
        <div className="mgmt-actions bill-inline-actions">
          <label className="bill-check">
            <input checked={showHistory} onChange={(e) => setShowHistory(e.target.checked)} type="checkbox" />
            Hiện cả đơn giá cũ
          </label>
          <button className="button button-secondary" onClick={props.reload} type="button">Tải lại</button>
        </div>
      </div>
      <StateBlock
        empty={rows.length === 0}
        emptyText="Chưa có đơn giá nào. Chọn “Thêm đơn giá” để thêm."
        error={props.error}
        loading={props.loading}
      >
        <div className="table-wrap">
          <table className="mgmt-table">
            <thead>
              <tr><th>Loại khoản thu</th><th>Loại xe</th><th>Đơn giá</th><th>Đơn vị</th><th>Hiệu lực</th><th>Tình trạng</th></tr>
            </thead>
            <tbody>
              {rows.map((r) => {
                const state = rateState(r, now)
                return (
                  <tr key={r.id}>
                    <td>{typeName(r.feeTypeCode)}</td>
                    <td>{r.vehicleType ? VEHICLE_NAME[r.vehicleType] ?? r.vehicleType : '—'}</td>
                    <td><strong>{vnd(r.amountVnd)}</strong></td>
                    <td>{r.unit}</td>
                    <td>{formatDate(r.effectiveFrom)} – {r.effectiveTo ? formatDate(r.effectiveTo) : 'nay'}</td>
                    <td><span className={state.off ? 'mgmt-badge mgmt-badge-off' : state.current ? 'mgmt-badge' : 'mgmt-badge bill-badge-due'}>{state.label}</span></td>
                  </tr>
                )
              })}
            </tbody>
          </table>
        </div>
      </StateBlock>
      {!props.loading && !props.error && missing.length > 0 && (
        <p className="mgmt-hint">
          Chưa có đơn giá đang áp dụng cho: <strong>{missing.map((f) => f.name).join(', ')}</strong>.
          Cần cấu hình trước khi lập khoản phải thu cho các loại này.
        </p>
      )}
    </div>
  )
}

// ---------------- Lưu ý về kỳ thu (theo engine M3: FeeBillingService.generateChargesForPeriod) ----------------
const BASIS_NOTES: Record<FeeTypeDto['calculationBasis'], { need: string; formula: string }> = {
  PER_PERSON: {
    need: 'Nhân khẩu đang hoạt động, ở trong khoảng thời gian của kỳ và chưa bị thu phí vệ sinh trong năm đó.',
    formula: 'Số người × đơn giá phí vệ sinh đang áp dụng (xem “Bảng đơn giá”). Người mới đến chỉ được tính khi ngày chạy từ ngày 28 trở đi; người chuyển đi được tính ngay. Mỗi người tối đa một lần/năm.',
  },
  PER_AREA: {
    need: 'Căn hộ có diện tích lớn hơn 0.',
    formula: 'Diện tích (m²) × đơn giá.',
  },
  PER_VEHICLE: {
    need: 'Hộ có xe đang hoạt động, và có đơn giá riêng cho từng loại xe (xe máy, ô tô).',
    formula: 'Số xe từng loại × đơn giá của loại đó. Thiếu đơn giá một loại xe thì không lập được.',
  },
  PER_USAGE: {
    need: 'Chỉ số điện/nước của căn hộ được nhập cho ĐÚNG kỳ thu này và đúng loại phí (tab “Chỉ số điện/nước”).',
    formula: '(Chỉ số mới − chỉ số cũ) × đơn giá. Điện, nước không có đơn giá mặc định: phải cấu hình trước.',
  },
  VOLUNTARY: {
    need: 'Số tiền lớn hơn 0 được nhập cho từng hộ khi lập.',
    formula: 'Theo số tiền đã nhập; hộ để trống sẽ bỏ qua.',
  },
}

// Cách thu bổ sung theo từng loại phí. Lưu ý: tạo kỳ mới cùng loại sẽ tính lại cho MỌI hộ đủ điều kiện,
// nên chỉ an toàn với loại phí mà engine M3 tự loại trừ hộ đã thu hoặc hộ không có dữ liệu.
const SUPPLEMENT_NOTES: Record<FeeTypeDto['calculationBasis'], string> = {
  PER_USAGE: 'Tạo kỳ mới cùng loại (ví dụ “… - bổ sung”), chỉ nhập chỉ số cho căn bị bỏ qua và gắn với kỳ mới đó, rồi lập. Các căn khác không có chỉ số trong kỳ mới nên sẽ không bị tính lại.',
  PER_PERSON: 'Tạo đợt mới (ví dụ “đợt 28/12”) rồi lập. Hệ thống chỉ tính người chưa bị thu phí vệ sinh trong năm, không thu trùng ai.',
  VOLUNTARY: 'Tạo đợt mới và chỉ nhập số tiền cho hộ cần thu thêm; hộ để trống sẽ được bỏ qua.',
  PER_AREA: 'KHÔNG tạo kỳ bổ sung cùng loại, vì hệ thống sẽ tính lại cho tất cả các hộ (thu trùng). Hãy tính hộ đó ở kỳ sau, hoặc đề nghị nhóm bổ sung chức năng “lập bổ sung” ở backend.',
  PER_VEHICLE: 'KHÔNG tạo kỳ bổ sung cùng loại, vì hệ thống sẽ tính lại cho tất cả các hộ có xe (thu trùng). Hãy tính hộ đó ở kỳ sau, hoặc đề nghị nhóm bổ sung chức năng “lập bổ sung” ở backend.',
}

function FeeTypeNote(props: { feeType: FeeTypeDto }) {
  const note = BASIS_NOTES[props.feeType.calculationBasis]
  return (
    <div className="bill-note">
      <strong>Lưu ý cho loại “{props.feeType.name}”</strong>
      <ul>
        <li><b>Cần có:</b> {note.need}</li>
        <li><b>Cách tính:</b> {note.formula}</li>
      </ul>
    </div>
  )
}

function PeriodNotes() {
  return (
    <div className="mgmt-card bill-note-card">
      <h2>Lưu ý về kỳ thu</h2>

      <h3>Điều kiện chung khi lập khoản phải thu</h3>
      <ul>
        <li>Chỉ tài khoản <b>quản trị viên (ADMIN)</b> được lập khoản phải thu và đóng kỳ.</li>
        <li>Kỳ thu phải <b>chưa đóng</b>. Kỳ đã đóng không lập thêm khoản phải thu và không sửa chỉ số được.</li>
        <li>Phải có <b>đơn giá đang áp dụng tại ngày bắt đầu kỳ</b> (trừ đóng góp tự nguyện). Xem “Bảng đơn giá” trong mục “Cấu hình đơn giá”.</li>
        <li>Mỗi kỳ chỉ lập được <b>một lần</b>. Nếu lần trước không tạo được khoản nào thì được lập lại.</li>
        <li>Chỉ tính các <b>hộ đang hoạt động</b> thuộc <b>căn hộ đang hoạt động</b>. Hộ không đủ điều kiện được liệt kê ở mục “Hộ/căn hộ được bỏ qua”.</li>
        <li>Số tiền được <b>chốt tại thời điểm lập</b> (snapshot). Đổi đơn giá sau đó không làm thay đổi khoản đã lập.</li>
      </ul>

      <h3>Điều kiện riêng theo loại khoản thu</h3>
      <div className="table-wrap">
        <table className="mgmt-table bill-note-table">
          <thead><tr><th>Loại</th><th>Cần có</th><th>Cách tính</th></tr></thead>
          <tbody>
            <tr><td>Vệ sinh</td><td>{BASIS_NOTES.PER_PERSON.need}</td><td>{BASIS_NOTES.PER_PERSON.formula}</td></tr>
            <tr><td>Dịch vụ, quản lý</td><td>{BASIS_NOTES.PER_AREA.need}</td><td>{BASIS_NOTES.PER_AREA.formula}</td></tr>
            <tr><td>Gửi xe</td><td>{BASIS_NOTES.PER_VEHICLE.need}</td><td>{BASIS_NOTES.PER_VEHICLE.formula}</td></tr>
            <tr><td>Điện, nước</td><td>{BASIS_NOTES.PER_USAGE.need}</td><td>{BASIS_NOTES.PER_USAGE.formula}</td></tr>
            <tr><td>Đóng góp</td><td>{BASIS_NOTES.VOLUNTARY.need}</td><td>{BASIS_NOTES.VOLUNTARY.formula}</td></tr>
          </tbody>
        </table>
      </div>

      <h3>Nếu cần thu bổ sung sau khi đã lập</h3>
      <p className="bill-note-text">Kỳ đã lập không lập lại được. Cách thu bổ sung tùy loại phí:</p>
      <ul>
        <li><b>Điện, nước:</b> {SUPPLEMENT_NOTES.PER_USAGE}</li>
        <li><b>Vệ sinh:</b> {SUPPLEMENT_NOTES.PER_PERSON}</li>
        <li><b>Đóng góp:</b> {SUPPLEMENT_NOTES.VOLUNTARY}</li>
        <li><b>Dịch vụ, quản lý, gửi xe:</b> {SUPPLEMENT_NOTES.PER_AREA}</li>
      </ul>

      <h3>Thanh toán và đóng kỳ</h3>
      <ul>
        <li>Chỉ nhận thanh toán qua <b>một mã QR duy nhất</b>, kế toán xác nhận thủ công khi nhận <b>đúng 100% số dư</b>. Không nhận trả thiếu, trả thừa hay trả một phần.</li>
        <li>Đóng kỳ khi kỳ thu đã kết thúc. Các khoản còn nợ của kỳ đã đóng <b>vẫn ghi nhận thanh toán được</b>.</li>
      </ul>
    </div>
  )
}
