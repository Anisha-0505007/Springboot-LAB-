package com.devconnect.DevConnect.dto.project;

import com.devconnect.DevConnect.dto.skill.SkillResponseDTO;
import com.devconnect.DevConnect.model.ProjectStatus;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Bounded summary representation of a project for list, skill-search, and developer-projects endpoints.
 * Represents owner via ID and name, and members as a count rather than full member payloads.
 */
public class ProjectSummaryResponseDTO {

    private Long projectId;
    private String title;
    private ProjectStatus status;
    private Long ownerId;
    private String ownerName;
    private List<SkillResponseDTO> skills;
    private int memberCount;
    private LocalDateTime createdAt;

    public ProjectSummaryResponseDTO() {
    }

    public ProjectSummaryResponseDTO(
            Long projectId,
            String title,
            ProjectStatus status,
            Long ownerId,
            String ownerName,
            List<SkillResponseDTO> skills,
            int memberCount,
            LocalDateTime createdAt) {
        this.projectId = projectId;
        this.title = title;
        this.status = status;
        this.ownerId = ownerId;
        this.ownerName = ownerName;
        this.skills = skills;
        this.memberCount = memberCount;
        this.createdAt = createdAt;
    }

    public Long getProjectId() {
        return projectId;
    }

    public void setProjectId(Long projectId) {
        this.projectId = projectId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public ProjectStatus getStatus() {
        return status;
    }

    public void setStatus(ProjectStatus status) {
        this.status = status;
    }

    public Long getOwnerId() {
        return ownerId;
    }

    public void setOwnerId(Long ownerId) {
        this.ownerId = ownerId;
    }

    public String getOwnerName() {
        return ownerName;
    }

    public void setOwnerName(String ownerName) {
        this.ownerName = ownerName;
    }

    public List<SkillResponseDTO> getSkills() {
        return skills;
    }

    public void setSkills(List<SkillResponseDTO> skills) {
        this.skills = skills;
    }

    public int getMemberCount() {
        return memberCount;
    }

    public void setMemberCount(int memberCount) {
        this.memberCount = memberCount;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
