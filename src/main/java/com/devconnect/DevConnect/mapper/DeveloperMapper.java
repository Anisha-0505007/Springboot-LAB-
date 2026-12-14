package com.devconnect.DevConnect.mapper;

import com.devconnect.DevConnect.dto.developer.*;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Skill;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class DeveloperMapper {

    private final SkillMapper skillMapper;

    public DeveloperMapper(SkillMapper skillMapper) {
        this.skillMapper = skillMapper;
    }

    public Developer toEntity(CreateDeveloperRequestDTO dto, List<Skill> resolvedSkills) {
        Developer developer = new Developer();
        applyFields(
                developer,
                dto.getName(),
                dto.getEmail(),
                dto.getPhoneNumber(),
                dto.getBio(),
                dto.getCity(),
                dto.getYearsOfExperience(),
                dto.getLinkedInUrl(),
                dto.getGitHubUrl(),
                resolvedSkills
        );
        return developer;
    }

    public void applyFullUpdate(Developer existing, UpdateDeveloperRequestDTO dto, List<Skill> resolvedSkills) {
        applyFields(
                existing,
                dto.getName(),
                dto.getEmail(),
                dto.getPhoneNumber(),
                dto.getBio(),
                dto.getCity(),
                dto.getYearsOfExperience(),
                dto.getLinkedInUrl(),
                dto.getGitHubUrl(),
                resolvedSkills
        );
    }

    public DeveloperResponseDTO toResponseDTO(Developer developer) {
        return new DeveloperResponseDTO(
                developer.getDeveloperId(),
                developer.getName(),
                developer.getEmail(),
                developer.getPhoneNumber(),
                developer.getBio(),
                developer.getCity(),
                developer.getLinkedInURL(),
                developer.getGithubInURL(),
                developer.getYearsOfExperience(),
                skillMapper.toResponseDTOList(developer.getSkills()),
                developer.getCreatedAt(),
                developer.getUpdatedAt()
        );
    }

    public DeveloperSummaryResponseDTO toSummaryResponseDTO(Developer developer) {
        return new DeveloperSummaryResponseDTO(
                developer.getDeveloperId(),
                developer.getName(),
                developer.getEmail(),
                developer.getCity(),
                developer.getYearsOfExperience(),
                skillMapper.toResponseDTOList(developer.getSkills())
        );
    }

    private void applyFields(
            Developer target,
            String name,
            String email,
            String phoneNumber,
            String bio,
            String city,
            Integer yearsOfExperience,
            String linkedInUrl,
            String gitHubUrl,
            List<Skill> resolvedSkills) {
        target.setName(name.trim());
        target.setEmail(email.trim());
        target.setPhoneNumber(phoneNumber.trim());
        target.setBio(bio.trim());
        target.setCity(skillMapper.normalizeBlankToNull(city));
        target.setYearsOfExperience(yearsOfExperience.doubleValue());
        target.setLinkedInURL(skillMapper.normalizeBlankToNull(linkedInUrl));
        target.setGithubInURL(skillMapper.normalizeBlankToNull(gitHubUrl));
        target.setSkills(resolvedSkills);
    }
}
