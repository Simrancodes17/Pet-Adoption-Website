package com.petadoption.model;

import java.io.Serializable;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Model representing an evaluated pet recommendation with
 * compatibility score, personality profile, size category, and match explanation.
 */
public class PetRecommendation implements Serializable, Comparable<PetRecommendation> {
    private static final long serialVersionUID = 1L;

    private Pet pet;
    private int compatibilityScore;          // 0 to 100
    private String compatibilityPercentage;  // e.g., "95%"
    private String matchReason;              // Human-readable explanation
    private String size;                     // Small, Medium, Large
    private String personality;              // Key temperament traits
    private String activityLevel;            // Low, Moderate, High
    private Map<String, Integer> scoreBreakdown; // Detailed category scores

    public PetRecommendation() {
        this.scoreBreakdown = new LinkedHashMap<>();
    }

    public PetRecommendation(Pet pet, int compatibilityScore, String matchReason,
                             String size, String personality, Map<String, Integer> scoreBreakdown) {
        this(pet, compatibilityScore, matchReason, size, personality, "Moderate", scoreBreakdown);
    }

    public PetRecommendation(Pet pet, int compatibilityScore, String matchReason,
                             String size, String personality, String activityLevel,
                             Map<String, Integer> scoreBreakdown) {
        this.pet = pet;
        this.compatibilityScore = Math.max(0, Math.min(100, compatibilityScore));
        this.compatibilityPercentage = this.compatibilityScore + "%";
        this.matchReason = matchReason;
        this.size = (size == null || size.isBlank()) ? "Medium" : size;
        this.personality = (personality == null || personality.isBlank()) ? "Friendly & Companionship-oriented" : personality;
        this.activityLevel = (activityLevel == null || activityLevel.isBlank()) ? "Moderate" : activityLevel;
        this.scoreBreakdown = (scoreBreakdown != null) ? scoreBreakdown : new LinkedHashMap<>();
    }

    public Pet getPet() {
        return pet;
    }

    public void setPet(Pet pet) {
        this.pet = pet;
    }

    public int getCompatibilityScore() {
        return compatibilityScore;
    }

    public void setCompatibilityScore(int compatibilityScore) {
        this.compatibilityScore = Math.max(0, Math.min(100, compatibilityScore));
        this.compatibilityPercentage = this.compatibilityScore + "%";
    }

    public String getCompatibilityPercentage() {
        return compatibilityPercentage;
    }

    public String getMatchReason() {
        return matchReason;
    }

    public void setMatchReason(String matchReason) {
        this.matchReason = matchReason;
    }

    public String getSize() {
        return size;
    }

    public void setSize(String size) {
        this.size = size;
    }

    public String getPersonality() {
        return personality;
    }

    public void setPersonality(String personality) {
        this.personality = personality;
    }

    public String getActivityLevel() {
        return activityLevel;
    }

    public void setActivityLevel(String activityLevel) {
        this.activityLevel = activityLevel;
    }

    public Map<String, Integer> getScoreBreakdown() {
        return scoreBreakdown;
    }

    public void setScoreBreakdown(Map<String, Integer> scoreBreakdown) {
        this.scoreBreakdown = scoreBreakdown;
    }

    @Override
    public int compareTo(PetRecommendation other) {
        // Sort descending by score; secondary sort by pet ID
        if (other == null) return -1;
        int scoreCmp = Integer.compare(other.compatibilityScore, this.compatibilityScore);
        if (scoreCmp != 0) return scoreCmp;
        if (this.pet != null && other.pet != null) {
            return Integer.compare(this.pet.getId(), other.pet.getId());
        }
        return 0;
    }
}
