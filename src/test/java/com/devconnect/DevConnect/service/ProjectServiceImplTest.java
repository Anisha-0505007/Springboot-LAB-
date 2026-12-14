package com.devconnect.DevConnect.service;

import com.devconnect.DevConnect.dto.project.*;
import com.devconnect.DevConnect.exception.BadRequestException;
import com.devconnect.DevConnect.exception.DuplicateResourceException;
import com.devconnect.DevConnect.exception.ResourceNotFoundException;
import com.devconnect.DevConnect.mapper.ProjectMapper;
import com.devconnect.DevConnect.mapper.SkillMapper;
import com.devconnect.DevConnect.model.*;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.ProjectRepository;
import com.devconnect.DevConnect.repository.SkillRepository;
import com.devconnect.DevConnect.service.Impl.ProjectServiceImpl;
import com.devconnect.DevConnect.service.Impl.SkillResolver;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProjectServiceImplTest {

    @Mock
    private ProjectRepository projectRepository;

    @Mock
    private DeveloperRepository developerRepository;

    @Mock
    private SkillRepository skillRepository;

    private ProjectServiceImpl projectService;

    @BeforeEach
    void setUp() {
        SkillMapper skillMapper = new SkillMapper();
        SkillResolver skillResolver = new SkillResolver(skillRepository);
        ProjectMapper projectMapper = new ProjectMapper(skillMapper);
        projectService = new ProjectServiceImpl(
                projectRepository,
                developerRepository,
                skillResolver,
                projectMapper
        );
    }

    @Test
    void createProject_resolvesOwnerSkillsAndMembers() {
        Developer owner = new Developer(1L, "Alice", "alice@example.com");
        Developer contributor = new Developer(2L, "Bob", "bob@example.com");
        Skill springSkill = new Skill("Spring Boot", "General");
        springSkill.setSkillId(1L);

        CreateProjectRequestDTO request = new CreateProjectRequestDTO();
        request.setTitle("DevConnect");
        request.setDescription("Collaboration API");
        request.setOwnerId(1L);
        request.setSkills(List.of("Spring Boot"));
        request.setMembers(List.of(new ProjectMemberRequestDTO(2L, MemberRole.CONTRIBUTOR)));

        when(developerRepository.findById(1L)).thenReturn(Optional.of(owner));
        when(developerRepository.findById(2L)).thenReturn(Optional.of(contributor));
        when(projectRepository.existsByTitleIgnoreCaseAndOwnerDeveloperId("DevConnect", 1L))
                .thenReturn(false);
        when(skillRepository.findByNameIgnoreCase("Spring Boot")).thenReturn(Optional.of(springSkill));
        when(projectRepository.save(any(Project.class))).thenAnswer(inv -> {
            Project p = inv.getArgument(0);
            p.setProjectId(10L);
            return p;
        });

        ProjectResponseDTO response = projectService.createProject(request);

        assertEquals(10L, response.getProjectId());
        assertEquals(ProjectStatus.OPEN, response.getStatus());
        assertEquals(1L, response.getOwnerId());
        assertEquals(1, response.getSkills().size());
        assertEquals(1, response.getMembers().size());
        assertEquals(2L, response.getMembers().get(0).getDeveloperId());
    }

    @Test
    void patchProjectAndMemberPreservation_behaviors() {
        Developer owner = new Developer(1L, "Alice", "alice@example.com");
        Developer contributor = new Developer(2L, "Bob", "bob@example.com");
        Skill springSkill = new Skill("Spring Boot", "General");
        springSkill.setSkillId(1L);

        Project project = new Project();
        project.setProjectId(10L);
        project.setTitle("DevConnect");
        project.setDescription("Initial");
        project.setStatus(ProjectStatus.OPEN);
        project.setOwner(owner);
        project.setSkills(List.of(springSkill));

        ProjectMember existingMember = new ProjectMember();
        existingMember.setId(50L);
        existingMember.setProject(project);
        existingMember.setDeveloper(contributor);
        existingMember.setMemberRole(MemberRole.CONTRIBUTOR);
        project.setMembers(List.of(existingMember));

        when(projectRepository.findById(10L)).thenReturn(Optional.of(project));
        when(projectRepository.existsByTitleIgnoreCaseAndOwnerDeveloperIdAndProjectIdNot("DevConnect", 1L, 10L))
                .thenReturn(false);
        when(projectRepository.save(any(Project.class))).thenAnswer(inv -> inv.getArgument(0));

        // Omitted skills & members remain unchanged when patching status
        PatchProjectRequestDTO patch = new PatchProjectRequestDTO();
        patch.setStatus(ProjectStatus.IN_PROGRESS);
        ProjectResponseDTO updated = projectService.updateProject(10L, patch);
        assertEquals(ProjectStatus.IN_PROGRESS, updated.getStatus());
        assertEquals("DevConnect", updated.getTitle());
        assertEquals(1, updated.getSkills().size());
        assertEquals(1, updated.getMembers().size());

        // Updating role of existing member preserves ProjectMember.id
        PatchProjectRequestDTO promoteMember = new PatchProjectRequestDTO();
        promoteMember.setMembers(List.of(new ProjectMemberRequestDTO(2L, MemberRole.ADMIN)));
        ProjectResponseDTO promoted = projectService.updateProject(10L, promoteMember);
        assertEquals(1, promoted.getMembers().size());
        assertEquals(MemberRole.ADMIN, promoted.getMembers().get(0).getMemberRole());
        assertEquals(50L, project.getMembers().get(0).getId());

        // Explicit null skills clears skills collection
        PatchProjectRequestDTO clearSkills = new PatchProjectRequestDTO();
        clearSkills.setSkills(null);
        ProjectResponseDTO cleared = projectService.updateProject(10L, clearSkills);
        assertTrue(cleared.getSkills().isEmpty());

        // Explicit null on required field throws BadRequestException
        PatchProjectRequestDTO nullTitle = new PatchProjectRequestDTO();
        nullTitle.setTitle(null);
        assertThrows(BadRequestException.class, () -> projectService.updateProject(10L, nullTitle));

        when(developerRepository.existsById(1L)).thenReturn(true);
        when(projectRepository.findProjectsByDeveloperId(1L)).thenReturn(List.of(project));
        List<ProjectSummaryResponseDTO> devProjects = projectService.getProjectsByDeveloperId(1L);
        assertEquals(1, devProjects.size());
        assertEquals("DevConnect", devProjects.get(0).getTitle());

        when(developerRepository.existsById(99L)).thenReturn(false);
        assertThrows(ResourceNotFoundException.class, () -> projectService.getProjectsByDeveloperId(99L));

        when(projectRepository.existsByTitleIgnoreCaseAndOwnerDeveloperIdAndProjectIdNot("Taken", 1L, 10L))
                .thenReturn(true);
        PatchProjectRequestDTO conflictPatch = new PatchProjectRequestDTO();
        conflictPatch.setTitle("Taken");
        assertThrows(DuplicateResourceException.class, () -> projectService.updateProject(10L, conflictPatch));
    }
}
