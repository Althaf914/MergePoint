package com.mergepoint.backend.dto.project;

import java.time.LocalDateTime;

import com.mergepoint.backend.enums.MembershipStatus;
import com.mergepoint.backend.enums.ProjectRole;
import com.mergepoint.backend.enums.ProjectVisibility;

public class ProjectResponse {
    
    private Long id;
    private String name;
    private String description;
    private ProjectVisibility visibility;
    private Long createdBy;
    private LocalDateTime createdAt;
    private ProjectRole myRole;
    private MembershipStatus membershipStatus;
    private String githubUrl;
    
    public ProjectResponse(Long id, String name, String description, ProjectVisibility visibility, Long createdBy,
            LocalDateTime createdAt, ProjectRole myRole, MembershipStatus membershipStatus, String githubUrl) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.visibility = visibility;
        this.createdBy = createdBy;
        this.createdAt = createdAt;
        this.myRole = myRole;
        this.membershipStatus = membershipStatus;
        this.githubUrl= githubUrl;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public ProjectVisibility getVisibility() {
        return visibility;
    }

    public Long getCreatedBy() {
        return createdBy;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public ProjectRole getMyRole() {
        return myRole;
    }

    public MembershipStatus getMembershipStatus() {
        return membershipStatus;
    }

    public String getGithubUrl() {
        return githubUrl;
    }

    
}
