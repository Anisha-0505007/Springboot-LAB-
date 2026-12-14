package com.devconnect.DevConnect.dto.developer;

import com.devconnect.DevConnect.dto.skill.SkillResponseDTO;

import java.util.List;

/**
 * Bounded summary representation of a developer for list and search endpoints.
 * Excludes detail-only fields (bio, phoneNumber, profile URLs, audit timestamps).
 */
public class DeveloperSummaryResponseDTO {

    private Long developerId;
    private String name;
    private String email;
    private String city;
    private Double yearsOfExperience;
    private List<SkillResponseDTO> skills;

    public DeveloperSummaryResponseDTO() {
    }

    public DeveloperSummaryResponseDTO(
            Long developerId,
            String name,
            String email,
            String city,
            Double yearsOfExperience,
            List<SkillResponseDTO> skills) {
        this.developerId = developerId;
        this.name = name;
        this.email = email;
        this.city = city;
        this.yearsOfExperience = yearsOfExperience;
        this.skills = skills;
    }

    public Long getDeveloperId() {
        return developerId;
    }

    public void setDeveloperId(Long developerId) {
        this.developerId = developerId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public Double getYearsOfExperience() {
        return yearsOfExperience;
    }

    public void setYearsOfExperience(Double yearsOfExperience) {
        this.yearsOfExperience = yearsOfExperience;
    }

    public List<SkillResponseDTO> getSkills() {
        return skills;
    }

    public void setSkills(List<SkillResponseDTO> skills) {
        this.skills = skills;
    }
}
