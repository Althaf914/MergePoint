import axios from 'axios'

const api = axios.create({
    baseURL: '/api',
    headers: {
        'Content-Type': 'application/json'
    }
})

export function getErrorMessage(error: unknown): string{

    if (axios.isAxiosError(error)) {
        return error.response?.data?.message || 'Unable to complete the request'
    }

    return 'Something went wrong'
}

export default api;