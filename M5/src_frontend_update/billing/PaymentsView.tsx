import { useState } from 'react'
import type { FormEvent } from 'react'
import { Field, StateBlock, errorMessage, useLoad } from '../management/ui'
import { billingApi } from './billingApi'
import type { ChargeItem, PaymentDto } from './billingApi'
import { ChargeStatusBadge, formatDate, periodLabel, useHouseholdNames, vnd } from './shared'

// Màn hình ghi nhận thanh toán (Wireframe §6).
// MVP: một kênh QR duy nhất, kế toán xác nhận THỦ CÔNG khi đã nhận đúng 100% số dư.
// Không có thanh toán trực tuyến, tự động đối soát, trả một phần hay trả thừa.
export default function PaymentsView() {
  const periods = useLoad(() => billingApi.listPeriods(), [])
  const charges = useLoad(() => billingApi.listCharges(), [])
  const { nameOf } = useHouseholdNames()

  // Bộ lọc đang nhập (chưa áp dụng) và bộ lọc đã áp dụng khi bấm "Tìm kiếm"
  const [draft, setDraft] = useState<Filter>(EMPTY_FILTER)
  const [applied, setApplied] = useState<Filter>(EMPTY_FILTER)
  const [paying, setPaying] = useState<ChargeItem | null>(null)
  const [receipt, setReceipt] = useState<PaymentDto | null>(null)

  const periodName = (id: number) => periods.data?.find((p) => p.id === id)?.name ?? `Kỳ #${id}`
  const keyword = applied.q.trim().toLowerCase()
  const rows = (charges.data ?? [])
    .filter((c) => applied.periodId === 'ALL' || c.periodId === Number(applied.periodId))
    .filter((c) => applied.status === 'ALL' || (applied.status === 'PAID' ? c.remainingBalanceVnd <= 0 : c.remainingBalanceVnd > 0))
    .filter((c) => {
      if (!keyword) return true
      const n = nameOf(c.householdId)
      return `${n.household} ${n.apartment}`.toLowerCase().includes(keyword)
    })
    .map((c) => ({ c, n: nameOf(c.householdId) }))
    // Khoản chưa thanh toán lên trước, sau đó theo kỳ và mã căn
    .sort((a, b) =>
      Number(a.c.remainingBalanceVnd <= 0) - Number(b.c.remainingBalanceVnd <= 0)
      || b.c.periodId - a.c.periodId
      || a.n.apartment.localeCompare(b.n.apartment, 'vi', { numeric: true }))

  const unpaidCount = rows.filter((x) => x.c.remainingBalanceVnd > 0).length
  const filtering = applied.q.trim() !== '' || applied.status !== 'ALL' || applied.periodId !== 'ALL'

  function search(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    setApplied(draft)
  }

  function clearFilter() {
    setDraft(EMPTY_FILTER)
    setApplied(EMPTY_FILTER)
  }

  return (
    <section>
      <form className="mgmt-toolbar" onSubmit={search}>
        <label className="mgmt-field">
          <span>Kỳ thu</span>
          <select onChange={(e) => setDraft({ ...draft, periodId: e.target.value })} value={draft.periodId}>
            <option value="ALL">Tất cả kỳ thu</option>
            {(periods.data ?? []).map((p) => <option key={p.id} value={p.id}>{periodLabel(p)}</option>)}
          </select>
        </label>
        <label className="mgmt-field">
          <span>Tình trạng</span>
          <select onChange={(e) => setDraft({ ...draft, status: e.target.value as Filter['status'] })} value={draft.status}>
            <option value="ALL">Tất cả</option>
            <option value="DUE">Chưa thanh toán</option>
            <option value="PAID">Đã thanh toán</option>
          </select>
        </label>
        <label className="mgmt-field bill-search">
          <span>Căn hộ / hộ</span>
          <input onChange={(e) => setDraft({ ...draft, q: e.target.value })} placeholder="Nhập mã căn hoặc mã hộ, ví dụ A-101" type="search" value={draft.q} />
        </label>
        <button className="button" type="submit">Tìm kiếm</button>
        {filtering && <button className="button button-secondary" onClick={clearFilter} type="button">Xóa lọc</button>}
      </form>

      {receipt && (
        <p className="bill-success" role="status">
          Đã ghi nhận {vnd(receipt.receivedAmountVnd)} cho {nameOf(receipt.householdId).household}
          {receipt.reference ? ` (tham chiếu ${receipt.reference})` : ''} lúc {formatDate(receipt.receivedAt)}.
        </p>
      )}

      {paying && (
        <PaymentDialog
          charge={paying}
          householdName={`${nameOf(paying.householdId).household} · căn ${nameOf(paying.householdId).apartment} · ${periodName(paying.periodId)}`}
          key={paying.id}
          onCancel={() => setPaying(null)}
          onPaid={(payment) => { setPaying(null); setReceipt(payment); charges.reload() }}
        />
      )}

      <StateBlock
        empty={rows.length === 0}
        emptyText={(charges.data ?? []).length === 0
          ? 'Chưa có khoản phải thu nào. Lập khoản phải thu ở tab “Khoản thu & kỳ thu”.'
          : 'Không có khoản nào khớp điều kiện tìm kiếm.'}
        error={charges.error || periods.error}
        loading={charges.loading}
      >
        <p className="mgmt-hint bill-count">
          {rows.length} khoản · <strong>{unpaidCount} chưa thanh toán</strong> · {rows.length - unpaidCount} đã thanh toán
        </p>
        <div className="table-wrap">
          <table className="mgmt-table">
            <thead>
              <tr><th>Kỳ thu</th><th>Căn hộ</th><th>Hộ</th><th>Phải thu</th><th>Đã nộp</th><th>Còn lại</th><th>Tình trạng</th><th /></tr>
            </thead>
            <tbody>
              {rows.map(({ c, n }) => (
                <tr key={c.id}>
                  <td>{periodName(c.periodId)}</td>
                  <td>{n.apartment}</td>
                  <td>{n.household}</td>
                  <td>{vnd(c.amountDueVnd)}</td>
                  <td>{vnd(c.allocatedAmountVnd)}</td>
                  <td><strong>{vnd(c.remainingBalanceVnd)}</strong></td>
                  <td><ChargeStatusBadge charge={c} /></td>
                  <td className="mgmt-actions">
                    {c.remainingBalanceVnd > 0 && (
                      <button className="button" onClick={() => { setReceipt(null); setPaying(c) }} type="button">Ghi nhận tiền</button>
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

interface Filter { periodId: string; status: 'ALL' | 'DUE' | 'PAID'; q: string }
const EMPTY_FILTER: Filter = { periodId: 'ALL', status: 'ALL', q: '' }

function PaymentDialog(props: {
  charge: ChargeItem
  householdName: string
  onCancel: () => void
  onPaid: (payment: PaymentDto) => void
}) {
  const [reference, setReference] = useState('')
  const [confirmed, setConfirmed] = useState(false)
  const [error, setError] = useState('')
  const [saving, setSaving] = useState(false)
  const amount = props.charge.remainingBalanceVnd

  async function submit() {
    setError('')
    setSaving(true)
    try {
      const payment = await billingApi.recordPayment({
        chargeId: props.charge.id,
        receivedAmountVnd: amount,
        ...(reference.trim() ? { reference: reference.trim() } : {}),
      })
      props.onPaid(payment)
    } catch (reason) {
      setError(errorMessage(reason))
    } finally {
      setSaving(false)
    }
  }

  return (
    <div className="mgmt-form bill-pay">
      <h2>Ghi nhận thanh toán qua QR</h2>
      <div className="mgmt-form-grid">
        <Field label="Hộ / khoản phải thu"><input readOnly value={props.householdName} /></Field>
        <Field label="Số dư phải nộp chính xác"><input readOnly value={vnd(amount)} /></Field>
        <Field label="Tham chiếu giao dịch (nếu có)">
          <input maxLength={100} onChange={(e) => setReference(e.target.value)} placeholder="Ví dụ: mã giao dịch ngân hàng" value={reference} />
        </Field>
      </div>
      <p className="mgmt-hint">
        Người nộp quét mã QR chuyển khoản duy nhất của Ban quản trị và chuyển <strong>đúng {vnd(amount)}</strong>.
        Kế toán chỉ xác nhận sau khi kiểm tra đã nhận đủ số tiền; hệ thống không nhận trả thiếu, trả thừa hay trả một phần.
      </p>
      <label className="bill-check">
        <input checked={confirmed} onChange={(e) => setConfirmed(e.target.checked)} type="checkbox" />
        Tôi đã kiểm tra và nhận đúng {vnd(amount)}
      </label>
      {error && <p className="error-message" role="alert">{error}</p>}
      <div className="mgmt-actions">
        <button className="button" disabled={!confirmed || saving} onClick={submit} type="button">
          {saving ? 'Đang ghi nhận…' : 'Xác nhận đã nhận đúng số tiền'}
        </button>
        <button className="button button-secondary" onClick={props.onCancel} type="button">Hủy</button>
      </div>
    </div>
  )
}
