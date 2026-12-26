export type ProjectVisibility = 'PUBLIC' | 'PRIVATE'

export type ProjectRole = 'OWNER' | 'MAINTAINER' | 'REVIEWER' | 'CONTRIBUTOR'

export type MembershipStatus = 'PENDING' | 'ACTIVE'

export interface Project{
    id: number,
    name: string,
    description: string,
    visibility: ProjectVisibility,
    createdBy: number,
    createdAt: string,
    myRole: ProjectRole | null,
    membershipStatus: MembershipStatus | null,
    githubUrl: string | null
}

export interface CreateProjectRequest{
    name: string,
    description: string,
    visibility: ProjectVisibility,
    githubUrl: string
}

export interface InviteMemberRequest{
    email: string,
    role: ProjectRole
}

export interface ProjectMember{
    id: number,
    projectId: number,
    projectName: string,
    userId: number,
    name: string,
    email: string,
    role: ProjectRole,
    membershipStatus: MembershipStatus,
    joinedAt: string | null
}