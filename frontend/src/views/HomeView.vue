<script setup lang="ts">
import { ref, reactive, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import axios from 'axios'

import InputText from 'primevue/inputtext'
import Textarea from 'primevue/textarea'
import Button from 'primevue/button'

import ProjectCard from '../components/ProjectCard.vue'

import { useAuthStore } from '../stores/authStore'
import { useProjectStore } from '../stores/projectStore'
import { getErrorMessage } from '../services/api'

import type { CreateProjectRequest } from '../types/project'

const authStore = useAuthStore()
const projectStore = useProjectStore()
const router = useRouter()

const activeTab = ref('mine')
const showCreateForm = ref(false)
const loading = ref(false)
const errorMessage = ref('')

const form = reactive<CreateProjectRequest>({
    name: '',
    description: '',
    visibility: 'PUBLIC',
    githubUrl: ''
})

const displayedProjects = computed(() => {
    return activeTab.value === 'mine'
        ? projectStore.myProjects
        : projectStore.publicProjects
})

onMounted(async () => {

    projectStore.reset()

    await performAction(async () => {
        await authStore.loadCurrentUser()
        await projectStore.loadDashboard()
    })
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

            handleLogout()

        } else {
            errorMessage.value = getErrorMessage(error)
        }

    } finally {
        loading.value = false
    }
}

async function handleCreateProject() {

    if (!form.name.trim() || !form.description.trim()) {
        errorMessage.value = 'All fields are required'
        return
    }

    await performAction(async () => {

        await projectStore.createProject({
            name: form.name.trim(),
            description: form.description.trim(),
            visibility: form.visibility,
            githubUrl: form.githubUrl.trim()
        })

        form.name = ''
        form.description = ''
        form.visibility = 'PUBLIC'
        form.githubUrl= ''

        showCreateForm.value = false
        activeTab.value = 'mine'
    })
}

async function handleJoin(projectId: number) {
    await performAction(() =>
        projectStore.joinProject(projectId)
    )
}

async function handleAccept(projectId: number) {
    await performAction(() =>
        projectStore.acceptInvitation(projectId)
    )
}

async function handleDecline(projectId: number) {
    await performAction(() =>
        projectStore.declineInvitation(projectId)
    )
}

function handleLogout() {
    projectStore.reset()
    authStore.logout()
    router.replace('/login')
}
</script>

<template>
    <div>

        <nav class="flex justify-between items-center border-b p-4">

            <h1 class="text-xl font-bold">MergePoint</h1>

            <div class="flex items-center gap-4">

                <span>{{ authStore.user?.name }}</span>

                <Button
                    label="Logout"
                    :disabled="loading"
                    @click="handleLogout"
                />

            </div>

        </nav>

        <main class="max-w-5xl mx-auto p-4">

            <div class="flex justify-between items-center mb-4">

                <h2 class="text-xl font-bold">Projects</h2>

                <Button
                    label="Create Project"
                    @click="showCreateForm = !showCreateForm"
                />

            </div>

            <form
                v-if="showCreateForm"
                @submit.prevent="handleCreateProject"
                class="border rounded p-4 mb-4 space-y-3"
            >

                <div>
                    <label for="projectName">Name</label>

                    <InputText
                        id="projectName"
                        v-model="form.name"
                        maxlength="150"
                        class="w-full"
                    />
                </div>

                <div>
                    <label for="description">Description</label>

                    <Textarea
                        id="description"
                        v-model="form.description"
                        rows="3"
                        class="w-full"
                    />
                </div>

                <div>
                    <label for="visibility">Visibility</label>

                    <select
                        id="visibility"
                        v-model="form.visibility"
                        class="border rounded p-2 w-full"
                    >
                        <option value="PUBLIC">Public</option>
                        <option value="PRIVATE">Private</option>
                    </select>
                </div>

                <div>
                    <label for="githubUrl">
                        GitHub Repository URL (Optional)
                    </label>

                    <InputText
                        id="githubUrl"
                        v-model="form.githubUrl"
                        type="url"
                        maxlength="500"
                        placeholder="https://github.com/username/repository"
                        class="w-full"
                    />
            </div>

                <div class="flex gap-2">

                    <Button
                        type="submit"
                        label="Create"
                        :loading="loading"
                    />

                    <Button
                        type="button"
                        label="Cancel"
                        severity="secondary"
                        @click="showCreateForm = false"
                    />

                </div>

            </form>

            <div class="flex gap-2 mb-4 flex-wrap">

                <Button
                    label="My Projects"
                    :severity="activeTab === 'mine'
                        ? 'primary' : 'secondary'"
                    @click="activeTab = 'mine'"
                />

                <Button
                    label="Explore Projects"
                    :severity="activeTab === 'explore'
                        ? 'primary' : 'secondary'"
                    @click="activeTab = 'explore'"
                />

                <Button
                    :label="`Invitations (${projectStore.invitations.length})`"
                    :severity="activeTab === 'invitations'
                        ? 'primary' : 'secondary'"
                    @click="activeTab = 'invitations'"
                />

            </div>

            <p v-if="errorMessage" class="text-red-500 mb-3">
                {{ errorMessage }}
            </p>

            <p v-if="loading" class="mb-3">Loading...</p>

            <div v-if="activeTab !== 'invitations'"
                 class="grid grid-cols-1 md:grid-cols-2 gap-4">

                <ProjectCard
                    v-for="project in displayedProjects"
                    :key="project.id"
                    :project="project"
                    :disabled="loading"
                    @join="handleJoin"
                />

                <p v-if="!loading && displayedProjects.length === 0">
                    No projects found.
                </p>

            </div>

            <div v-else class="space-y-3">

                <p v-if="!loading && projectStore.invitations.length === 0">
                    No pending invitations.
                </p>

                <div
                    v-for="invitation in projectStore.invitations"
                    :key="invitation.id"
                    class="border rounded p-4"
                >

                    <h3 class="font-bold">
                        {{ invitation.projectName }}
                    </h3>

                    <p>Invited role: {{ invitation.role }}</p>

                    <div class="flex gap-2 mt-3">

                        <Button
                            label="Accept"
                            :disabled="loading"
                            @click="handleAccept(invitation.projectId)"
                        />

                        <Button
                            label="Decline"
                            severity="danger"
                            :disabled="loading"
                            @click="handleDecline(invitation.projectId)"
                        />

                    </div>

                </div>

            </div>

        </main>

    </div>
</template>