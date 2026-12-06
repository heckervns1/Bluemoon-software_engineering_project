import { useEffect, useState } from 'react'
import type { FormEvent } from 'react'
import { ApiError, getCurrentUser, login, logout } from './api'
import type { SessionUser } from './api'
import './App.css'

function App() {
  const [user, setUser] = useState<SessionUser | null>(null)
  const [username, setUsername] = useState('')
  const [password, setPassword] = useState('')
  const [error, setError] = useState('')
  const [loading, setLoading] = useState(true)
  const [submitting, setSubmitting] = useState(false)

  useEffect(() => {
    let active = true
    getCurrentUser()
      .then((currentUser) => {
        if (active) setUser(currentUser)
      })
      .catch(() => {
        if (active) setError('Không thể kết nối máy chủ. Hãy thử tải lại trang.')
      })
      .finally(() => {
        if (active) setLoading(false)
      })

    return () => {
      active = false
    }
  }, [])

  async function handleLogin(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    setError('')
    setSubmitting(true)
    try {
      const signedInUser = await login(username, password)
      setUser(signedInUser)
      setPassword('')
    } catch (reason) {
      setError(reason instanceof ApiError ? reason.message : 'Đăng nhập chưa thành công. Vui lòng thử lại.')
    } finally {
      setSubmitting(false)
    }
  }

  async function handleLogout() {
    setError('')
    try {
      await logout()
      setUser(null)
    } catch (reason) {
      setError(reason instanceof ApiError ? reason.message : 'Không thể đăng xuất. Vui lòng thử lại.')
    }
  }

  return (
    <main className="app-shell">
      <header className="topbar">
        <a className="brand" href="/" aria-label="Blue Moon - trang chủ">
          <span className="brand-mark" aria-hidden="true">BM</span>
          <span>
            <strong>Blue Moon</strong>
            <small>Quản lý căn hộ & thu phí</small>
          </span>
        </a>
        <span className="topbar-note">Nền ứng dụng · M1</span>
      </header>

      <section className="content" aria-labelledby="page-title">
        {loading ? (
          <div className="status-card" role="status">Đang kiểm tra phiên đăng nhập…</div>
        ) : user ? (
          <div className="welcome-card">
            <div className="eyebrow">Phiên làm việc</div>
            <h1 id="page-title">Xin chào, {user.username}</h1>
            <p>Đăng nhập thành công. Các màn hình quản lý sẽ được bổ sung bởi M4 và M5.</p>
            <div className="role-row">
              <span className="role-label">Vai trò</span>
              <span className="role-pill">{user.role === 'ADMIN' ? 'Quản trị viên' : 'Kế toán'}</span>
            </div>
            <button className="button button-secondary" type="button" onClick={handleLogout}>
              Đăng xuất
            </button>
          </div>
        ) : (
          <div className="login-layout">
            <div className="intro">
              <div className="eyebrow">Blue Moon · MVP</div>
              <h1 id="page-title">Quản lý rõ ràng, vận hành an tâm.</h1>
              <p>
                Không gian làm việc dành cho Ban quản trị và kế toán.
                Đăng nhập bằng tài khoản do quản trị viên cấp.
              </p>
              <div className="intro-note">
                <span className="intro-dot" aria-hidden="true" />
                Phiên đăng nhập được bảo vệ ở phía máy chủ
              </div>
            </div>

            <form className="login-card" onSubmit={handleLogin}>
              <div className="eyebrow">Chào mừng trở lại</div>
              <h2>Đăng nhập</h2>
              <p className="form-description">Nhập thông tin tài khoản Blue Moon của bạn.</p>

              <label htmlFor="username">Tên đăng nhập</label>
              <input
                autoComplete="username"
                id="username"
                name="username"
                onChange={(event) => setUsername(event.target.value)}
                required
                value={username}
              />

              <label htmlFor="password">Mật khẩu</label>
              <input
                autoComplete="current-password"
                id="password"
                name="password"
                onChange={(event) => setPassword(event.target.value)}
                required
                type="password"
                value={password}
              />

              {error && <p className="error-message" role="alert">{error}</p>}

              <button className="button" disabled={submitting} type="submit">
                {submitting ? 'Đang đăng nhập…' : 'Đăng nhập'}
              </button>
              <p className="security-note">Không có đăng ký công khai. Liên hệ quản trị viên để được cấp tài khoản.</p>
            </form>
          </div>
        )}
        {!loading && error && user && <p className="error-message global-error" role="alert">{error}</p>}
      </section>

      <footer className="footer">
        <span>Blue Moon · Nền tảng quản lý chung cư</span>
        <span>Phiên bản MVP</span>
      </footer>
    </main>
  )
}

export default App
