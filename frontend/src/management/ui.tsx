import { createContext, useContext, useEffect, useState } from 'react'
import type { DependencyList, ReactNode } from 'react'
import { ApiError } from '../api'

// Chỉ ADMIN được thêm/sửa/ngừng; ACCOUNTANT chỉ xem. Mặc định false (chỉ xem) cho an toàn.
export const CanEditContext = createContext(false)
export function useCanEdit() {
  return useContext(CanEditContext)
}

export function errorMessage(reason: unknown, fallback = 'Có lỗi xảy ra. Vui lòng thử lại.') {
  return reason instanceof ApiError ? reason.message : fallback
}

// Ngày hôm nay theo giờ máy (yyyy-mm-dd), tránh lệch ngày do UTC
export function today() {
  const d = new Date()
  return `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}-${String(d.getDate()).padStart(2, '0')}`
}

export function useLoad<T>(load: () => Promise<T>, deps: DependencyList) {
  const [data, setData] = useState<T | null>(null)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')
  const [tick, setTick] = useState(0)

  useEffect(() => {
    let active = true
    setLoading(true)
    setError('')
    load()
      .then((result) => { if (active) setData(result) })
      .catch((reason) => { if (active) setError(errorMessage(reason, 'Không tải được dữ liệu.')) })
      .finally(() => { if (active) setLoading(false) })
    return () => { active = false }
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [...deps, tick])

  return { data, loading, error, reload: () => setTick((t) => t + 1) }
}

export function useDebounced<T>(value: T, ms = 300) {
  const [debounced, setDebounced] = useState(value)
  useEffect(() => {
    const timer = setTimeout(() => setDebounced(value), ms)
    return () => clearTimeout(timer)
  }, [value, ms])
  return debounced
}

export function StateBlock(props: {
  loading: boolean; error: string; empty: boolean; emptyText: string; children: ReactNode
}) {
  if (props.loading) return <div className="mgmt-note" role="status">Đang tải dữ liệu…</div>
  if (props.error) return <p className="error-message" role="alert">{props.error}</p>
  if (props.empty) return <div className="mgmt-note">{props.emptyText}</div>
  return <>{props.children}</>
}

export function Field(props: { label: string; error?: string; children: ReactNode }) {
  return (
    <label className="mgmt-field">
      <span>{props.label}</span>
      {props.children}
      {props.error && <small className="mgmt-error" role="alert">{props.error}</small>}
    </label>
  )
}

export function StatusBadge({ status }: { status: string }) {
  return (
    <span className={status === 'ACTIVE' ? 'mgmt-badge' : 'mgmt-badge mgmt-badge-off'}>
      {status === 'ACTIVE' ? 'Đang hoạt động' : 'Ngừng hoạt động'}
    </span>
  )
}