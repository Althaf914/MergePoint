<script setup lang="ts">
import Button from 'primevue/button'
import type { Project } from '../types/project'

defineProps<{
    project: Project
    disabled?: boolean
}>()

const emit = defineEmits<{
    join: [projectId: number]
}>()
</script>

<template>
    <div class="border rounded p-4">

        <div class="flex justify-between">
            <h3 class="font-bold">{{ project.name }}</h3>
            <span>{{ project.visibility }}</span>
        </div>

        <p class="my-2">{{ project.description }}</p>

        <p v-if="project.myRole">
            Role: {{ project.myRole }}
        </p>

        <p v-if="project.membershipStatus === 'PENDING'"
           class="text-orange-600">
            Invitation pending
        </p>

        <div class="flex gap-3 items-center mt-3">

            <RouterLink
                :to="`/projects/${project.id}`"
                class="text-blue-600"
            >
                View Project
            </RouterLink>

            <Button
                v-if="project.visibility === 'PUBLIC'
                      && !project.membershipStatus"
                label="Join"
                size="small"
                :disabled="disabled"
                @click="emit('join', project.id)"
            />

        </div>
    </div>
</template>