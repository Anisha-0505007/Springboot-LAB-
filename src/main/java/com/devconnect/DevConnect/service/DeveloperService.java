package com.devconnect.DevConnect.service;

import com.devconnect.DevConnect.dto.developer.*;

import java.util.List;

public interface DeveloperService {

    List<DeveloperSummaryResponseDTO> getAllDevelopers();

    DeveloperResponseDTO getDeveloperByID(Long developerId);

    List<DeveloperSummaryResponseDTO> getDevelopersBySkill(String skill, String name);

    DeveloperResponseDTO addDeveloper(CreateDeveloperRequestDTO requestDTO);

    DeveloperResponseDTO replaceDeveloper(Long developerId, UpdateDeveloperRequestDTO requestDTO);

    DeveloperResponseDTO updateDeveloper(Long developerId, PatchDeveloperRequestDTO requestDTO);
}
