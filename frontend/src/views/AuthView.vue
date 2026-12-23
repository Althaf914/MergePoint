<script setup lang="ts">

import { ref, computed, watch } from 'vue'
import { useRouter, useRoute } from 'vue-router'

import InputText from 'primevue/inputtext'
import Button from 'primevue/button'

import { useAuthStore } from '../stores/authStore'
import { useAuthForm } from '../composables/useAuthForm'

const router = useRouter()
const route = useRoute()

const authStore = useAuthStore()

const isRegister = computed(() => {
    return route.name === 'register'
})

const {
    form,
    errors,
    resetForm,
    validateForm
} = useAuthForm()

const loading = ref(false)
const serverError = ref('')

watch(isRegister, () => {

    resetForm()

    serverError.value = ''
})

async function handleSubmit() {

    serverError.value = ''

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
                query: {
                    registered: 'true'
                }
            })

        } else {

            await authStore.login({
                email: form.email.trim(),
                password: form.password
            })

            resetForm()

            await router.push('/')
        }

    } catch (error) {

        serverError.value = error instanceof Error
            ? error.message
            : 'Something went wrong'

    } finally {

        loading.value = false
    }
}

</script>

<template>

    <div class="min-h-screen bg-slate-100
                flex items-center justify-center p-4">

        <div class="w-full max-w-md bg-white
                    rounded-xl shadow-sm border
                    border-slate-200 p-8">

            <h1 class="text-2xl font-bold text-slate-900">
                MergePoint
            </h1>

            <h2 class="text-lg text-slate-700 mt-4 mb-6">
                {{ isRegister ? 'Create your account' : 'Sign in to your account' }}
            </h2>

            <p
                v-if="!isRegister && route.query.registered"
                class="bg-green-50 text-green-700
                       rounded-md p-3 mb-4 text-sm"
            >
                Registration successful. Please log in.
            </p>

            <p
                v-if="serverError"
                class="bg-red-50 text-red-600
                       rounded-md p-3 mb-4 text-sm"
            >
                {{ serverError }}
            </p>

            <form
                @submit.prevent="handleSubmit"
                class="flex flex-col gap-4"
                novalidate
            >

                <div
                    v-if="isRegister"
                    class="flex flex-col gap-2"
                >
                    <label for="name">Name</label>

                    <InputText
                        id="name"
                        v-model="form.name"
                        placeholder="Enter your name"
                        autocomplete="name"
                        :invalid="!!errors.name"
                    />

                    <small
                        v-if="errors.name"
                        class="text-red-600"
                    >
                        {{ errors.name }}
                    </small>
                </div>

                <div class="flex flex-col gap-2">

                    <label for="email">Email</label>

                    <InputText
                        id="email"
                        type="email"
                        v-model="form.email"
                        placeholder="Enter your email"
                        autocomplete="email"
                        :invalid="!!errors.email"
                    />

                    <small
                        v-if="errors.email"
                        class="text-red-600"
                    >
                        {{ errors.email }}
                    </small>

                </div>

                <div class="flex flex-col gap-2">

                    <label for="password">Password</label>

                    <InputText
                        id="password"
                        type="password"
                        v-model="form.password"
                        placeholder="Enter your password"
                        :autocomplete="isRegister
                            ? 'new-password'
                            : 'current-password'"
                        :invalid="!!errors.password"
                    />

                    <small
                        v-if="errors.password"
                        class="text-red-600"
                    >
                        {{ errors.password }}
                    </small>

                </div>

                <Button
                    type="submit"
                    :label="isRegister ? 'Register' : 'Login'"
                    :loading="loading"
                    :disabled="loading"
                    class="mt-2"
                />

            </form>

            <div class="mt-6 text-center text-sm
                        text-slate-600">

                <template v-if="isRegister">

                    Already have an account?

                    <RouterLink
                        to="/login"
                        class="text-emerald-700 font-medium"
                    >
                        Login
                    </RouterLink>

                </template>

                <template v-else>

                    Don't have an account?

                    <RouterLink
                        to="/register"
                        class="text-emerald-700 font-medium"
                    >
                        Register
                    </RouterLink>

                </template>

            </div>

        </div>

    </div>

</template>