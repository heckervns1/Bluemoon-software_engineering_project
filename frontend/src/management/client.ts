import { USE_MOCK, realApi } from '../api'
import { mockApi } from './mock'

// Các màn hình chỉ gọi `api`; đổi VITE_USE_MOCK là đổi nguồn dữ liệu.
export const api = USE_MOCK ? mockApi : realApi
