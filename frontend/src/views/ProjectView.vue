<script setup lang="ts">
import { ref, reactive, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import axios from 'axios'

import InputText from 'primevue/inputtext'
import Button from 'primevue/button'

import { useAuthStore } from '../stores/authStore'
import { useProjectStore } from '../stores/projectStore'
import { getErrorMessage } from '../services/api'

import type { InviteMemberRequest } from '../types/project'

const route = useRoute()
const router = useRouter()

const authStore = useAuthStore()
const projectStore = useProjectStore()

const projectId = Number(route.params.projectId)

const project = computed(() => {
    return projectStore.selectedProject
})

const loading = ref(false)
const errorMessage = ref('')

const inviteForm = reactive<InviteMemberRequest>({
    email: '',
    role: 'CONTRIBUTOR'
})

onMounted(async () => {
    await performAction(() =>
        projectStore.loadProject(projectId)
    )
})

async function performAction(action: () => Promise<void>) {

    if (loading.value) {
        return
    }

    errorMessage.value = ''
    loading.value = true

    try {
        await action()

    } catch (error) {

        if (axios.isAxiosError(error)
            && error.response?.status === 401) {

            projectStore.reset()
            authStore.logout()
            await router.replace('/login')

        } else {
            errorMessage.value = getErrorMessage(error)
        }

    } finally {
        loading.value = false
    }
}

async function handleInvite() {

    if (!inviteForm.email.trim()) {
        errorMessage.value = 'Email is required'
        return
    }

    await performAction(async () => {

        await projectStore.inviteMember(projectId, {
            email: inviteForm.email.trim(),
            role: inviteForm.role
        })

        inviteForm.email = ''
        inviteForm.role = 'CONTRIBUTOR'
    })
}

async function handleRemove(memberId: number) {

    if (!confirm('Remove this member or invitation?')) {
        return
    }

    await performAction(() =>
        projectStore.removeMember(projectId, memberId)
    )
}

async function handleJoin() {

    await performAction(async () => {
        await projectStore.joinProject(projectId)
        await projectStore.loadProject(projectId)
    })
}

async function handleLeave() {

    if (!confirm('Are you sure you want to leave?')) {
        return
    }

    await performAction(async () => {

        await projectStore.leaveProject(projectId)
        await router.push('/')
    })
}
</script>

<template>
    <main class="max-w-5xl mx-auto p-4">

        <RouterLink to="/" class="text-blue-600">
            Back to Projects
        </RouterLink>

        <p v-if="errorMessage" class="text-red-500 mt-3">
            {{ errorMessage }}
        </p>

        <p v-if="loading" class="mt-3">
            Loading...
        </p>

        <div v-if="project">

            <!-- Project Details -->

            <div class="border-b py-4">

                <h1 class="text-2xl font-bold">
                    {{ project.name }}
                </h1>

                <p class="my-2">
                    {{ project.description }}
                </p>

                <!-- GitHub Repository -->

                <p v-if="project.githubUrl" class="my-2">

                    <a
                        :href="project.githubUrl"
                        target="_blank"
                        rel="noopener noreferrer"
                        class="text-blue-600"
                    >
                        <i class="pi pi-github"></i>
                        View GitHub Repository
                    </a>

                </p>

                <p>Visibility: {{ project.visibility }}</p>

                <p v-if="project.myRole">
                    Your Role: {{ project.myRole }}
                </p>

                <Button
                    v-if="project.visibility === 'PUBLIC'
                          && !project.membershipStatus"
                    label="Join Project"
                    class="mt-3"
                    :disabled="loading"
                    @click="handleJoin"
                />

                <p
                    v-if="project.membershipStatus === 'PENDING'"
                    class="text-orange-600 mt-2"
                >
                    Accept your invitation from the dashboard.
                </p>

                <Button
                    v-if="project.membershipStatus === 'ACTIVE'
                          && project.myRole !== 'OWNER'"
                    label="Leave Project"
                    severity="danger"
                    class="mt-3"
                    :disabled="loading"
                    @click="handleLeave"
                />

            </div>

            <!-- Invite Member -->

            <section
                v-if="project.myRole === 'OWNER'"
                class="border rounded p-4 mt-4"
            >

                <h2 class="text-lg font-bold mb-3">
                    Invite Member
                </h2>

                <form
                    @submit.prevent="handleInvite"
                    class="space-y-3"
                >

                    <div>
                        <label for="memberEmail">Email</label>

                        <InputText
                            id="memberEmail"
                            v-model="inviteForm.email"
                            type="email"
                            class="w-full"
                        />
                    </div>

                    <div>
                        <label for="memberRole">Role</label>

                        <select
                            id="memberRole"
                            v-model="inviteForm.role"
                            class="border rounded p-2 w-full"
                        >
                            <option value="MAINTAINER">
                                Maintainer
                            </option>

                            <option value="REVIEWER">
                                Reviewer
                            </option>

                            <option value="CONTRIBUTOR">
                                Contributor
                            </option>
                        </select>
                    </div>

                    <Button
                        type="submit"
                        label="Send Invitation"
                        :loading="loading"
                    />

                </form>

            </section>

            <!-- Project Members -->

            <section
                v-if="project.membershipStatus === 'ACTIVE'"
                class="mt-4"
            >

                <h2 class="text-lg font-bold mb-3">
                    Project Members
                </h2>

                <div class="overflow-x-auto">

                    <table class="w-full text-left">

                        <thead>

                            <tr class="border-b">

                                <th class="p-2">Name</th>
                                <th class="p-2">Email</th>
                                <th class="p-2">Role</th>
                                <th class="p-2">Status</th>

                                <th
                                    v-if="project.myRole === 'OWNER'"
                                    class="p-2"
                                >
                                    Actions
                                </th>

                            </tr>

                        </thead>

                        <tbody>

                            <tr
                                v-for="member in projectStore.members"
                                :key="member.id"
                                class="border-b"
                            >

                                <td class="p-2">
                                    {{ member.name }}
                                </td>

                                <td class="p-2">
                                    {{ member.email }}
                                </td>

                                <td class="p-2">
                                    {{ member.role }}
                                </td>

                                <td class="p-2">
                                    {{ member.membershipStatus }}
                                </td>

                                <td
                                    v-if="project.myRole === 'OWNER'"
                                    class="p-2"
                                >

                                    <Button
                                        v-if="member.role !== 'OWNER'"
                                        :label="member.membershipStatus === 'PENDING'
                                            ? 'Cancel' : 'Remove'"
                                        severity="danger"
                                        size="small"
                                        :disabled="loading"
                                        @click="handleRemove(member.id)"
                                    />

                                </td>

                            </tr>

                        </tbody>

                    </table>

                </div>

            </section>

        </div>

    </main>
</template>