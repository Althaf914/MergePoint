package com.mergepoint.backend.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.mergepoint.backend.entity.ProjectMember;
import com.mergepoint.backend.enums.MembershipStatus;

public interface ProjectMemberRepository extends JpaRepository<ProjectMember, Long> {
    
    Optional<ProjectMember> findByProject_IdAndUser_Id(Long projectId, Long userId);

    List<ProjectMember> findByUser_Id(Long userId);

    List<ProjectMember> findByUser_IdAndMembershipStatus(Long userId, MembershipStatus membershipStatus);

    List<ProjectMember> findByProject_Id(Long projectId);

    List<ProjectMember> findByProject_IdAndMembershipStatus(Long userId, MembershipStatus membershipStatus);

    Optional<ProjectMember> findByIdAndProject_Id(Long id, Long projectId);

}
