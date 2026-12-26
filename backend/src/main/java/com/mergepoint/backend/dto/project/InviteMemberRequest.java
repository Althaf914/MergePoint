package com.mergepoint.backend.dto.project;

import com.mergepoint.backend.enums.ProjectRole;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class InviteMemberRequest {
    
    @NotBlank(message = "Email is required")
    @Email(message= "Invalid email")
    @Size(max = 254)
    private String email;

    @NotNull(message = "Role is required")
    private ProjectRole role;

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public ProjectRole getRole() {
        return role;
    }

    public void setRole(ProjectRole role) {
        this.role = role;
    }

}
