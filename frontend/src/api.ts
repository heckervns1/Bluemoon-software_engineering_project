export type AppRole = 'ADMIN' | 'ACCOUNTANT'

export interface SessionUser {
  id: number
  username: string
  role: AppRole
}

interface ApiProblem {
  detail?: string
  code?: string
  fieldErrors?: Record<string, string>
}

export class ApiError extends Error {
  readonly status: number
  readonly code?: string

  constructor(status: number, message: string, code?: string) {
    super(message)
    this.name = 'ApiError'
    this.status = status
    this.code = code
  }
}

const API_BASE = '/api/v1'

async function request<T>(path: string, init: RequestInit = {}): Promise<T> {
  const headers = new Headers(init.headers)
  headers.set('Accept', 'application/json, application/problem+json')
  const response = await fetch(`${API_BASE}${path}`, {
    ...init,
    credentials: 'same-origin',
    headers,
  })

  if (!response.ok) {
    const problem = await response.json().catch(() => ({} as ApiProblem)) as ApiProblem
    throw new ApiError(
      response.status,
      problem.detail ?? 'Yêu cầu chưa thành công.',
      problem.code,
    )
  }

  if (response.status === 204) return undefined as T
  return response.json() as Promise<T>
}

function cookieValue(name: string): string | undefined {
  const prefix = `${name}=`
  const cookie = document.cookie.split('; ').find((item) => item.startsWith(prefix))
  return cookie ? decodeURIComponent(cookie.slice(prefix.length)) : undefined
}

async function csrfHeader(): Promise<Record<string, string>> {
  const csrf = await request<{ headerName: string; cookieName: string }>('/auth/csrf')
  const token = cookieValue('XSRF-TOKEN')
  if (!token) throw new Error('CSRF cookie was not set by the server.')
  return { [csrf.headerName]: token }
}

export async function getCurrentUser(): Promise<SessionUser | null> {
  try {
    return await request<SessionUser>('/auth/me')
  } catch (error) {
    if (error instanceof ApiError && error.status === 401) return null
    throw error
  }
}

export async function login(username: string, password: string): Promise<SessionUser> {
  const headers = await csrfHeader()
  return request<SessionUser>('/auth/login', {
    method: 'POST',
    headers: { ...headers, 'Content-Type': 'application/x-www-form-urlencoded' },
    body: new URLSearchParams({ username, password }).toString(),
  })
}

export async function logout(): Promise<void> {
  const headers = await csrfHeader()
  await request<void>('/auth/logout', { method: 'POST', headers })
}
