package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.dto.project.*;
import com.devconnect.DevConnect.exception.BadRequestException;
import com.devconnect.DevConnect.exception.DuplicateResourceException;
import com.devconnect.DevConnect.exception.ResourceNotFoundException;
import com.devconnect.DevConnect.mapper.ProjectMapper;
import com.devconnect.DevConnect.model.*;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.ProjectRepository;
import com.devconnect.DevConnect.service.ProjectService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
public class ProjectServiceImpl implements ProjectService {

    private final ProjectRepository projectRepository;
    private final DeveloperRepository developerRepository;
    private final SkillResolver skillResolver;
    private final ProjectMapper projectMapper;

    public ProjectServiceImpl(
            ProjectRepository projectRepository,
            DeveloperRepository developerRepository,
            SkillResolver skillResolver,
            ProjectMapper projectMapper) {
        this.projectRepository = projectRepository;
        this.developerRepository = developerRepository;
        this.skillResolver = skillResolver;
        this.projectMapper = projectMapper;
    }

    @Override
    @Transactional
    public ProjectResponseDTO createProject(CreateProjectRequestDTO requestDTO) {
        Developer owner = findDeveloperOrThrow(requestDTO.getOwnerId());
        String title = requestDTO.getTitle().trim();

        if (projectRepository.existsByTitleIgnoreCaseAndOwnerDeveloperId(title, owner.getDeveloperId())) {
            throw new DuplicateResourceException("Owner already has a project titled: " + title);
        }

        List<Skill> resolvedSkills = skillResolver.resolveSkills(requestDTO.getSkills());
        Project project = projectMapper.toEntity(requestDTO, owner, resolvedSkills);
        project.setMembers(syncMembers(project, requestDTO.getMembers()));

        Project savedProject = projectRepository.save(project);
        return projectMapper.toResponseDTO(savedProject);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectSummaryResponseDTO> getAllProjects() {
        return projectRepository.findAll().stream()
                .map(projectMapper::toSummaryResponseDTO)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public ProjectResponseDTO getProjectById(Long projectId) {
        return projectMapper.toResponseDTO(findProjectOrThrow(projectId));
    }

    @Override
    @Transactional
    public ProjectResponseDTO replaceProject(Long projectId, UpdateProjectRequestDTO requestDTO) {
        Project existing = findProjectOrThrow(projectId);
        Developer owner = findDeveloperOrThrow(requestDTO.getOwnerId());
        String title = requestDTO.getTitle().trim();

        if (projectRepository.existsByTitleIgnoreCaseAndOwnerDeveloperIdAndProjectIdNot(
                title, owner.getDeveloperId(), projectId)) {
            throw new DuplicateResourceException("Owner already has another project titled: " + title);
        }

        List<Skill> resolvedSkills = skillResolver.resolveSkills(requestDTO.getSkills());
        projectMapper.applyFullUpdate(existing, requestDTO, owner, resolvedSkills);
        existing.setMembers(syncMembers(existing, requestDTO.getMembers()));

        Project savedProject = projectRepository.save(existing);
        return projectMapper.toResponseDTO(savedProject);
    }

    @Override
    @Transactional
    public ProjectResponseDTO updateProject(Long projectId, PatchProjectRequestDTO requestDTO) {
        Project existing = findProjectOrThrow(projectId);

        if (requestDTO.isTitleProvided()) {
            if (requestDTO.getTitle() == null || requestDTO.getTitle().trim().isEmpty()) {
                throw new BadRequestException("Title must not be null or blank");
            }
            existing.setTitle(requestDTO.getTitle().trim());
        }

        if (requestDTO.isDescriptionProvided()) {
            if (requestDTO.getDescription() == null || requestDTO.getDescription().trim().isEmpty()) {
                throw new BadRequestException("Description must not be null or blank");
            }
            existing.setDescription(requestDTO.getDescription().trim());
        }

        if (requestDTO.isStatusProvided()) {
            if (requestDTO.getStatus() == null) {
                throw new BadRequestException("Status must not be null");
            }
            existing.setStatus(requestDTO.getStatus());
        }

        if (requestDTO.isOwnerIdProvided()) {
            if (requestDTO.getOwnerId() == null) {
                throw new BadRequestException("Owner ID must not be null");
            }
            existing.setOwner(findDeveloperOrThrow(requestDTO.getOwnerId()));
        }

        if (projectRepository.existsByTitleIgnoreCaseAndOwnerDeveloperIdAndProjectIdNot(
                existing.getTitle(), existing.getOwner().getDeveloperId(), projectId)) {
            throw new DuplicateResourceException("Owner already has another project titled: " + existing.getTitle());
        }

        if (requestDTO.isSkillsProvided()) {
            existing.setSkills(skillResolver.resolveSkills(requestDTO.getSkills()));
        }

        if (requestDTO.isMembersProvided()) {
            existing.setMembers(syncMembers(existing, requestDTO.getMembers()));
        }

        Project savedProject = projectRepository.save(existing);
        return projectMapper.toResponseDTO(savedProject);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectSummaryResponseDTO> getProjectsBySkill(String skill) {
        if (skill == null || skill.trim().isEmpty()) {
            throw new BadRequestException("Skill parameter must not be blank");
        }

        return projectRepository.findProjectsBySkill(skill.trim()).stream()
                .map(projectMapper::toSummaryResponseDTO)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectSummaryResponseDTO> getProjectsByDeveloperId(Long developerId) {
        if (!developerRepository.existsById(developerId)) {
            throw new ResourceNotFoundException("Developer not found with id: " + developerId);
        }

        return projectRepository.findProjectsByDeveloperId(developerId).stream()
                .map(projectMapper::toSummaryResponseDTO)
                .toList();
    }

    private Project findProjectOrThrow(Long projectId) {
        return projectRepository.findById(projectId)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found with id: " + projectId));
    }

    private Developer findDeveloperOrThrow(Long developerId) {
        return developerRepository.findById(developerId)
                .orElseThrow(() -> new ResourceNotFoundException("Developer not found with id: " + developerId));
    }

    /**
     * Resolves member developer IDs through DeveloperRepository while preserving
     * existing ProjectMember IDs and server-managed joinedAt timestamps on updates.
     */
    private List<ProjectMember> syncMembers(Project project, List<ProjectMemberRequestDTO> memberRequests) {
        if (memberRequests == null || memberRequests.isEmpty()) {
            return new ArrayList<>();
        }

        Map<Long, ProjectMember> existingByDeveloperId = new HashMap<>();
        if (project.getMembers() != null) {
            for (ProjectMember existingMember : project.getMembers()) {
                if (existingMember.getDeveloper() != null && existingMember.getDeveloper().getDeveloperId() != null) {
                    existingByDeveloperId.put(existingMember.getDeveloper().getDeveloperId(), existingMember);
                }
            }
        }

        Set<Long> seenDeveloperIds = new HashSet<>();
        List<ProjectMember> syncedMembers = new ArrayList<>();
        for (ProjectMemberRequestDTO memberRequest : memberRequests) {
            Long memberDeveloperId = memberRequest.getDeveloperId();
            if (!seenDeveloperIds.add(memberDeveloperId)) {
                throw new DuplicateResourceException("Duplicate member developerId in project: " + memberDeveloperId);
            }

            MemberRole role = memberRequest.getMemberRole() != null
                    ? memberRequest.getMemberRole()
                    : MemberRole.CONTRIBUTOR;

            ProjectMember existingMember = existingByDeveloperId.get(memberDeveloperId);
            if (existingMember != null) {
                existingMember.setMemberRole(role);
                syncedMembers.add(existingMember);
            } else {
                Developer memberDeveloper = findDeveloperOrThrow(memberDeveloperId);
                ProjectMember newMember = new ProjectMember();
                newMember.setProject(project);
                newMember.setDeveloper(memberDeveloper);
                newMember.setMemberRole(role);
                syncedMembers.add(newMember);
            }
        }
        return syncedMembers;
    }
}
