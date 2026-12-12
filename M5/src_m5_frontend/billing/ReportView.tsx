import { useState } from 'react'
import { StateBlock, useLoad } from '../management/ui'
import { billingApi } from './billingApi'
import { ChargeStatusBadge, PeriodPicker, StatCard, useHouseholdNames, vnd } from './shared'

// Màn hình công nợ & thống kê (Wireframe §7).
// Số liệu tổng lấy từ GET /billing-periods/{id}/summary, bảng chi tiết lấy từ GET /charges.
export default function ReportView() {
  const periods = useLoad(() => billingApi.listPeriods(), [])
  const [picked, setPicked] = useState<number | null>(null)
  const periodId = picked ?? periods.data?.[0]?.id ?? null

  return (
    <section>
      <StateBlock
        empty={(periods.data ?? []).length === 0}
        emptyText="Chưa có kỳ thu nào để thống kê."
        error={periods.error}
        loading={periods.loading}
      >
        <div className="mgmt-toolbar">
          <PeriodPicker onChange={setPicked} periods={periods.data ?? []} value={periodId} />
          <button className="button button-secondary" disabled title="Chờ nhóm chốt định dạng xuất báo cáo" type="button">
            Xuất báo cáo
          </button>
        </div>
        {periodId !== null && <PeriodReport key={periodId} periodId={periodId} />}
      </StateBlock>
    </section>
  )
}

function PeriodReport(props: { periodId: number }) {
  const summary = useLoad(() => billingApi.getSummary(props.periodId), [props.periodId])
  const charges = useLoad(() => billingApi.listCharges(props.periodId), [props.periodId])
  const { nameOf } = useHouseholdNames()
  const [status, setStatus] = useState<'ALL' | 'DUE' | 'PAID'>('ALL')
  const [q, setQ] = useState('')

  const all = charges.data ?? []
  const keyword = q.trim().toLowerCase()
  const rows = all
    .filter((c) => status === 'ALL' || (status === 'PAID' ? c.remainingBalanceVnd <= 0 : c.remainingBalanceVnd > 0))
    .filter((c) => {
      const n = nameOf(c.householdId)
      return `${n.household} ${n.apartment}`.toLowerCase().includes(keyword)
    })

  // Đối chiếu: tổng tính lại từ danh sách khoản phải thu phải khớp số liệu summary của server
  const s = summary.data
  const sumDue = all.reduce((t, c) => t + c.amountDueVnd, 0)
  const sumPaid = all.reduce((t, c) => t + c.allocatedAmountVnd, 0)
  const matched = s !== null && sumDue === s.totalAmountDueVnd && sumPaid === s.totalCollectedVnd

  return (
    <div className="mgmt-stack">
      <StateBlock empty={false} emptyText="" error={summary.error} loading={summary.loading}>
        {s && (
          <>
            <div className="bill-stats">
              <StatCard label="Tổng phải thu" value={vnd(s.totalAmountDueVnd)} />
              <StatCard label="Tổng đã thu" value={vnd(s.totalCollectedVnd)} />
              <StatCard label="Còn lại" value={vnd(s.totalRemainingVnd)} />
              <StatCard
                hint={s.totalChargesCount > 0 ? `${Math.round((s.paidHouseholdsCount / s.totalChargesCount) * 100)}% đã hoàn tất` : 'Chưa có khoản phải thu'}
                label="Hộ đã nộp"
                value={`${s.paidHouseholdsCount}/${s.totalChargesCount}`}
              />
            </div>
            {!charges.loading && !charges.error && (
              <p className={matched ? 'mgmt-hint' : 'error-message'}>
                {matched
                  ? 'Đối chiếu: tổng tính từ danh sách khoản phải thu khớp với số liệu thống kê.'
                  : `Đối chiếu KHÔNG khớp: danh sách cho phải thu ${vnd(sumDue)}, đã thu ${vnd(sumPaid)}. Hãy tải lại trang.`}
              </p>
            )}
          </>
        )}
      </StateBlock>

      <div>
        <div className="mgmt-toolbar">
          <input aria-label="Tìm hộ" onChange={(e) => setQ(e.target.value)} placeholder="Tìm theo mã hộ hoặc mã căn" type="search" value={q} />
          <label className="mgmt-field">
            <span>Trạng thái</span>
            <select onChange={(e) => setStatus(e.target.value as 'ALL' | 'DUE' | 'PAID')} value={status}>
              <option value="ALL">Tất cả</option>
              <option value="DUE">Còn nợ</option>
              <option value="PAID">Đã nộp</option>
            </select>
          </label>
        </div>
        <StateBlock
          empty={rows.length === 0}
          emptyText={all.length === 0 ? 'Kỳ này chưa có khoản phải thu.' : 'Không có khoản nào khớp bộ lọc.'}
          error={charges.error}
          loading={charges.loading}
        >
          <div className="table-wrap">
            <table className="mgmt-table">
              <thead>
                <tr><th>Căn hộ</th><th>Hộ</th><th>Phải thu</th><th>Đã nộp</th><th>Còn lại</th><th>Trạng thái</th></tr>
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
    </div>
  )
}
