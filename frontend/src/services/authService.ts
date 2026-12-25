import api from './api'

import type {
    User,
    RegisterRequest,
    LoginRequest,
    AuthResponse
} from '../types/auth'

export async function registerUser(data: RegisterRequest){

    const response= await api.post<User>(
        '/auth/register', data
    )

    return response.data
}

export async function loginUser(data: LoginRequest){

    const response= await api.post<AuthResponse>(
        '/auth/login', data
    )

    return response.data
}

export async function getCurrentUser(token: string){

    const response= await api.get<User>(
        '/auth/me', {
        headers: {
            Authorization: `Bearer ${token}`
        }
    })

    return response.data
}