package com.mergepoint.backend.service;

import com.mergepoint.backend.dto.project.*;
import com.mergepoint.backend.entity.*;
import com.mergepoint.backend.enums.*;
import com.mergepoint.backend.exception.*;
import com.mergepoint.backend.mapper.ProjectMapper;
import com.mergepoint.backend.repository.*;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
@Transactional(readOnly = true)
public class ProjectService {

        private final ProjectRepository projectRepository;
        private final ProjectMemberRepository memberRepository;
        private final UserRepository userRepository;
        private final ProjectMapper projectMapper;

        public ProjectService(
                        ProjectRepository projectRepository,
                        ProjectMemberRepository memberRepository,
                        UserRepository userRepository,
                        ProjectMapper projectMapper) {

                this.projectRepository = projectRepository;
                this.memberRepository = memberRepository;
                this.userRepository = userRepository;
                this.projectMapper = projectMapper;
        }

        @Transactional
        public ProjectResponse createProject(
                        Long userId, CreateProjectRequest request) {

                User user = findUser(userId);

                String githubUrl = request.getGithubUrl();

                if (githubUrl != null && githubUrl.isBlank()) {
                        githubUrl = null;
                }

                Project project = new Project(
                                request.getName().trim(),
                                request.getDescription().trim(),
                                request.getVisibility(),
                                user, githubUrl
                );

                project = projectRepository.save(project);

                ProjectMember owner = new ProjectMember(
                                project,
                                user,
                                ProjectRole.OWNER,
                                MembershipStatus.ACTIVE);

                memberRepository.save(owner);

                return projectMapper.toProjectResponse(project, owner);
        }

        public List<ProjectResponse> getMyProjects(Long userId) {

                List<ProjectMember> memberships = memberRepository.findByUser_IdAndMembershipStatus(
                                userId, MembershipStatus.ACTIVE);

                List<ProjectResponse> response = new ArrayList<>();

                for (ProjectMember member : memberships) {

                        response.add(
                                        projectMapper.toProjectResponse(
                                                        member.getProject(), member));
                }

                return response;
        }

        public List<ProjectResponse> getPublicProjects(Long userId) {

                List<Project> projects = projectRepository.findByVisibility(
                                ProjectVisibility.PUBLIC);

                List<ProjectMember> memberships = memberRepository.findByUser_Id(userId);

                Map<Long, ProjectMember> membershipMap = new HashMap<>();

                for (ProjectMember member : memberships) {

                        membershipMap.put(
                                        member.getProject().getId(), member);
                }

                List<ProjectResponse> response = new ArrayList<>();

                for (Project project : projects) {

                        ProjectMember member = membershipMap.get(project.getId());

                        response.add(
                                        projectMapper.toProjectResponse(project, member));
                }

                return response;
        }

        public ProjectResponse getProject(
                        Long projectId, Long userId) {

                Project project = findProject(projectId);

                ProjectMember member = memberRepository
                                .findByProject_IdAndUser_Id(projectId, userId)
                                .orElse(null);

                if (project.getVisibility() == ProjectVisibility.PRIVATE) {

                        if (member == null ||
                                        member.getMembershipStatus() != MembershipStatus.ACTIVE) {

                                throw new ForbiddenException(
                                                "You do not have access to this project");
                        }
                }

                return projectMapper.toProjectResponse(project, member);
        }

        @Transactional
        public MemberResponse inviteMember(
                        Long projectId,
                        Long userId,
                        InviteMemberRequest request) {

                Project project = findProjectForUpdate(projectId);

                requireOwner(projectId, userId);

                if (request.getRole() == ProjectRole.OWNER) {
                        throw new BadRequestException(
                                        "Cannot invite another owner");
                }

                String email = request.getEmail()
                                .trim().toLowerCase(Locale.ROOT);

                User invitedUser = userRepository.findByEmail(email)
                                .orElseThrow(() -> new NotFoundException("User not found"));

                checkExistingMembership(
                                projectId, invitedUser.getId());

                ProjectMember invitation = new ProjectMember(
                                project,
                                invitedUser,
                                request.getRole(),
                                MembershipStatus.PENDING);

                invitation = memberRepository.save(invitation);

                return projectMapper.toMemberResponse(invitation);
        }

        public List<MemberResponse> getMyInvitations(Long userId) {

                List<ProjectMember> invitations = memberRepository.findByUser_IdAndMembershipStatus(
                                userId, MembershipStatus.PENDING);

                return mapMembers(invitations);
        }

        @Transactional
        public MemberResponse acceptInvitation(
                        Long projectId, Long userId) {

                findProjectForUpdate(projectId);

                ProjectMember invitation = findPendingInvitation(projectId, userId);

                invitation.acceptInvitation();

                return projectMapper.toMemberResponse(invitation);
        }

