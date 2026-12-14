package com.devconnect.DevConnect.dto.project;

import com.devconnect.DevConnect.model.MemberRole;
import jakarta.validation.constraints.NotNull;

public class ProjectMemberRequestDTO {

    @NotNull(message = "Developer ID is required for a project member")
    private Long developerId;

    private MemberRole memberRole;

    public ProjectMemberRequestDTO() {
    }

    public ProjectMemberRequestDTO(Long developerId, MemberRole memberRole) {
        this.developerId = developerId;
        this.memberRole = memberRole;
    }

    public Long getDeveloperId() {
        return developerId;
    }

    public void setDeveloperId(Long developerId) {
        this.developerId = developerId;
    }

    public MemberRole getMemberRole() {
        return memberRole;
    }

    public void setMemberRole(MemberRole memberRole) {
        this.memberRole = memberRole;
    }
}
