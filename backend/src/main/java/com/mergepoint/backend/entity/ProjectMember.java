package com.mergepoint.backend.entity;

import java.time.LocalDateTime;
import java.time.ZoneOffset;

import com.mergepoint.backend.enums.MembershipStatus;
import com.mergepoint.backend.enums.ProjectRole;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "project_members")
public class ProjectMember {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "project_id", nullable = false)
    private Project project;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, columnDefinition = "VARCHAR(20)")
    private ProjectRole role;

    @Enumerated(EnumType.STRING)
    @Column(name= "membership_status", nullable= false, columnDefinition= "VARCHAR(20)")
    private MembershipStatus membershipStatus;

    @Column(name = "joined_at")
    private LocalDateTime joinedAt;

    public ProjectMember(){}

    public ProjectMember(Project project, User user, ProjectRole role, MembershipStatus membershipStatus) {
        this.project = project;
        this.user = user;
        this.role = role;
        this.membershipStatus = membershipStatus;
        
        if(membershipStatus == MembershipStatus.ACTIVE){
            this.joinedAt= LocalDateTime.now(ZoneOffset.UTC);
        }
    }

    public void acceptInvitation(){
        this.membershipStatus= MembershipStatus.ACTIVE;
        this.joinedAt= LocalDateTime.now(ZoneOffset.UTC);
    }

    public Long getId() {
        return id;
    }

    public Project getProject() {
        return project;
    }

    public User getUser() {
        return user;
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
