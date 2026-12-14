package com.devconnect.DevConnect.mapper;

import com.devconnect.DevConnect.dto.project.*;
import com.devconnect.DevConnect.model.*;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class ProjectMapper {

    private final SkillMapper skillMapper;

    public ProjectMapper(SkillMapper skillMapper) {
        this.skillMapper = skillMapper;
    }

    public Project toEntity(
            CreateProjectRequestDTO dto,
            Developer owner,
            List<Skill> resolvedSkills) {
        Project project = new Project();
        project.setTitle(dto.getTitle().trim());
        project.setDescription(dto.getDescription().trim());
        project.setStatus(dto.getStatus() != null ? dto.getStatus() : ProjectStatus.OPEN);
        project.setOwner(owner);
        project.setSkills(resolvedSkills);
        return project;
    }

    public void applyFullUpdate(
            Project existing,
            UpdateProjectRequestDTO dto,
            Developer owner,
            List<Skill> resolvedSkills) {
        existing.setTitle(dto.getTitle().trim());
        existing.setDescription(dto.getDescription().trim());
        existing.setStatus(dto.getStatus());
        existing.setOwner(owner);
        existing.setSkills(resolvedSkills);
    }

    public ProjectResponseDTO toResponseDTO(Project project) {
        Developer owner = project.getOwner();
        List<ProjectMemberResponseDTO> memberDTOs = project.getMembers() == null
                ? List.of()
                : project.getMembers().stream()
                .map(this::toMemberResponseDTO)
                .toList();

        return new ProjectResponseDTO(
                project.getProjectId(),
                project.getTitle(),
                project.getDescription(),
                project.getStatus(),
                owner != null ? owner.getDeveloperId() : null,
                owner != null ? owner.getName() : null,
                owner != null ? owner.getEmail() : null,
                skillMapper.toResponseDTOList(project.getSkills()),
                memberDTOs,
                project.getCreatedAt(),
                project.getUpdatedAt()
        );
    }

    public ProjectSummaryResponseDTO toSummaryResponseDTO(Project project) {
        Developer owner = project.getOwner();
        int memberCount = project.getMembers() != null ? project.getMembers().size() : 0;

        return new ProjectSummaryResponseDTO(
                project.getProjectId(),
                project.getTitle(),
                project.getStatus(),
                owner != null ? owner.getDeveloperId() : null,
                owner != null ? owner.getName() : null,
                skillMapper.toResponseDTOList(project.getSkills()),
                memberCount,
                project.getCreatedAt()
        );
    }

    private ProjectMemberResponseDTO toMemberResponseDTO(ProjectMember member) {
        Developer dev = member.getDeveloper();
        return new ProjectMemberResponseDTO(
                dev.getDeveloperId(),
                dev.getName(),
                dev.getEmail(),
                member.getMemberRole(),
                member.getJoinedAt()
        );
    }
}
