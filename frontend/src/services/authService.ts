import { apiRequest } from "./api";

import type { RegisterRequest, LoginRequest, UserResponse, AuthResponse } from "../types/auth";

export function registerUser(data: RegisterRequest){

    return apiRequest<UserResponse>(
        '/api/auth/register',
        'POST',
        data
    )
}

export function loginUser(data: LoginRequest){

    return apiRequest<AuthResponse>(
        '/api/auth/login',
        'POST',
        data
    )
}

export function getCurrentUser(token: string){

    return apiRequest<UserResponse>(
        '/api/auth/me',
        'GET',
        undefined,
        token
    )
}