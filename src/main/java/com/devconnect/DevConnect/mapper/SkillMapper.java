package com.devconnect.DevConnect.mapper;

import com.devconnect.DevConnect.dto.skill.SkillResponseDTO;
import com.devconnect.DevConnect.model.Skill;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class SkillMapper {

    public SkillResponseDTO toResponseDTO(Skill skill) {
        if (skill == null) {
            return null;
        }
        return new SkillResponseDTO(
                skill.getSkillId(),
                skill.getName(),
                skill.getCategory()
        );
    }

    public List<SkillResponseDTO> toResponseDTOList(List<Skill> skills) {
        if (skills == null) {
            return List.of();
        }
        return skills.stream()
                .map(this::toResponseDTO)
                .toList();
    }

    public String normalizeBlankToNull(String value) {
        if (value == null || value.trim().isEmpty()) {
            return null;
        }
        return value.trim();
    }
}
