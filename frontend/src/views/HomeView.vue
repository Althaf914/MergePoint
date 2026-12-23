<script setup lang="ts">

import { onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'

import Button from 'primevue/button'

import { useAuthStore } from '../stores/authStore'

const router = useRouter()
const authStore = useAuthStore()

const error = ref('')

onMounted(async () => {

    try {

        await authStore.loadCurrentUser()

    } catch (exception) {

        if (!authStore.isAuthenticated) {

            await router.replace('/login')

        } else {

            error.value = 'Unable to load user details'
        }
    }
})

function handleLogout() {

    authStore.logout()

    router.replace('/login')
}

</script>

<template>

    <div class="min-h-screen bg-slate-100">

        <nav class="bg-white border-b border-slate-200
                    px-6 py-4 flex justify-between items-center">

            <h1 class="text-xl font-bold">
                MergePoint
            </h1>

            <div class="flex items-center gap-4">

                <span class="text-slate-600">
                    {{ authStore.user?.name }}
                </span>

                <Button
                    label="Logout"
                    severity="secondary"
                    @click="handleLogout"
                />

            </div>

        </nav>

        <main class="p-8">

            <p v-if="error" class="text-red-600">
                {{ error }}
            </p>

            <h2 class="text-2xl font-semibold">

                Welcome, {{ authStore.user?.name }}

            </h2>

            <p class="mt-2 text-slate-500">
                {{ authStore.user?.email }}
            </p>

            <div class="bg-white border rounded-lg
                        border-slate-200 p-6 mt-8">

                <h3 class="text-lg font-semibold">
                    My Projects
                </h3>

                <p class="text-slate-500 mt-2">
                    No projects yet.
                </p>

            </div>

        </main>

    </div>

</template>