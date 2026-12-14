package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.dto.developer.*;
import com.devconnect.DevConnect.exception.BadRequestException;
import com.devconnect.DevConnect.exception.DuplicateResourceException;
import com.devconnect.DevConnect.exception.ResourceNotFoundException;
import com.devconnect.DevConnect.mapper.DeveloperMapper;
import com.devconnect.DevConnect.mapper.SkillMapper;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.service.DeveloperService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class DeveloperServiceImpl implements DeveloperService {

    private final DeveloperRepository developerRepository;
    private final SkillResolver skillResolver;
    private final DeveloperMapper developerMapper;
    private final SkillMapper skillMapper;

    public DeveloperServiceImpl(
            DeveloperRepository developerRepository,
            SkillResolver skillResolver,
            DeveloperMapper developerMapper,
            SkillMapper skillMapper) {
        this.developerRepository = developerRepository;
        this.skillResolver = skillResolver;
        this.developerMapper = developerMapper;
        this.skillMapper = skillMapper;
    }

    @Override
    @Transactional(readOnly = true)
    public List<DeveloperSummaryResponseDTO> getAllDevelopers() {
        return developerRepository.findAll().stream()
                .map(developerMapper::toSummaryResponseDTO)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public DeveloperResponseDTO getDeveloperByID(Long developerId) {
        return developerMapper.toResponseDTO(findDeveloperOrThrow(developerId));
    }

    @Override
    @Transactional(readOnly = true)
    public List<DeveloperSummaryResponseDTO> getDevelopersBySkill(String skill, String name) {
        if (skill == null || skill.trim().isEmpty()) {
            throw new BadRequestException("Skill parameter must not be blank");
        }

        List<Developer> matchingDevelopers = developerRepository.findDevelopersBySkill(skill.trim());
        String normalizedName = skillMapper.normalizeBlankToNull(name);
        if (normalizedName != null) {
            String lowerName = normalizedName.toLowerCase();
            matchingDevelopers = matchingDevelopers.stream()
                    .filter(d -> d.getName() != null && d.getName().toLowerCase().contains(lowerName))
                    .toList();
        }

        return matchingDevelopers.stream()
                .map(developerMapper::toSummaryResponseDTO)
                .toList();
    }

    @Override
    @Transactional
    public DeveloperResponseDTO addDeveloper(CreateDeveloperRequestDTO requestDTO) {
        String email = requestDTO.getEmail().trim();
        String phoneNumber = requestDTO.getPhoneNumber().trim();
        String linkedInUrl = skillMapper.normalizeBlankToNull(requestDTO.getLinkedInUrl());
        String gitHubUrl = skillMapper.normalizeBlankToNull(requestDTO.getGitHubUrl());

        validateUniqueFieldsForCreate(email, phoneNumber, linkedInUrl, gitHubUrl);

        List<Skill> resolvedSkills = skillResolver.resolveSkills(requestDTO.getSkills());
        Developer developer = developerMapper.toEntity(requestDTO, resolvedSkills);

        Developer savedDeveloper = developerRepository.save(developer);
        return developerMapper.toResponseDTO(savedDeveloper);
    }

    @Override
    @Transactional
    public DeveloperResponseDTO replaceDeveloper(Long developerId, UpdateDeveloperRequestDTO requestDTO) {
        Developer existing = findDeveloperOrThrow(developerId);

        String email = requestDTO.getEmail().trim();
        String phoneNumber = requestDTO.getPhoneNumber().trim();
        String linkedInUrl = skillMapper.normalizeBlankToNull(requestDTO.getLinkedInUrl());
        String gitHubUrl = skillMapper.normalizeBlankToNull(requestDTO.getGitHubUrl());

        validateUniqueFieldsForUpdate(developerId, email, phoneNumber, linkedInUrl, gitHubUrl);

        List<Skill> resolvedSkills = skillResolver.resolveSkills(requestDTO.getSkills());
        developerMapper.applyFullUpdate(existing, requestDTO, resolvedSkills);

        Developer savedDeveloper = developerRepository.save(existing);
        return developerMapper.toResponseDTO(savedDeveloper);
    }

    @Override
    @Transactional
    public DeveloperResponseDTO updateDeveloper(Long developerId, PatchDeveloperRequestDTO requestDTO) {
        Developer existing = findDeveloperOrThrow(developerId);

        if (requestDTO.isNameProvided()) {
            existing.setName(requireNonBlank(requestDTO.getName(), "Name must not be null or blank"));
        }

        if (requestDTO.isEmailProvided()) {
            String email = requireNonBlank(requestDTO.getEmail(), "Email must not be null or blank");
            if (developerRepository.existsByEmailIgnoreCaseAndDeveloperIdNot(email, developerId)) {
                throw new DuplicateResourceException("Another developer with this email already exists");
            }
            existing.setEmail(email);
        }

        if (requestDTO.isPhoneNumberProvided()) {
            String phoneNumber = requireNonBlank(requestDTO.getPhoneNumber(), "Phone number must not be null or blank");
            if (developerRepository.existsByPhoneNumberAndDeveloperIdNot(phoneNumber, developerId)) {
                throw new DuplicateResourceException("Another developer with this phone number already exists");
            }
            existing.setPhoneNumber(phoneNumber);
        }

        if (requestDTO.isBioProvided()) {
            existing.setBio(requireNonBlank(requestDTO.getBio(), "Bio must not be null or blank"));
        }

        if (requestDTO.isCityProvided()) {
            existing.setCity(skillMapper.normalizeBlankToNull(requestDTO.getCity()));
        }

        if (requestDTO.isYearsOfExperienceProvided()) {
            if (requestDTO.getYearsOfExperience() == null) {
                throw new BadRequestException("Years of experience must not be null");
            }
            existing.setYearsOfExperience(requestDTO.getYearsOfExperience().doubleValue());
        }

        if (requestDTO.isLinkedInUrlProvided()) {
            String linkedInUrl = skillMapper.normalizeBlankToNull(requestDTO.getLinkedInUrl());
            if (linkedInUrl != null && developerRepository.existsByLinkedInURLAndDeveloperIdNot(linkedInUrl, developerId)) {
                throw new DuplicateResourceException("Another developer with this LinkedIn URL already exists");
            }
            existing.setLinkedInURL(linkedInUrl);
        }

        if (requestDTO.isGitHubUrlProvided()) {
            String gitHubUrl = skillMapper.normalizeBlankToNull(requestDTO.getGitHubUrl());
            if (gitHubUrl != null && developerRepository.existsByGithubInURLAndDeveloperIdNot(gitHubUrl, developerId)) {
                throw new DuplicateResourceException("Another developer with this GitHub URL already exists");
            }
            existing.setGithubInURL(gitHubUrl);
        }

        if (requestDTO.isSkillsProvided()) {
            existing.setSkills(skillResolver.resolveSkills(requestDTO.getSkills()));
        }

        Developer savedDeveloper = developerRepository.save(existing);
        return developerMapper.toResponseDTO(savedDeveloper);
    }

    private Developer findDeveloperOrThrow(Long developerId) {
        return developerRepository.findById(developerId)
                .orElseThrow(() -> new ResourceNotFoundException("Developer not found with id: " + developerId));
    }

    private void validateUniqueFieldsForCreate(
            String email,
            String phoneNumber,
            String linkedInUrl,
            String gitHubUrl) {
        if (developerRepository.existsByEmailIgnoreCase(email)) {
            throw new DuplicateResourceException("Developer with this email already exists");
        }
        if (developerRepository.existsByPhoneNumber(phoneNumber)) {
            throw new DuplicateResourceException("Developer with this phone number already exists");
        }
        if (linkedInUrl != null && developerRepository.findByLinkedInURL(linkedInUrl).isPresent()) {
            throw new DuplicateResourceException("Developer with this LinkedIn URL already exists");
        }
        if (gitHubUrl != null && developerRepository.findByGithubInURL(gitHubUrl).isPresent()) {
            throw new DuplicateResourceException("Developer with this GitHub URL already exists");
        }
    }

    private void validateUniqueFieldsForUpdate(
            Long developerId,
            String email,
            String phoneNumber,
            String linkedInUrl,
            String gitHubUrl) {
        if (developerRepository.existsByEmailIgnoreCaseAndDeveloperIdNot(email, developerId)) {
            throw new DuplicateResourceException("Another developer with this email already exists");
        }
        if (developerRepository.existsByPhoneNumberAndDeveloperIdNot(phoneNumber, developerId)) {
            throw new DuplicateResourceException("Another developer with this phone number already exists");
        }
        if (linkedInUrl != null && developerRepository.existsByLinkedInURLAndDeveloperIdNot(linkedInUrl, developerId)) {
            throw new DuplicateResourceException("Another developer with this LinkedIn URL already exists");
        }
        if (gitHubUrl != null && developerRepository.existsByGithubInURLAndDeveloperIdNot(gitHubUrl, developerId)) {
            throw new DuplicateResourceException("Another developer with this GitHub URL already exists");
        }
    }

    private String requireNonBlank(String value, String message) {
        if (value == null || value.trim().isEmpty()) {
            throw new BadRequestException(message);
        }
        return value.trim();
    }
}