        @Transactional
        public void declineInvitation(
                        Long projectId, Long userId) {

                findProjectForUpdate(projectId);

                ProjectMember invitation = findPendingInvitation(projectId, userId);

                memberRepository.delete(invitation);
        }

        @Transactional
        public MemberResponse joinPublicProject(
                        Long projectId, Long userId) {

                Project project = findProjectForUpdate(projectId);

                if (project.getVisibility() != ProjectVisibility.PUBLIC) {

                        throw new ForbiddenException(
                                        "An invitation is required to join this project");
                }

                checkExistingMembership(projectId, userId);

                User user = findUser(userId);

                ProjectMember member = new ProjectMember(
                                project,
                                user,
                                ProjectRole.CONTRIBUTOR,
                                MembershipStatus.ACTIVE);

                member = memberRepository.save(member);

                return projectMapper.toMemberResponse(member);
        }

        public List<MemberResponse> getMembers(
                        Long projectId, Long userId) {

                ProjectMember currentMember = requireActiveMember(projectId, userId);

                List<ProjectMember> members;

                if (currentMember.getRole() == ProjectRole.OWNER) {

                        members = memberRepository.findByProject_Id(projectId);

                } else {

                        members = memberRepository
                                        .findByProject_IdAndMembershipStatus(
                                                        projectId, MembershipStatus.ACTIVE);
                }

                return mapMembers(members);
        }

        @Transactional
        public void removeMember(
                        Long projectId, Long memberId, Long userId) {

                findProjectForUpdate(projectId);

                requireOwner(projectId, userId);

                ProjectMember member = memberRepository
                                .findByIdAndProject_Id(memberId, projectId)
                                .orElseThrow(() -> new NotFoundException("Member not found"));

                if (member.getRole() == ProjectRole.OWNER) {

                        throw new BadRequestException(
                                        "Cannot remove the project owner");
                }

                memberRepository.delete(member);
        }

        @Transactional
        public void leaveProject(
                        Long projectId, Long userId) {

                findProjectForUpdate(projectId);

                ProjectMember member = requireActiveMember(projectId, userId);

                if (member.getRole() == ProjectRole.OWNER) {

                        throw new BadRequestException(
                                        "Project owner cannot leave the project");
                }

                memberRepository.delete(member);
        }

        // Authorization methods
        public ProjectMember requireActiveMember(
                        Long projectId, Long userId) {

                ProjectMember member = memberRepository
                                .findByProject_IdAndUser_Id(projectId, userId)
                                .orElseThrow(() -> new ForbiddenException(
                                                "Project membership is required"));

                if (member.getMembershipStatus() != MembershipStatus.ACTIVE) {

                        throw new ForbiddenException(
                                        "You must accept the invitation first");
                }

                return member;
        }

        private void requireOwner(Long projectId, Long userId) {

                ProjectMember member = requireActiveMember(projectId, userId);

                if (member.getRole() != ProjectRole.OWNER) {

                        throw new ForbiddenException(
                                        "Only the project owner can perform this action");
                }
        }

        // Helper methods
        private Project findProject(Long projectId) {

                return projectRepository.findById(projectId)
                                .orElseThrow(() -> new NotFoundException("Project not found"));
        }

        private Project findProjectForUpdate(Long projectId) {

                return projectRepository.findByIdForUpdate(projectId)
                                .orElseThrow(() -> new NotFoundException("Project not found"));
        }

        private User findUser(Long userId) {

                return userRepository.findById(userId)
                                .orElseThrow(() -> new NotFoundException("User not found"));
        }

        private void checkExistingMembership(
                        Long projectId, Long userId) {

                Optional<ProjectMember> existing = memberRepository
                                .findByProject_IdAndUser_Id(projectId, userId);

                if (existing.isPresent()) {

                        if (existing.get().getMembershipStatus() == MembershipStatus.PENDING) {

                                throw new ConflictException(
                                                "INVITATION_EXISTS",
                                                "A pending invitation already exists");
                        }

                        throw new ConflictException(
                                        "MEMBERSHIP_EXISTS",
                                        "User is already a member of this project");
                }
        }

        private ProjectMember findPendingInvitation(
                        Long projectId, Long userId) {

                ProjectMember invitation = memberRepository
                                .findByProject_IdAndUser_Id(projectId, userId)
                                .orElseThrow(() -> new NotFoundException("Invitation not found"));

                if (invitation.getMembershipStatus() != MembershipStatus.PENDING) {

                        throw new BadRequestException(
                                        "There is no pending invitation");
                }

                return invitation;
        }

        private List<MemberResponse> mapMembers(
                        List<ProjectMember> members) {

                List<MemberResponse> response = new ArrayList<>();

                for (ProjectMember member : members) {
                        response.add(
                                        projectMapper.toMemberResponse(member));
                }

                return response;
        }
}