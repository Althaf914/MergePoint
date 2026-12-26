package com.mergepoint.backend.mapper;

import org.springframework.stereotype.Component;

import com.mergepoint.backend.dto.project.MemberResponse;
import com.mergepoint.backend.dto.project.ProjectResponse;
import com.mergepoint.backend.entity.Project;
import com.mergepoint.backend.entity.ProjectMember;
import com.mergepoint.backend.enums.MembershipStatus;
import com.mergepoint.backend.enums.ProjectRole;

@Component
public class ProjectMapper {
    
    public ProjectResponse toProjectResponse(Project project, ProjectMember member){

        ProjectRole role= null;
        MembershipStatus status= null;

        if(member != null){

            status= member.getMembershipStatus();

            if(status == MembershipStatus.ACTIVE){
                role= member.getRole();
            }
        }

        return new ProjectResponse(
                project.getId(),
                project.getName(),
                project.getDescription(),
                project.getVisibility(),
                project.getCreatedBy().getId(),
                project.getCreatedAt(),
                role,
                status,
                project.getGithubUrl()
        );
    }

    public MemberResponse toMemberResponse(ProjectMember member){

        return new MemberResponse(
                member.getId(),
                member.getProject().getId(),
                member.getProject().getName(),
                member.getUser().getId(),
                member.getUser().getName(),
                member.getUser().getEmail(),
                member.getRole(),
                member.getMembershipStatus(),
                member.getJoinedAt()
        );
    }
}
