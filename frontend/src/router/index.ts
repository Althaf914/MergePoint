import { createRouter, createWebHistory } from 'vue-router'

import AuthView from '@/views/AuthView.vue'
import HomeView from '@/views/HomeView.vue'

import { useAuthStore } from '@/stores/authStore'

const router = createRouter({

    history: createWebHistory(import.meta.env.BASE_URL),

    routes: [

        {
            path: '/login',
            name: 'login',
            component: AuthView,
            meta: {
                guestOnly: true
            }
        },

        {
            path: '/register',
            name: 'register',
            component: AuthView,
            meta: {
                guestOnly: true
            }
        },

        {
            path: '/',
            name: 'home',
            component: HomeView,
            meta: {
                requiresAuth: true
            }
        }
    ]
})

router.beforeEach((to) => {

    const authStore = useAuthStore()

    if (
        to.meta.requiresAuth &&
        !authStore.isAuthenticated
    ) {
        return '/login'
    }

    if (
        to.meta.guestOnly &&
        authStore.isAuthenticated
    ) {
        return '/'
    }

    return true
})

export default router;