package com.mergepoint.backend.controller;

import com.mergepoint.backend.dto.project.*;
import com.mergepoint.backend.service.ProjectService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/projects")
public class ProjectController {

    private final ProjectService projectService;

    public ProjectController(ProjectService projectService) {
        this.projectService = projectService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ProjectResponse createProject(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody CreateProjectRequest request) {

        return projectService.createProject(
                getUserId(jwt), request);
    }

    @GetMapping("/mine")
    public List<ProjectResponse> getMyProjects(
            @AuthenticationPrincipal Jwt jwt) {

        return projectService.getMyProjects(getUserId(jwt));
    }

    @GetMapping("/public")
    public List<ProjectResponse> getPublicProjects(
            @AuthenticationPrincipal Jwt jwt) {

        return projectService.getPublicProjects(getUserId(jwt));
    }

    @GetMapping("/{projectId}")
    public ProjectResponse getProject(
            @PathVariable Long projectId,
            @AuthenticationPrincipal Jwt jwt) {

        return projectService.getProject(
                projectId, getUserId(jwt));
    }

    @PostMapping("/{projectId}/invitations")
    @ResponseStatus(HttpStatus.CREATED)
    public MemberResponse inviteMember(
            @PathVariable Long projectId,
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody InviteMemberRequest request) {

        return projectService.inviteMember(
                projectId, getUserId(jwt), request);
    }

    @GetMapping("/invitations")
    public List<MemberResponse> getMyInvitations(
            @AuthenticationPrincipal Jwt jwt) {

        return projectService.getMyInvitations(getUserId(jwt));
    }

    @PostMapping("/{projectId}/invitation/accept")
    public MemberResponse acceptInvitation(
            @PathVariable Long projectId,
            @AuthenticationPrincipal Jwt jwt) {

        return projectService.acceptInvitation(
                projectId, getUserId(jwt));
    }

    @DeleteMapping("/{projectId}/invitation")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void declineInvitation(
            @PathVariable Long projectId,
            @AuthenticationPrincipal Jwt jwt) {

        projectService.declineInvitation(
                projectId, getUserId(jwt));
    }

    @PostMapping("/{projectId}/join")
    @ResponseStatus(HttpStatus.CREATED)
    public MemberResponse joinProject(
            @PathVariable Long projectId,
            @AuthenticationPrincipal Jwt jwt) {

        return projectService.joinPublicProject(
                projectId, getUserId(jwt));
    }

    @GetMapping("/{projectId}/members")
    public List<MemberResponse> getMembers(
            @PathVariable Long projectId,
            @AuthenticationPrincipal Jwt jwt) {

        return projectService.getMembers(
                projectId, getUserId(jwt));
    }

    @DeleteMapping("/{projectId}/members/{memberId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void removeMember(
            @PathVariable Long projectId,
            @PathVariable Long memberId,
            @AuthenticationPrincipal Jwt jwt) {

        projectService.removeMember(
                projectId, memberId, getUserId(jwt));
    }

    @DeleteMapping("/{projectId}/membership")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void leaveProject(
            @PathVariable Long projectId,
            @AuthenticationPrincipal Jwt jwt) {

        projectService.leaveProject(
                projectId, getUserId(jwt));
    }

    private Long getUserId(Jwt jwt) {
        return Long.parseLong(jwt.getSubject());
    }
}