import { ref, computed } from 'vue'
import { defineStore } from 'pinia'

import type {
    RegisterRequest,
    LoginRequest,
    UserResponse
} from '@/types/auth'

import {
    registerUser,
    loginUser,
    getCurrentUser
} from '@/services/authService'

import { ApiError } from '@/services/api'

export const useAuthStore = defineStore('auth', () => {

    const user = ref<UserResponse | null>(null)

    const accessToken = ref<string>('')

    const isAuthenticated = computed(() => {
        return accessToken.value !== ''
    })

    async function register(data: RegisterRequest) {

        return await registerUser(data)
    }

    async function login(data: LoginRequest) {

        const response = await loginUser(data)

        user.value = response.user

        accessToken.value = response.accessToken
    }

    async function loadCurrentUser() {

        const token = accessToken.value

        try {

            const currentUser = await getCurrentUser(token)

            if (accessToken.value === token) {
                user.value = currentUser
            }

        } catch (error) {

            if (
                error instanceof ApiError &&
                error.status === 401 &&
                accessToken.value === token
            ) {
                logout()
            }

            throw error
        }
    }

    function logout() {

        user.value = null

        accessToken.value = ''
    }

    return {
        user,
        accessToken,
        isAuthenticated,
        register,
        login,
        loadCurrentUser,
        logout
    }
})