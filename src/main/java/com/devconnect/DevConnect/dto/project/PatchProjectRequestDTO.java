package com.devconnect.DevConnect.dto.project;

import com.devconnect.DevConnect.model.ProjectStatus;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Size;

import java.util.List;

/**
 * Partial update (PATCH) contract for Project.
 * <p>
 * Presence tracking distinguishes omitted JSON properties from explicit {@code null} values:
 * <ul>
 *   <li><b>Omitted fields</b>: setter is never invoked; existing persisted value remains unchanged.</li>
 *   <li><b>Explicit {@code null} on required fields</b> ({@code title}, {@code description},
 *       {@code status}, {@code ownerId}): rejected with {@code 400 Bad Request}.</li>
 *   <li><b>Explicit {@code null} on optional collections</b> ({@code skills}, {@code members}):
 *       clears the collection to empty.</li>
 * </ul>
 * Server-generated {@code projectId} and audit timestamps are excluded.
 */
public class PatchProjectRequestDTO {

    @Size(min = 2, max = 150, message = "Title must be between 2 and 150 characters")
    private String title;

    @Size(max = 2000, message = "Description must not exceed 2000 characters")
    private String description;

    private ProjectStatus status;

    private Long ownerId;

    private List<String> skills;

    private List<@Valid ProjectMemberRequestDTO> members;

    @JsonIgnore
    private boolean titleProvided;
    @JsonIgnore
    private boolean descriptionProvided;
    @JsonIgnore
    private boolean statusProvided;
    @JsonIgnore
    private boolean ownerIdProvided;
    @JsonIgnore
    private boolean skillsProvided;
    @JsonIgnore
    private boolean membersProvided;

    public PatchProjectRequestDTO() {
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
        this.titleProvided = true;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
        this.descriptionProvided = true;
    }

    public ProjectStatus getStatus() {
        return status;
    }

    public void setStatus(ProjectStatus status) {
        this.status = status;
        this.statusProvided = true;
    }

    public Long getOwnerId() {
        return ownerId;
    }

    public void setOwnerId(Long ownerId) {
        this.ownerId = ownerId;
        this.ownerIdProvided = true;
    }

    public List<String> getSkills() {
        return skills;
    }

    public void setSkills(List<String> skills) {
        this.skills = skills;
        this.skillsProvided = true;
    }

    public List<ProjectMemberRequestDTO> getMembers() {
        return members;
    }

    public void setMembers(List<ProjectMemberRequestDTO> members) {
        this.members = members;
        this.membersProvided = true;
    }

    @JsonIgnore
    public boolean isTitleProvided() {
        return titleProvided;
    }

    @JsonIgnore
    public boolean isDescriptionProvided() {
        return descriptionProvided;
    }

    @JsonIgnore
    public boolean isStatusProvided() {
        return statusProvided;
    }

    @JsonIgnore
    public boolean isOwnerIdProvided() {
        return ownerIdProvided;
    }

    @JsonIgnore
    public boolean isSkillsProvided() {
        return skillsProvided;
    }

    @JsonIgnore
    public boolean isMembersProvided() {
        return membersProvided;
    }
}
