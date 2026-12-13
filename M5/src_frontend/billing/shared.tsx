import type { ReactNode } from 'react'
import { useLoad } from '../management/ui'
import { billingApi } from './billingApi'
import type { BillingPeriodDto, ChargeItem } from './billingApi'

export function vnd(amount: number | null | undefined) {
  if (amount === null || amount === undefined) return '—'
  return `${amount.toLocaleString('vi-VN')} đ`
}

export function formatDate(iso: string | null | undefined) {
  if (!iso) return '—'
  const [y, m, d] = iso.slice(0, 10).split('-')
  return `${d}/${m}/${y}`
}

const CHARGE_STATUS: Record<string, string> = { UNPAID: 'Còn nợ', PAID: 'Đã nộp' }
const PERIOD_STATUS: Record<string, string> = { DRAFT: 'Nháp', OPEN: 'Đang thu', CLOSED: 'Đã đóng' }

export function ChargeStatusBadge({ charge }: { charge: ChargeItem }) {
  const paid = charge.remainingBalanceVnd <= 0
  return (
    <span className={paid ? 'mgmt-badge' : 'mgmt-badge bill-badge-due'}>
      {CHARGE_STATUS[paid ? 'PAID' : 'UNPAID']}
    </span>
  )
}

export function PeriodStatusBadge({ status }: { status: string }) {
  return <span className={status === 'CLOSED' ? 'mgmt-badge mgmt-badge-off' : 'mgmt-badge'}>{PERIOD_STATUS[status] ?? status}</span>
}

export function periodLabel(p: BillingPeriodDto) {
  return `${p.name} · ${p.feeTypeName}`
}

// Tra mã hộ / mã căn từ dữ liệu M2 để hiển thị thay cho id
export function useHouseholdNames() {
  const households = useLoad(() => billingApi.listHouseholds(), [])
  const apartments = useLoad(() => billingApi.listApartments(), [])
  function nameOf(householdId: number) {
    const hh = households.data?.find((h) => h.id === householdId)
    if (!hh) return { household: `Hộ #${householdId}`, apartment: '—' }
    const apt = apartments.data?.find((a) => a.id === hh.apartmentId)
    return { household: hh.householdCode, apartment: apt?.code ?? `#${hh.apartmentId}` }
  }
  return { nameOf, loading: households.loading || apartments.loading }
}

export function PeriodPicker(props: {
  periods: BillingPeriodDto[]
  value: number | null
  onChange: (id: number) => void
}) {
  return (
    <label className="mgmt-field">
      <span>Kỳ thu</span>
      <select onChange={(e) => props.onChange(Number(e.target.value))} value={props.value ?? ''}>
        {props.periods.map((p) => <option key={p.id} value={p.id}>{periodLabel(p)}</option>)}
      </select>
    </label>
  )
}

export function StatCard(props: { label: string; value: ReactNode; hint?: string }) {
  return (
    <div className="bill-stat">
      <span>{props.label}</span>
      <strong>{props.value}</strong>
      {props.hint && <small>{props.hint}</small>}
    </div>
  )
}
