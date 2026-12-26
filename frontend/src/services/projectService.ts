import api from './api';

import type { Project, ProjectMember, CreateProjectRequest, InviteMemberRequest } from '../types/project';

function authConfig(token: string){
    return {
        headers: {
            Authorization: `Bearer ${token}`
        }
    }
}

export async function createProject(data: CreateProjectRequest, token: string){
    
    const response= await api.post<Project>(
        '/projects', data, authConfig(token)
    )

    return response.data;
}

export async function getMyProjects(token: string) {
    
    const response= await api.get<Project[]>(
        '/projects/mine', authConfig(token)
    )

    return response.data;
}

export async function getPublicProjects(token: string) {
    
    const response= await api.get<Project[]>(
        '/projects/public', authConfig(token)
    )

    return response.data;
}

export async function getProject(projectId: number, token: string) {
    
    const response= await api.get<Project>(
        `/projects/${projectId}`, authConfig(token)
    )

    return response.data;
}

export async function inviteMember(projectId: number, data: InviteMemberRequest, token: string) {
    
    await api.post(
        `/projects/${projectId}/invitations`, data, authConfig(token)
    )
}

export async function getInvitations(token: string) {
    
    const response= await api.get<ProjectMember[]>(
        '/projects/invitations', authConfig(token)
    )

    return response.data;
}

export async function acceptInvitation(projectId: number, token: string) {
    
    await api.post(
        `/projects/${projectId}/invitation/accept`, null, authConfig(token)
    )
}

export async function declineInvitation(projectId: number, token: string) {
    
    await api.delete(
        `/projects/${projectId}/invitation`, authConfig(token)
    )
}

export async function joinProject(projectId: number, token: string) {
    
    await api.post(
        `/projects/${projectId}/join`, null, authConfig(token)
    )
}

export async function getMembers(projectId: number, token: string) {
    
    const response= await api.get<ProjectMember[]>(
        `/projects/${projectId}/members`, authConfig(token)
    )

    return response.data;
}

export async function removeMember(projectId: number, memberId: number, token: string) {
    
    await api.delete(
        `/projects/${projectId}/members/${memberId}`, authConfig(token)
    )
}

export async function leaveProject(projectId: number, token: string) {
    
    await api.delete(
        `/projects/${projectId}/membership`, authConfig(token)
    )
}
