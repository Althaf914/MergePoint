<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import Button from 'primevue/button'

import { useAuthStore } from '../stores/authStore'
import { getErrorMessage } from '../services/api'

const authStore = useAuthStore()
const router = useRouter()

const errorMessage = ref('')

onMounted(async () => {

    try {
        await authStore.loadCurrentUser()

    } catch (error) {

        if (!authStore.isAuthenticated) {
            await router.replace('/login')
        } else {
            errorMessage.value = getErrorMessage(error)
        }
    }
})

function handleLogout() {
    authStore.logout()
    router.replace('/login')
}
</script>

<template>
    <div>
        <nav class="flex justify-between items-center border-b p-4">

            <h1 class="text-xl font-bold">
                MergePoint
            </h1>

            <div class="flex items-center gap-4">
                <span>{{ authStore.user?.name }}</span>

                <Button
                    label="Logout"
                    @click="handleLogout"
                />
            </div>

        </nav>

        <div class="p-4">
            <h2 class="text-xl">
                Welcome, {{ authStore.user?.name }}
            </h2>

            <p v-if="errorMessage" class="text-red-500">
                {{ errorMessage }}
            </p>
        </div>
    </div>
</template>