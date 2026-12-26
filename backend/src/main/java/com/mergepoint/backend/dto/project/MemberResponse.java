package com.mergepoint.backend.dto.project;

import java.time.LocalDateTime;

import com.mergepoint.backend.enums.MembershipStatus;
import com.mergepoint.backend.enums.ProjectRole;

public class MemberResponse {
    
    private Long id;
    private Long projectId;
    private String projectName;
    private Long userId;
    private String name;
    private String email;
    private ProjectRole role;
    private MembershipStatus membershipStatus;
    private LocalDateTime joinedAt;
    
    public MemberResponse(Long id, Long projectId, String projectName, Long userId, String name, String email,
            ProjectRole role, MembershipStatus membershipStatus, LocalDateTime joinedAt) {
        this.id = id;
        this.projectId = projectId;
        this.projectName = projectName;
        this.userId = userId;
        this.name = name;
        this.email = email;
        this.role = role;
        this.membershipStatus = membershipStatus;
        this.joinedAt = joinedAt;
    }

    public Long getId() {
        return id;
    }

    public Long getProjectId() {
        return projectId;
    }

    public String getProjectName() {
        return projectName;
    }

    public Long getUserId() {
        return userId;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public ProjectRole getRole() {
        return role;
    }

    public MembershipStatus getMembershipStatus() {
        return membershipStatus;
    }

    public LocalDateTime getJoinedAt() {
        return joinedAt;
    }

    
}
