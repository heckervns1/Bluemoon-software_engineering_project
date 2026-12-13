import { useState } from 'react'
import { StateBlock, useLoad } from '../management/ui'
import { billingApi } from './billingApi'
import type { BillingPeriodDto, ChargeItem, PeriodSummary } from './billingApi'
import { ChargeStatusBadge, PeriodPicker, StatCard, formatDate, useHouseholdNames, vnd } from './shared'
import { downloadXlsx } from './xlsx'
import type { Row } from './xlsx'

// Màn hình công nợ & thống kê (Wireframe §7).
// Số liệu tổng lấy từ GET /billing-periods/{id}/summary, bảng chi tiết lấy từ GET /charges.
// Xuất Excel: chỉ hiện cho tài khoản ADMIN (quyết định của nhóm).
export default function ReportView(props: { isAdmin: boolean; username: string }) {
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
        </div>
        {periodId !== null && (
          <PeriodReport
            isAdmin={props.isAdmin}
            key={periodId}
            period={(periods.data ?? []).find((p) => p.id === periodId) ?? null}
            periodId={periodId}
            username={props.username}
          />
        )}
      </StateBlock>
    </section>
  )
}

function PeriodReport(props: { periodId: number; period: BillingPeriodDto | null; isAdmin: boolean; username: string }) {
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

  function exportExcel() {
    if (!s || !props.period) return
    exportPeriodReport(props.period, s, all, nameOf, props.username)
  }

  return (
    <div className="mgmt-stack">
      <StateBlock empty={false} emptyText="" error={summary.error} loading={summary.loading}>
        {s && (
          <>
            <div className="bill-export">
              {props.isAdmin ? (
                <button className="button" disabled={charges.loading || !!charges.error} onClick={exportExcel} type="button">
                  Xuất Excel (.xlsx)
                </button>
              ) : (
                <span className="mgmt-hint">Chỉ tài khoản quản trị viên được xuất báo cáo Excel.</span>
              )}
            </div>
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

// Tạo file Excel 1 trang: thông tin kỳ -> danh sách căn CHƯA đóng -> danh sách căn ĐÃ đóng -> tổng kết
function exportPeriodReport(
  period: BillingPeriodDto,
  summary: PeriodSummary,
  charges: ChargeItem[],
  nameOf: (householdId: number) => { household: string; apartment: string },
  username: string,
) {
  const now = new Date()
  const pad = (n: number) => String(n).padStart(2, '0')
  const stamp = `${pad(now.getDate())}/${pad(now.getMonth() + 1)}/${now.getFullYear()} ${pad(now.getHours())}:${pad(now.getMinutes())}`
  const money = (v: number) => ({ value: v, style: 'money' as const })
  const bold = (v: string) => ({ value: v, style: 'bold' as const })
  const sum = (list: ChargeItem[], pick: (c: ChargeItem) => number) => list.reduce((t, c) => t + pick(c), 0)

  const withNames = charges
    .map((c) => ({ c, n: nameOf(c.householdId) }))
    .sort((a, b) => a.n.apartment.localeCompare(b.n.apartment, 'vi', { numeric: true }))
  const unpaid = withNames.filter((x) => x.c.remainingBalanceVnd > 0)
  const paid = withNames.filter((x) => x.c.remainingBalanceVnd <= 0)

  const header = ['STT', 'Căn hộ', 'Hộ', 'Phải đóng (VND)', 'Đã đóng (VND)', 'Còn thiếu (VND)', 'Tình trạng'].map(bold)
  const section = (title: string, list: typeof withNames, status: string): Row[] => {
    const items = list.map((c) => c.c)
    return [
      [bold(`${title} (${list.length} căn)`)],
      header,
      ...(list.length === 0
        ? [['', '(không có)']]
        : list.map((x, i) => [
            String(i + 1), x.n.apartment, x.n.household,
            money(x.c.amountDueVnd), money(x.c.allocatedAmountVnd), money(x.c.remainingBalanceVnd), status,
          ])),
      [
        '', bold('Cộng'), '',
        money(sum(items, (c) => c.amountDueVnd)), money(sum(items, (c) => c.allocatedAmountVnd)),
        money(sum(items, (c) => c.remainingBalanceVnd)), '',
      ],
      [],
    ]
  }

  const rows: Row[] = [
    [bold('BÁO CÁO CÔNG NỢ KỲ THU - BLUE MOON')],
    ['Kỳ thu', period.name],
    ['Loại khoản thu', period.feeTypeName],
    ['Thời gian', `${formatDate(period.startsOn)} - ${formatDate(period.endsOn)}`],
    ['Xuất lúc', `${stamp} - người xuất: ${username}`],
    [],
    ...section('A. CĂN HỘ CHƯA ĐÓNG', unpaid, 'Chưa đóng'),
    ...section('B. CĂN HỘ ĐÃ ĐÓNG ĐỦ', paid, 'Đã đóng'),
    [bold('C. TỔNG KẾT')],
    ['', bold('Tổng phải thu'), '', money(summary.totalAmountDueVnd)],
    ['', bold('Tổng đã thu'), '', money(summary.totalCollectedVnd)],
    ['', bold('Tổng còn thiếu'), '', money(summary.totalRemainingVnd)],
    ['', bold('Số căn đã đóng đủ'), '', `${paid.length}/${withNames.length}`],
    ['', bold('Số căn chưa đóng'), '', `${unpaid.length}/${withNames.length}`],
  ]

  const safeName = period.name.normalize('NFD').replace(/[\u0300-\u036f]/g, '').replace(/đ/g, 'd').replace(/Đ/g, 'D')
    .replace(/[^A-Za-z0-9]+/g, '_').replace(/^_|_$/g, '')
  const fileStamp = `${now.getFullYear()}${pad(now.getMonth() + 1)}${pad(now.getDate())}`
  downloadXlsx(`BaoCao_${safeName || 'KyThu'}_${fileStamp}.xlsx`, [
    { name: 'Bao cao cong no', rows, colWidths: [16, 22, 16, 18, 18, 18, 14] },
  ])
}
