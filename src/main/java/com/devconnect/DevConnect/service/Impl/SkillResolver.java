package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.repository.SkillRepository;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Component
public class SkillResolver {

    private static final String DEFAULT_CATEGORY = "General";

    private final SkillRepository skillRepository;

    public SkillResolver(SkillRepository skillRepository) {
        this.skillRepository = skillRepository;
    }

    /**
     * Resolves skill names case-insensitively through SkillRepository,
     * persisting new Skill entities when not already present.
     */
    public List<Skill> resolveSkills(List<String> skillNames) {
        if (skillNames == null || skillNames.isEmpty()) {
            return new ArrayList<>();
        }

        Map<String, String> uniqueNames = new LinkedHashMap<>();
        for (String rawName : skillNames) {
            if (rawName != null && !rawName.trim().isEmpty()) {
                String trimmed = rawName.trim();
                uniqueNames.putIfAbsent(trimmed.toLowerCase(), trimmed);
            }
        }

        List<Skill> resolved = new ArrayList<>();
        for (String name : uniqueNames.values()) {
            Skill skill = skillRepository.findByNameIgnoreCase(name)
                    .orElseGet(() -> skillRepository.save(new Skill(name, DEFAULT_CATEGORY)));
            resolved.add(skill);
        }
        return resolved;
    }
}
