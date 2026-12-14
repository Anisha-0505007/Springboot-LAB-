package com.devconnect.DevConnect.dto.developer;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.validation.constraints.*;

import java.util.List;

/**
 * Partial update (PATCH) contract for Developer.
 * <p>
 * Presence tracking distinguishes omitted JSON properties from explicit {@code null} values:
 * <ul>
 *   <li><b>Omitted fields</b>: setter is never invoked; existing persisted value remains unchanged.</li>
 *   <li><b>Explicit {@code null} on required fields</b> ({@code name}, {@code email}, {@code phoneNumber},
 *       {@code bio}, {@code yearsOfExperience}): rejected with {@code 400 Bad Request}.</li>
 *   <li><b>Explicit {@code null} on optional fields</b> ({@code city}, {@code gitHubUrl},
 *       {@code linkedInUrl}, {@code skills}): clears the field to {@code null} (or empty list for skills).</li>
 * </ul>
 * Server-generated {@code developerId} and audit timestamps are excluded.
 */
public class PatchDeveloperRequestDTO {

    @Size(min = 2, max = 100, message = "Name must be between 2 and 100 characters")
    private String name;

    @Email(message = "Email must be a valid email address")
    private String email;

    @Pattern(
            regexp = "^\\+?[0-9\\s\\-()]{7,20}$",
            message = "Phone number must be 7-20 characters and contain only digits, spaces, hyphens, parentheses, or a leading +"
    )
    private String phoneNumber;

    @Size(max = 2000, message = "Bio must not exceed 2000 characters")
    private String bio;

    @Size(max = 100, message = "City must not exceed 100 characters")
    private String city;

    @Min(value = 0, message = "Years of experience cannot be negative")
    @Max(value = 60, message = "Years of experience cannot exceed 60")
    private Integer yearsOfExperience;

    @Pattern(
            regexp = "^$|^(https?://(www\\.)?github\\.com/)?[a-zA-Z0-9]([a-zA-Z0-9-]{0,37}[a-zA-Z0-9])?$",
            message = "GitHub URL/username must be a valid GitHub profile URL or 1-39 character username"
    )
    private String gitHubUrl;

    @Size(max = 255, message = "LinkedIn URL must not exceed 255 characters")
    private String linkedInUrl;

    private List<String> skills;

    @JsonIgnore
    private boolean nameProvided;
    @JsonIgnore
    private boolean emailProvided;
    @JsonIgnore
    private boolean phoneNumberProvided;
    @JsonIgnore
    private boolean bioProvided;
    @JsonIgnore
    private boolean cityProvided;
    @JsonIgnore
    private boolean yearsOfExperienceProvided;
    @JsonIgnore
    private boolean gitHubUrlProvided;
    @JsonIgnore
    private boolean linkedInUrlProvided;
    @JsonIgnore
    private boolean skillsProvided;

    public PatchDeveloperRequestDTO() {
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
        this.nameProvided = true;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
        this.emailProvided = true;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
        this.phoneNumberProvided = true;
    }

    public String getBio() {
        return bio;
    }

    public void setBio(String bio) {
        this.bio = bio;
        this.bioProvided = true;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
        this.cityProvided = true;
    }

    public Integer getYearsOfExperience() {
        return yearsOfExperience;
    }

    public void setYearsOfExperience(Integer yearsOfExperience) {
        this.yearsOfExperience = yearsOfExperience;
        this.yearsOfExperienceProvided = true;
    }

    public String getGitHubUrl() {
        return gitHubUrl;
    }

    public void setGitHubUrl(String gitHubUrl) {
        this.gitHubUrl = gitHubUrl;
        this.gitHubUrlProvided = true;
    }

    public String getLinkedInUrl() {
        return linkedInUrl;
    }

    public void setLinkedInUrl(String linkedInUrl) {
        this.linkedInUrl = linkedInUrl;
        this.linkedInUrlProvided = true;
    }

    public List<String> getSkills() {
        return skills;
    }

    public void setSkills(List<String> skills) {
        this.skills = skills;
        this.skillsProvided = true;
    }

    @JsonIgnore
    public boolean isNameProvided() {
        return nameProvided;
    }

    @JsonIgnore
    public boolean isEmailProvided() {
        return emailProvided;
    }

    @JsonIgnore
    public boolean isPhoneNumberProvided() {
        return phoneNumberProvided;
    }

    @JsonIgnore
    public boolean isBioProvided() {
        return bioProvided;
    }

    @JsonIgnore
    public boolean isCityProvided() {
        return cityProvided;
    }

    @JsonIgnore
    public boolean isYearsOfExperienceProvided() {
        return yearsOfExperienceProvided;
    }

    @JsonIgnore
    public boolean isGitHubUrlProvided() {
        return gitHubUrlProvided;
    }

    @JsonIgnore
    public boolean isLinkedInUrlProvided() {
        return linkedInUrlProvided;
    }

    @JsonIgnore
    public boolean isSkillsProvided() {
        return skillsProvided;
    }
}
