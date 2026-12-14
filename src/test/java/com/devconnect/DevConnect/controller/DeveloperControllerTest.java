package com.devconnect.DevConnect.controller;

import com.devconnect.DevConnect.dto.developer.*;
import com.devconnect.DevConnect.dto.project.ProjectSummaryResponseDTO;
import com.devconnect.DevConnect.dto.skill.SkillResponseDTO;
import com.devconnect.DevConnect.exception.BadRequestException;
import com.devconnect.DevConnect.exception.DuplicateResourceException;
import com.devconnect.DevConnect.exception.GlobalExceptionHandler;
import com.devconnect.DevConnect.exception.ResourceNotFoundException;
import com.devconnect.DevConnect.model.ProjectStatus;
import com.devconnect.DevConnect.service.DeveloperService;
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
class DeveloperControllerTest {

    @Mock
    private DeveloperService developerService;

    @Mock
    private ProjectService projectService;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        DeveloperController controller = new DeveloperController(developerService, projectService);
        LocalValidatorFactoryBean validator = new LocalValidatorFactoryBean();
        validator.afterPropertiesSet();

        mockMvc = MockMvcBuilders.standaloneSetup(controller)
                .setControllerAdvice(new GlobalExceptionHandler())
                .setValidator(validator)
                .build();
    }

    private DeveloperResponseDTO sampleDeveloper(Long id) {
        return new DeveloperResponseDTO(
                id,
                "Alice Johnson",
                "alice@example.com",
                "+1-555-123-4567",
                "Backend Java developer",
                "Bengaluru",
                "https://linkedin.com/in/alice",
                "alice-dev",
                4.0,
                List.of(new SkillResponseDTO(1L, "Java", "General")),
                LocalDateTime.now(),
                LocalDateTime.now()
        );
    }

    private DeveloperSummaryResponseDTO sampleDeveloperSummary(Long id) {
        return new DeveloperSummaryResponseDTO(
                id,
                "Alice Johnson",
                "alice@example.com",
                "Bengaluru",
                4.0,
                List.of(new SkillResponseDTO(1L, "Java", "General"))
        );
    }

    @Test
    void addDeveloper_validRequest_returnsCreated() throws Exception {
        when(developerService.addDeveloper(any(CreateDeveloperRequestDTO.class)))
                .thenReturn(sampleDeveloper(1L));

        String body = """
                {
                  "name": "Alice Johnson",
                  "email": "alice@example.com",
                  "phoneNumber": "+1-555-123-4567",
                  "bio": "Backend Java developer",
                  "city": "Bengaluru",
                  "yearsOfExperience": 4,
                  "gitHubUrl": "alice-dev",
                  "linkedInUrl": "https://linkedin.com/in/alice",
                  "skills": ["Java"]
                }
                """;

        mockMvc.perform(post("/api/v1/developers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.developerId").value(1))
                .andExpect(jsonPath("$.name").value("Alice Johnson"))
                .andExpect(jsonPath("$.skills[0].name").value("Java"));
    }

    @Test
    void addDeveloper_invalidRequest_returnsBadRequest() throws Exception {
        String body = """
                {
                  "name": "",
                  "email": "not-an-email",
                  "phoneNumber": "abc",
                  "bio": "",
                  "yearsOfExperience": -1
                }
                """;

        mockMvc.perform(post("/api/v1/developers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.name").exists())
                .andExpect(jsonPath("$.errors.email").exists());
    }

    @Test
    void addDeveloper_duplicate_returnsConflict() throws Exception {
        when(developerService.addDeveloper(any(CreateDeveloperRequestDTO.class)))
                .thenThrow(new DuplicateResourceException("Developer already exists"));

        String body = """
                {
                  "name": "Alice Johnson",
                  "email": "alice@example.com",
                  "phoneNumber": "+1-555-123-4567",
                  "bio": "Backend Java developer",
                  "yearsOfExperience": 4
                }
                """;

        mockMvc.perform(post("/api/v1/developers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isConflict());
    }

    @Test
    void getAllDevelopers_returnsSummaryListOrNoContent() throws Exception {
        when(developerService.getAllDevelopers()).thenReturn(List.of(sampleDeveloperSummary(1L)));

        mockMvc.perform(get("/api/v1/developers"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].developerId").value(1))
                .andExpect(jsonPath("$[0].bio").doesNotExist());

        when(developerService.getAllDevelopers()).thenReturn(List.of());

        mockMvc.perform(get("/api/v1/developers"))
                .andExpect(status().isNoContent());
    }

    @Test
    void getDeveloperById_foundAndNotFound() throws Exception {
        when(developerService.getDeveloperByID(1L)).thenReturn(sampleDeveloper(1L));

        mockMvc.perform(get("/api/v1/developers/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("alice@example.com"));

        when(developerService.getDeveloperByID(99L))
                .thenThrow(new ResourceNotFoundException("Developer not found"));

        mockMvc.perform(get("/api/v1/developers/99"))
                .andExpect(status().isNotFound());
    }

    @Test
    void replaceDeveloper_validAndConflict() throws Exception {
        when(developerService.replaceDeveloper(eq(1L), any(UpdateDeveloperRequestDTO.class)))
                .thenReturn(sampleDeveloper(1L));

        String body = """
                {
                  "name": "Alice Johnson",
                  "email": "alice@example.com",
                  "phoneNumber": "+1-555-123-4567",
                  "bio": "Backend Java developer",
                  "yearsOfExperience": 4,
                  "skills": ["Java"]
                }
                """;

        mockMvc.perform(put("/api/v1/developers/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.developerId").value(1));
    }

    @Test
    void patchDeveloper_tracksExplicitNullVsOmittedFields() throws Exception {
        when(developerService.updateDeveloper(eq(1L), any(PatchDeveloperRequestDTO.class)))
                .thenReturn(sampleDeveloper(1L));

        mockMvc.perform(patch("/api/v1/developers/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"city\":null,\"bio\":\"Updated bio\"}"))
                .andExpect(status().isOk());

        ArgumentCaptor<PatchDeveloperRequestDTO> captor = ArgumentCaptor.forClass(PatchDeveloperRequestDTO.class);
        verify(developerService).updateDeveloper(eq(1L), captor.capture());

        PatchDeveloperRequestDTO captured = captor.getValue();
        assertTrue(captured.isCityProvided());
        assertNull(captured.getCity());
        assertTrue(captured.isBioProvided());
        assertFalse(captured.isNameProvided());
        assertFalse(captured.isEmailProvided());
    }

    @Test
    void patchDeveloper_notFound() throws Exception {
        when(developerService.updateDeveloper(eq(99L), any(PatchDeveloperRequestDTO.class)))
                .thenThrow(new ResourceNotFoundException("Not found"));

        mockMvc.perform(patch("/api/v1/developers/99")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"city\":\"Delhi\"}"))
                .andExpect(status().isNotFound());
    }

    @Test
    void searchDevelopersBySkill_returnsMatchesAndBadRequestOnBlank() throws Exception {
        when(developerService.getDevelopersBySkill("Java", null))
                .thenReturn(List.of(sampleDeveloperSummary(1L)));

        mockMvc.perform(get("/api/v1/developers/search").param("skill", "Java"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Alice Johnson"));

        when(developerService.getDevelopersBySkill("Kotlin", null)).thenReturn(List.of());
        mockMvc.perform(get("/api/v1/developers/search").param("skill", "Kotlin"))
                .andExpect(status().isNoContent());

        when(developerService.getDevelopersBySkill(" ", null))
                .thenThrow(new BadRequestException("Skill parameter must not be blank"));

        mockMvc.perform(get("/api/v1/developers/search").param("skill", " "))
                .andExpect(status().isBadRequest());
    }

    @Test
    void getProjectsByDeveloperId_returnsProjectSummariesAndNotFound() throws Exception {
        ProjectSummaryResponseDTO project = new ProjectSummaryResponseDTO(
                10L, "DevConnect", ProjectStatus.OPEN,
                1L, "Alice Johnson",
                List.of(), 2, LocalDateTime.now()
        );
        when(projectService.getProjectsByDeveloperId(1L)).thenReturn(List.of(project));

        mockMvc.perform(get("/api/v1/developers/1/projects"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].projectId").value(10))
                .andExpect(jsonPath("$[0].title").value("DevConnect"))
                .andExpect(jsonPath("$[0].memberCount").value(2));

        when(projectService.getProjectsByDeveloperId(99L))
                .thenThrow(new ResourceNotFoundException("Developer not found"));

        mockMvc.perform(get("/api/v1/developers/99/projects"))
                .andExpect(status().isNotFound());
    }
}
