package com.devconnect.DevConnect.service;

import com.devconnect.DevConnect.dto.developer.*;
import com.devconnect.DevConnect.exception.BadRequestException;
import com.devconnect.DevConnect.exception.DuplicateResourceException;
import com.devconnect.DevConnect.exception.ResourceNotFoundException;
import com.devconnect.DevConnect.mapper.DeveloperMapper;
import com.devconnect.DevConnect.mapper.SkillMapper;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.SkillRepository;
import com.devconnect.DevConnect.service.Impl.DeveloperServiceImpl;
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
class DeveloperServiceImplTest {

    @Mock
    private DeveloperRepository developerRepository;

    @Mock
    private SkillRepository skillRepository;

    private DeveloperServiceImpl developerService;

    @BeforeEach
    void setUp() {
        SkillMapper skillMapper = new SkillMapper();
        SkillResolver skillResolver = new SkillResolver(skillRepository);
        DeveloperMapper developerMapper = new DeveloperMapper(skillMapper);
        developerService = new DeveloperServiceImpl(
                developerRepository,
                skillResolver,
                developerMapper,
                skillMapper
        );
    }

    @Test
    void addDeveloper_mapsDtoAndResolvesSkills() {
        CreateDeveloperRequestDTO request = new CreateDeveloperRequestDTO(
                "Alice", "alice@example.com", "+1-555-111-2222",
                "Java dev", 5, "alice", "https://linkedin.com/in/alice"
        );
        request.setCity("Bengaluru");
        request.setSkills(List.of("Java", "java"));

        Skill javaSkill = new Skill("Java", "General");
        javaSkill.setSkillId(1L);

        when(developerRepository.existsByEmailIgnoreCase("alice@example.com")).thenReturn(false);
        when(developerRepository.existsByPhoneNumber("+1-555-111-2222")).thenReturn(false);
        when(developerRepository.findByLinkedInURL("https://linkedin.com/in/alice"))
                .thenReturn(Optional.empty());
        when(developerRepository.findByGithubInURL("alice"))
                .thenReturn(Optional.empty());
        when(skillRepository.findByNameIgnoreCase("Java")).thenReturn(Optional.of(javaSkill));
        when(developerRepository.save(any(Developer.class))).thenAnswer(inv -> {
            Developer d = inv.getArgument(0);
            d.setDeveloperId(1L);
            return d;
        });

        DeveloperResponseDTO response = developerService.addDeveloper(request);

        assertEquals(1L, response.getDeveloperId());
        assertEquals("Alice", response.getName());
        assertEquals("Bengaluru", response.getCity());
        assertEquals(5.0, response.getYearsOfExperience());
        assertEquals(1, response.getSkills().size());
        assertEquals("Java", response.getSkills().get(0).getName());

        when(developerRepository.existsByEmailIgnoreCase("alice@example.com")).thenReturn(true);
        assertThrows(DuplicateResourceException.class, () -> developerService.addDeveloper(request));
    }

    @Test
    void replaceAndPatchDeveloper_handlesOmittedVsExplicitNullAndConflicts() {
        Developer existing = new Developer(1L, "Alice", "alice@example.com", "+1-555-111-2222");
        existing.setBio("Old bio");
        existing.setCity("Mumbai");
        existing.setYearsOfExperience(3.0);

        when(developerRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(developerRepository.existsByEmailIgnoreCaseAndDeveloperIdNot("alice.new@example.com", 1L))
                .thenReturn(false);
        when(developerRepository.existsByPhoneNumberAndDeveloperIdNot("+1-555-999-8888", 1L))
                .thenReturn(false);
        when(developerRepository.save(any(Developer.class))).thenAnswer(inv -> inv.getArgument(0));

        // PUT replaces all fields, clearing omitted optional city while preserving developerId
        UpdateDeveloperRequestDTO putRequest = new UpdateDeveloperRequestDTO();
        putRequest.setName("Alice Updated");
        putRequest.setEmail("alice.new@example.com");
        putRequest.setPhoneNumber("+1-555-999-8888");
        putRequest.setBio("New bio");
        putRequest.setYearsOfExperience(6);

        DeveloperResponseDTO putResult = developerService.replaceDeveloper(1L, putRequest);
        assertEquals(1L, putResult.getDeveloperId());
        assertEquals("Alice Updated", putResult.getName());
        assertEquals(6.0, putResult.getYearsOfExperience());
        assertNull(putResult.getCity());

        // PATCH updates only provided field, leaves omitted fields unchanged
        PatchDeveloperRequestDTO patchCity = new PatchDeveloperRequestDTO();
        patchCity.setCity("Pune");
        DeveloperResponseDTO patchResult = developerService.updateDeveloper(1L, patchCity);
        assertEquals("Pune", patchResult.getCity());
        assertEquals("Alice Updated", patchResult.getName());

        // PATCH explicit null on optional field clears it
        PatchDeveloperRequestDTO clearCity = new PatchDeveloperRequestDTO();
        clearCity.setCity(null);
        DeveloperResponseDTO clearedResult = developerService.updateDeveloper(1L, clearCity);
        assertNull(clearedResult.getCity());

        // PATCH explicit null on required field throws BadRequestException
        PatchDeveloperRequestDTO nullName = new PatchDeveloperRequestDTO();
        nullName.setName(null);
        assertThrows(BadRequestException.class, () -> developerService.updateDeveloper(1L, nullName));

        // PATCH duplicate email throws DuplicateResourceException
        when(developerRepository.existsByEmailIgnoreCaseAndDeveloperIdNot("taken@example.com", 1L))
                .thenReturn(true);
        PatchDeveloperRequestDTO conflictPatch = new PatchDeveloperRequestDTO();
        conflictPatch.setEmail("taken@example.com");
        assertThrows(DuplicateResourceException.class,
                () -> developerService.updateDeveloper(1L, conflictPatch));

        when(developerRepository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> developerService.getDeveloperByID(99L));
    }
}
