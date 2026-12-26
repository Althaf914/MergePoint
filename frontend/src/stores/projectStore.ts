import { defineStore } from "pinia";
import { ref } from 'vue';

import { useAuthStore } from "./authStore";
import * as projectService from '../services/projectService';

import type { Project, ProjectMember, CreateProjectRequest, InviteMemberRequest } from "../types/project";


export const useProjectStore= defineStore('project', () => {

    const authStore= useAuthStore();

    const myProjects= ref<Project[]>([]);
    const publicProjects= ref<Project[]>([]);
    const invitations= ref<ProjectMember[]>([]);
    const members= ref<ProjectMember[]>([]);

    const selectedProject= ref<Project | null>(null);

    async function loadDashboard() {
        
        const token= authStore.accessToken;

        myProjects.value= await projectService.getMyProjects(token);

        publicProjects.value= await projectService.getPublicProjects(token);

        invitations.value= await projectService.getInvitations(token);

        console.log('My Projects:', myProjects.value)
        console.log('Public Projects:', publicProjects.value)
        console.log('Invitations:', invitations.value)

        console.log('Is array:', Array.isArray(myProjects.value))
    }

    async function createProject(data: CreateProjectRequest) {
        
        await projectService.createProject(
            data, authStore.accessToken
        )

        await loadDashboard()
    }

    async function loadProject(projectId: number) {
        
        selectedProject.value= null;
        members.value= []

        selectedProject.value= await projectService.getProject(projectId, authStore.accessToken);

        if(selectedProject.value.membershipStatus === 'ACTIVE'){

            members.value= await projectService.getMembers(
                projectId, authStore.accessToken
            )
        }
    }

    async function inviteMember(projectId: number, data: InviteMemberRequest) {

        await projectService.inviteMember(projectId, data, authStore.accessToken);

        members.value= await projectService.getMembers(projectId, authStore.accessToken);
    }

    async function acceptInvitation(projectId: number) {
        
        await projectService.acceptInvitation(projectId, authStore.accessToken);

        await loadDashboard();
    }

    async function declineInvitation(projectId: number) {
        
        await projectService.declineInvitation(projectId, authStore.accessToken);

        await loadDashboard();
    }

    async function joinProject(projectId: number) {
        
        await projectService.joinProject(projectId, authStore.accessToken);

        await loadDashboard();
    }

    async function removeMember(projectId: number, memberId: number) {
        
        await projectService.removeMember(projectId, memberId, authStore.accessToken);

        members.value= await projectService.getMembers(projectId, authStore.accessToken);
    }

    async function leaveProject(projectId: number) {
        
        await projectService.leaveProject(projectId, authStore.accessToken);

        selectedProject.value= null;
        members.value= []

        await loadDashboard();
    }

    function reset(){
        myProjects.value= [];
        publicProjects.value= [];
        invitations.value= [];
        members.value= []
        selectedProject.value= null;
    }

    return {
        myProjects,
        publicProjects,
        invitations,
        members,
        selectedProject,
        loadDashboard,
        createProject,
        loadProject,
        inviteMember,
        acceptInvitation,
        declineInvitation,
        joinProject,
        removeMember,
        leaveProject,
        reset
    }

})