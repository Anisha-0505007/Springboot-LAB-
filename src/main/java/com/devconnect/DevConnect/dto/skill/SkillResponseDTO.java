package com.devconnect.DevConnect.dto.skill;

public class SkillResponseDTO {

    private Long skillId;
    private String name;
    private String category;

    public SkillResponseDTO() {
    }

    public SkillResponseDTO(Long skillId, String name, String category) {
        this.skillId = skillId;
        this.name = name;
        this.category = category;
    }

    public Long getSkillId() {
        return skillId;
    }

    public void setSkillId(Long skillId) {
        this.skillId = skillId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }
}
