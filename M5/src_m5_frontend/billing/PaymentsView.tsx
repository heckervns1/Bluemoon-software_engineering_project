import { useState } from 'react'
import { Field, StateBlock, errorMessage, useLoad } from '../management/ui'
import { billingApi } from './billingApi'
import type { ChargeItem, PaymentDto } from './billingApi'
import { PeriodPicker, formatDate, useHouseholdNames, vnd } from './shared'

// Màn hình ghi nhận thanh toán (Wireframe §6).
// MVP: một kênh QR duy nhất, kế toán xác nhận THỦ CÔNG khi đã nhận đúng 100% số dư.
// Không có thanh toán trực tuyến, tự động đối soát, trả một phần hay trả thừa.
export default function PaymentsView() {
  const periods = useLoad(() => billingApi.listPeriods(), [])
  const [picked, setPicked] = useState<number | null>(null)
  const periodId = picked ?? periods.data?.[0]?.id ?? null

  return (
    <section>
      <StateBlock
        empty={(periods.data ?? []).length === 0}
        emptyText="Chưa có kỳ thu nào. Tạo kỳ thu ở tab “Khoản thu & kỳ thu”."
        error={periods.error}
        loading={periods.loading}
      >
        <div className="mgmt-toolbar">
          <PeriodPicker onChange={setPicked} periods={periods.data ?? []} value={periodId} />
        </div>
        {periodId !== null && <OutstandingCharges key={periodId} periodId={periodId} />}
      </StateBlock>
    </section>
  )
}

function OutstandingCharges(props: { periodId: number }) {
  const charges = useLoad(() => billingApi.listCharges(props.periodId), [props.periodId])
  const { nameOf } = useHouseholdNames()
  const [q, setQ] = useState('')
  const [showPaid, setShowPaid] = useState(false)
  const [paying, setPaying] = useState<ChargeItem | null>(null)
  const [receipt, setReceipt] = useState<PaymentDto | null>(null)

  const keyword = q.trim().toLowerCase()
  const rows = (charges.data ?? [])
    .filter((c) => showPaid || c.remainingBalanceVnd > 0)
    .filter((c) => {
      const n = nameOf(c.householdId)
      return `${n.household} ${n.apartment}`.toLowerCase().includes(keyword)
    })

  return (
    <>
      <div className="mgmt-toolbar">
        <input aria-label="Tìm hộ" onChange={(e) => setQ(e.target.value)} placeholder="Tìm theo mã hộ hoặc mã căn" type="search" value={q} />
        <label className="bill-check">
          <input checked={showPaid} onChange={(e) => setShowPaid(e.target.checked)} type="checkbox" />
          Hiện cả khoản đã nộp
        </label>
      </div>

      {receipt && (
        <p className="bill-success" role="status">
          Đã ghi nhận {vnd(receipt.receivedAmountVnd)} cho {nameOf(receipt.householdId).household}
          {receipt.reference ? ` (tham chiếu ${receipt.reference})` : ''} lúc {formatDate(receipt.receivedAt)}.
        </p>
      )}

      {paying && (
        <PaymentDialog
          charge={paying}
          householdName={`${nameOf(paying.householdId).household} · căn ${nameOf(paying.householdId).apartment}`}
          key={paying.id}
          onCancel={() => setPaying(null)}
          onPaid={(payment) => { setPaying(null); setReceipt(payment); charges.reload() }}
        />
      )}

      <StateBlock
        empty={rows.length === 0}
        emptyText={(charges.data ?? []).length === 0 ? 'Kỳ này chưa có khoản phải thu.' : 'Không còn khoản nào cần thu khớp bộ lọc.'}
        error={charges.error}
        loading={charges.loading}
      >
        <div className="table-wrap">
          <table className="mgmt-table">
            <thead>
              <tr><th>Căn hộ</th><th>Hộ</th><th>Phải thu</th><th>Đã phân bổ</th><th>Còn lại</th><th /></tr>
            </thead>
            <tbody>
              {rows.map((c) => {
                const n = nameOf(c.householdId)
                return (
                  <tr key={c.id}>
                    <td>{n.apartment}</td>
                    <td>{n.household}</td>
                    <td>{vnd(c.amountDueVnd)}</td>
                    <td>{vnd(c.allocatedAmountVnd)}</td>
                    <td><strong>{vnd(c.remainingBalanceVnd)}</strong></td>
                    <td className="mgmt-actions">
                      {c.remainingBalanceVnd > 0
                        ? <button className="button" onClick={() => { setReceipt(null); setPaying(c) }} type="button">Ghi nhận tiền</button>
                        : <span className="mgmt-badge">Đã nộp</span>}
                    </td>
                  </tr>
                )
              })}
            </tbody>
          </table>
        </div>
      </StateBlock>
    </>
  )
}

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
