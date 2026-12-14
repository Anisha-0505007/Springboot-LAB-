package com.devconnect.DevConnect.controller;

import com.devconnect.DevConnect.dto.project.*;
import com.devconnect.DevConnect.dto.skill.SkillResponseDTO;
import com.devconnect.DevConnect.exception.BadRequestException;
import com.devconnect.DevConnect.exception.DuplicateResourceException;
import com.devconnect.DevConnect.exception.GlobalExceptionHandler;
import com.devconnect.DevConnect.exception.ResourceNotFoundException;
import com.devconnect.DevConnect.model.MemberRole;
import com.devconnect.DevConnect.model.ProjectStatus;
import com.devconnect.DevConnect.service.ProjectService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class ProjectControllerTest {

    @Mock
    private ProjectService projectService;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        ProjectController controller = new ProjectController(projectService);
        LocalValidatorFactoryBean validator = new LocalValidatorFactoryBean();
        validator.afterPropertiesSet();

        mockMvc = MockMvcBuilders.standaloneSetup(controller)
                .setControllerAdvice(new GlobalExceptionHandler())
                .setValidator(validator)
                .build();
    }

    private ProjectResponseDTO sampleProject(Long id) {
        return new ProjectResponseDTO(
                id,
                "DevConnect Platform",
                "Developer collaboration backend",
                ProjectStatus.OPEN,
                1L,
                "Alice Johnson",
                "alice@example.com",
                List.of(new SkillResponseDTO(1L, "Spring Boot", "General")),
                List.of(new ProjectMemberResponseDTO(2L, "Bob", "bob@example.com", MemberRole.CONTRIBUTOR, LocalDateTime.now())),
                LocalDateTime.now(),
                LocalDateTime.now()
        );
    }

    private ProjectSummaryResponseDTO sampleProjectSummary(Long id) {
        return new ProjectSummaryResponseDTO(
                id,
                "DevConnect Platform",
                ProjectStatus.OPEN,
                1L,
                "Alice Johnson",
                List.of(new SkillResponseDTO(1L, "Spring Boot", "General")),
                1,
                LocalDateTime.now()
        );
    }

    @Test
    void createProject_validRequest_returnsCreated() throws Exception {
        when(projectService.createProject(any(CreateProjectRequestDTO.class)))
                .thenReturn(sampleProject(10L));

        String body = """
                {
                  "title": "DevConnect Platform",
                  "description": "Developer collaboration backend",
                  "status": "OPEN",
                  "ownerId": 1,
                  "skills": ["Spring Boot"]
                }
                """;

        mockMvc.perform(post("/api/v1/projects")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.projectId").value(10))
                .andExpect(jsonPath("$.title").value("DevConnect Platform"))
                .andExpect(jsonPath("$.skills[0].name").value("Spring Boot"));
    }

    @Test
    void createProject_invalidOrMissingOwnerOrConflict() throws Exception {
        mockMvc.perform(post("/api/v1/projects")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"\",\"description\":\"\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.title").exists())
                .andExpect(jsonPath("$.errors.ownerId").exists());

        when(projectService.createProject(any(CreateProjectRequestDTO.class)))
                .thenThrow(new ResourceNotFoundException("Owner not found"));

        String validBody = """
                {
                  "title": "DevConnect Platform",
                  "description": "Developer collaboration backend",
                  "ownerId": 99
                }
                """;

        mockMvc.perform(post("/api/v1/projects")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validBody))
                .andExpect(status().isNotFound());

        when(projectService.createProject(any(CreateProjectRequestDTO.class)))
                .thenThrow(new DuplicateResourceException("Duplicate title"));

        mockMvc.perform(post("/api/v1/projects")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validBody))
                .andExpect(status().isConflict());
    }

    @Test
    void getAllProjects_returnsSummaryListAndNoContent() throws Exception {
        when(projectService.getAllProjects()).thenReturn(List.of(sampleProjectSummary(10L)));

        mockMvc.perform(get("/api/v1/projects"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].projectId").value(10))
                .andExpect(jsonPath("$[0].memberCount").value(1))
                .andExpect(jsonPath("$[0].description").doesNotExist());

        when(projectService.getAllProjects()).thenReturn(List.of());

        mockMvc.perform(get("/api/v1/projects"))
                .andExpect(status().isNoContent());
    }

    @Test
    void getProjectById_foundAndNotFound() throws Exception {
        when(projectService.getProjectById(10L)).thenReturn(sampleProject(10L));

        mockMvc.perform(get("/api/v1/projects/10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ownerId").value(1));

        when(projectService.getProjectById(99L))
                .thenThrow(new ResourceNotFoundException("Project not found"));

        mockMvc.perform(get("/api/v1/projects/99"))
                .andExpect(status().isNotFound());
    }

    @Test
    void replaceProject_validAndInvalid() throws Exception {
        when(projectService.replaceProject(eq(10L), any(UpdateProjectRequestDTO.class)))
                .thenReturn(sampleProject(10L));

        String body = """
                {
                  "title": "DevConnect Platform",
                  "description": "Updated description",
                  "status": "IN_PROGRESS",
                  "ownerId": 1,
                  "skills": ["Spring Boot"]
                }
                """;

        mockMvc.perform(put("/api/v1/projects/10")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.projectId").value(10));

        mockMvc.perform(put("/api/v1/projects/10")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"A\",\"description\":\"desc\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void patchProject_tracksExplicitNullVsOmittedFields() throws Exception {
        when(projectService.updateProject(eq(10L), any(PatchProjectRequestDTO.class)))
                .thenReturn(sampleProject(10L));

        mockMvc.perform(patch("/api/v1/projects/10")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"skills\":null,\"status\":\"COMPLETED\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.projectId").value(10));

        ArgumentCaptor<PatchProjectRequestDTO> captor = ArgumentCaptor.forClass(PatchProjectRequestDTO.class);
        verify(projectService).updateProject(eq(10L), captor.capture());

        PatchProjectRequestDTO captured = captor.getValue();
        assertTrue(captured.isSkillsProvided());
        assertNull(captured.getSkills());
        assertTrue(captured.isStatusProvided());
        assertFalse(captured.isTitleProvided());
        assertFalse(captured.isMembersProvided());
    }

    @Test
    void patchProject_notFound() throws Exception {
        when(projectService.updateProject(eq(99L), any(PatchProjectRequestDTO.class)))
                .thenThrow(new ResourceNotFoundException("Project not found"));

        mockMvc.perform(patch("/api/v1/projects/99")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"COMPLETED\"}"))
                .andExpect(status().isNotFound());
    }

    @Test
    void searchProjectsBySkill_returnsResultsAndBadRequestOnBlank() throws Exception {
        when(projectService.getProjectsBySkill("Spring Boot"))
                .thenReturn(List.of(sampleProjectSummary(10L)));

        mockMvc.perform(get("/api/v1/projects/search").param("skill", "Spring Boot"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].projectId").value(10));

        when(projectService.getProjectsBySkill("Kotlin")).thenReturn(List.of());
        mockMvc.perform(get("/api/v1/projects/search").param("skill", "Kotlin"))
                .andExpect(status().isNoContent());

        when(projectService.getProjectsBySkill(""))
                .thenThrow(new BadRequestException("Skill parameter must not be blank"));

        mockMvc.perform(get("/api/v1/projects/search").param("skill", ""))
                .andExpect(status().isBadRequest());
    }

    @Test
    void getProjectsByDeveloperId_returnsResultsAndNotFound() throws Exception {
        when(projectService.getProjectsByDeveloperId(1L))
                .thenReturn(List.of(sampleProjectSummary(10L)));

        mockMvc.perform(get("/api/v1/projects/developer/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].ownerId").value(1));

        when(projectService.getProjectsByDeveloperId(99L))
                .thenThrow(new ResourceNotFoundException("Developer not found"));

        mockMvc.perform(get("/api/v1/projects/developer/99"))
                .andExpect(status().isNotFound());
    }
}
