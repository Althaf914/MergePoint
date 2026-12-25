<script setup lang="ts">
import { ref, computed, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'

import InputText from 'primevue/inputtext'
import Button from 'primevue/button'

import { useAuthStore } from '../stores/authStore'
import { useAuthForm } from '../composables/useAuthForm'
import { getErrorMessage } from '../services/api'

const route = useRoute()
const router = useRouter()
const authStore = useAuthStore()

const { form, errors, resetForm, validateForm } = useAuthForm()

const isRegister = computed(() => {
    return route.name === 'register'
})

const loading = ref(false)
const errorMessage = ref('')

watch(isRegister, () => {
    resetForm()
    errorMessage.value = ''
})

async function handleSubmit() {

    errorMessage.value = ''

    if (!validateForm(isRegister.value)) {
        return
    }

    loading.value = true

    try {

        if (isRegister.value) {

            await authStore.register({
                name: form.name.trim(),
                email: form.email.trim(),
                password: form.password
            })

            await router.push({
                name: 'login',
                query: { registered: 'true' }
            })

        } else {

            await authStore.login({
                email: form.email.trim(),
                password: form.password
            })

            await router.push('/')
        }

    } catch (error) {
        errorMessage.value = getErrorMessage(error)

    } finally {
        loading.value = false
    }
}
</script>

<template>
    <div class="max-w-sm mx-auto mt-12 p-6 border rounded">

        <h1 class="text-2xl font-bold text-center">
            MergePoint
        </h1>

        <h2 class="text-lg text-center mb-4">
            {{ isRegister ? 'Create Account' : 'Login' }}
        </h2>

        <form @submit.prevent="handleSubmit"
              class="space-y-4">

            <div v-if="isRegister">
                <label for="name">Name</label>

                <InputText
                    id="name"
                    v-model="form.name"
                    class="w-full"
                />

                <p class="text-red-500 text-sm">
                    {{ errors.name }}
                </p>
            </div>

            <div>
                <label for="email">Email</label>

                <InputText
                    id="email"
                    v-model="form.email"
                    type="email"
                    class="w-full"
                />

                <p class="text-red-500 text-sm">
                    {{ errors.email }}
                </p>
            </div>

            <div>
                <label for="password">Password</label>

                <InputText
                    id="password"
                    v-model="form.password"
                    type="password"
                    class="w-full"
                />

                <p class="text-red-500 text-sm">
                    {{ errors.password }}
                </p>
            </div>

            <p v-if="errorMessage" class="text-red-500">
                {{ errorMessage }}
            </p>

            <p v-if="!isRegister && route.query.registered"
               class="text-green-600">
                Registration successful. Please log in.
            </p>

            <Button
                type="submit"
                :label="isRegister ? 'Register' : 'Login'"
                :loading="loading"
                class="w-full"
            />

        </form>

        <p class="text-center mt-4">

            <RouterLink
                v-if="isRegister"
                to="/login"
                class="text-blue-600"
            >
                Already have an account? Login
            </RouterLink>

            <RouterLink
                v-else
                to="/register"
                class="text-blue-600"
            >
                Don't have an account? Register
            </RouterLink>

        </p>
    </div>
</template>