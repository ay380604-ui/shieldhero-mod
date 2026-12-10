package com.shieldhero.mod.client.skill;

public enum SkillType {
    SKILL_A("Shield Guard"),
    SKILL_B("Flame Burst"),
    SKILL_C("Soul Recovery"),
    SKILL_D("Wrath Pulse");

    private final String displayName;

    SkillType(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
