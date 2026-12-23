import { ref, reactive } from 'vue'

import type { RegisterRequest } from '@/types/auth'

export function useAuthForm() {

    const form = reactive<RegisterRequest>({
        name: '',
        email: '',
        password: ''
    })

    const errors = ref<Partial<Record<keyof RegisterRequest, string>>>({})

    function resetForm() {

        form.name = ''
        form.email = ''
        form.password = ''

        errors.value = {}
    }

    function validateForm(isRegister: boolean): boolean {

        const newErrors:
            Partial<Record<keyof RegisterRequest, string>> = {}

        if (isRegister) {

            if (!form.name.trim()) {
                newErrors.name = 'Name is required'
            } else if (form.name.length > 100) {
                newErrors.name = 'Name cannot exceed 100 characters'
            }
        }

        if (!form.email.trim()) {

            newErrors.email = 'Email is required'

        } else if (
            !/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(form.email.trim())
        ) {

            newErrors.email = 'Enter a valid email'

        } else if (form.email.length > 254) {

            newErrors.email = 'Email is too long'
        }

        if (!form.password.trim()) {

            newErrors.password = 'Password is required'

        } else if (
            isRegister && form.password.length < 12
        ) {

            newErrors.password =
                'Password must have at least 12 characters'

        } else if (
            new TextEncoder().encode(form.password).length > 72
        ) {

            newErrors.password = 'Password must not exceed 72 bytes'
        }

        errors.value = newErrors

        return Object.keys(newErrors).length === 0
    }

    return {
        form,
        errors,
        resetForm,
        validateForm
    }
}