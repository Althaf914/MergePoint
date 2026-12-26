import { createRouter, createWebHashHistory } from 'vue-router'
import { useAuthStore } from '../stores/authStore'

import AuthView from '../views/AuthView.vue'
import HomeView from '../views/HomeView.vue'
import ProjectView from '../views/ProjectView.vue'

const router= createRouter({
    history: createWebHashHistory(),

    routes: [
        {
            path: '/login',
            name: 'login',
            component: AuthView,
            meta: { guestOnly: true }
        },
        {
            path: '/register',
            name: 'register',
            component: AuthView,
            meta: { guestOnly: true }
        },
        {
            path: '/',
            name: 'home',
            component: HomeView,
            meta: { requiresAuth: true }
        },
        {
            path: '/projects/:projectId',
            name: 'project',
            component: ProjectView,
            meta: { requiresAuth: true }
        }
    ]
})

router.beforeEach((to) => {

    const authStore= useAuthStore()

    if(to.meta.requiresAuth && !authStore.isAuthenticated){
        return '/login'
    }

    if(to.meta.guestOnly && authStore.isAuthenticated){
        return '/'
    }
})

export default router