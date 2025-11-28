import axios from 'axios'

const baseURL = import.meta.env.VITE_API_BASE_URL 

const api = axios.create({
    baseURL,
    headers: { 'Content-Type': 'application/json' },
})

// Automatically attach JWT token
api.interceptors.request.use((config) => {
    const token = localStorage.getItem('token')
    if (token) config.headers.Authorization = `Bearer ${token}`
    return config
})

// -----------------------------
// AUTH APIs
// -----------------------------
export const authAPI = {
    login: (payload) => api.post('/auth/login', payload),
    register: (payload) => api.post('/auth/register', payload),
    me: () => api.get('/auth/me'), // backend must implement this
}

// -----------------------------
// GROUP APIs
// -----------------------------
export const groupsAPI = {
    list: () => api.get('/groups'),
    create: (payload) => api.post('/groups', payload),
    details: (groupId) => api.get(`/groups/${groupId}`),
    addMember: (groupId, payload) => api.post(`/groups/${groupId}/members`, payload),
    addExpense: (groupId, payload) => api.post(`/groups/${groupId}/expenses`, payload),
    listExpenses: (groupId) => api.get(`/groups/${groupId}/expenses`),
}

export default api
