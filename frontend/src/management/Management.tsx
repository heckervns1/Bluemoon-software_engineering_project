import { useState } from 'react'
import type { SessionUser } from '../api'
import ApartmentsView from './ApartmentsView'
import ResidentsView from './ResidentsView'
import VehiclesView from './VehiclesView'
import MeterReadingsView from './MeterReadingsView'
import PeriodsView from '../billing/PeriodsView'
import PaymentsView from '../billing/PaymentsView'
import ReportView from '../billing/ReportView'
import { CanEditContext } from './ui'
import '../billing/billing.css'
import './management.css'

const TABS = [
  { id: 'apartments', label: 'Căn hộ' },
  { id: 'residents', label: 'Cư dân' },
  { id: 'vehicles', label: 'Xe đăng ký' },
  { id: 'meters', label: 'Chỉ số điện/nước' },
  { id: 'periods', label: 'Khoản thu & kỳ thu' },
  { id: 'payments', label: 'Thanh toán' },
  { id: 'report', label: 'Công nợ & thống kê' },
] as const

type TabId = (typeof TABS)[number]['id']

export default function Management(props: { user: SessionUser; onLogout: () => void }) {
  const [tab, setTab] = useState<TabId>('apartments')
  // Quản trị viên được thêm/sửa/ngừng; kế toán chỉ xem ở Căn hộ/Cư dân/Xe, được nhập/sửa ở Chỉ số điện/nước
  // (server vẫn là nơi kiểm soát quyền cuối cùng)
  const isAdmin = props.user.role === 'ADMIN'
  const canEditMeters = isAdmin || props.user.role === 'ACCOUNTANT'

  return (
    <CanEditContext.Provider value={isAdmin}>
      <div className="mgmt">
        <header className="mgmt-head">
          <div>
            <h1 id="page-title">Quản lý căn hộ & thu phí</h1>
            <p>
              {props.user.username} ·{' '}
              <span className="role-pill">{isAdmin ? 'Quản trị viên' : 'Kế toán'}</span>
            </p>
          </div>
          <button className="button button-secondary" onClick={props.onLogout} type="button">Đăng xuất</button>
        </header>

        <div className="mgmt-tabs" role="tablist" aria-label="Chọn nhóm chức năng">
          {TABS.map((t) => (
            <button
              aria-selected={tab === t.id}
              className={tab === t.id ? 'mgmt-tab mgmt-tab-active' : 'mgmt-tab'}
              key={t.id}
              onClick={() => setTab(t.id)}
              role="tab"
              type="button"
            >
              {t.label}
            </button>
          ))}
        </div>

        <div className="mgmt-body" role="tabpanel">
          {tab === 'apartments' && <ApartmentsView />}
          {tab === 'residents' && <ResidentsView />}
          {tab === 'vehicles' && <VehiclesView />}
          {tab === 'meters' && (
            <CanEditContext.Provider value={canEditMeters}>
              <MeterReadingsView />
            </CanEditContext.Provider>
          )}
          {tab === 'periods' && <PeriodsView isAdmin={isAdmin} />}
          {tab === 'payments' && <PaymentsView />}
          {tab === 'report' && <ReportView isAdmin={isAdmin} username={props.user.username} />}
        </div>
      </div>
    </CanEditContext.Provider>
  )
}
