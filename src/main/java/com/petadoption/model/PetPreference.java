package com.petadoption.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Set;

/**
 * Model representing user preferences captured from the
 * "Find Your Perfect Companion" questionnaire.
 */
public class PetPreference implements Serializable {
    private static final long serialVersionUID = 1L;

    public static final Set<String> VALID_PET_TYPES = Set.of("Dog", "Cat", "Rabbit", "Bird", "Any");
    public static final Set<String> VALID_LIVING_ARRANGEMENTS = Set.of("Apartment", "Independent House");
    public static final Set<String> VALID_AVAILABLE_TIMES = Set.of("1–2 hours", "1-2 hours", "3–5 hours", "3-5 hours", "More than 5 hours");
    public static final Set<String> VALID_PET_SIZES = Set.of("Small", "Medium", "Large", "Any");
    public static final Set<String> VALID_EXPERIENCES = Set.of("Yes", "No");
    public static final Set<String> VALID_ACTIVITY_LEVELS = Set.of("Low", "Moderate", "High");
    public static final Set<String> VALID_PET_AGES = Set.of("Baby", "Young", "Adult", "Any");

    // 1. Preferred pet type: Dog, Cat, Rabbit, Bird, Any
    private String petType;

    // 2. Living arrangement: Apartment, Independent House
    private String livingArrangement;

    // 3. Available time: 1–2 hours, 3–5 hours, More than 5 hours
    private String availableTime;

    // 4. Preferred pet size: Small, Medium, Large, Any
    private String petSize;

    // 5. Previous pet ownership experience: Yes, No
    private String experience;

    // 6. Activity level: Low, Moderate, High
    private String activityLevel;

    // 7. Preferred pet age: Baby, Young, Adult, Any
    private String petAge;

    public PetPreference() {
        // Sensible defaults
        this.petType = "Any";
        this.livingArrangement = "Apartment";
        this.availableTime = "3–5 hours";
        this.petSize = "Any";
        this.experience = "No";
        this.activityLevel = "Moderate";
        this.petAge = "Any";
    }

    public PetPreference(String petType, String livingArrangement, String availableTime,
                         String petSize, String experience, String activityLevel, String petAge) {
        this.petType = normalize(petType, "Any");
        this.livingArrangement = normalize(livingArrangement, "Apartment");
        this.availableTime = normalizeTime(availableTime, "3–5 hours");
        this.petSize = normalize(petSize, "Any");
        this.experience = normalize(experience, "No");
        this.activityLevel = normalize(activityLevel, "Moderate");
        this.petAge = normalize(petAge, "Any");
    }

    private String normalize(String val, String fallback) {
        return (val == null || val.isBlank()) ? fallback : val.trim();
    }

    private String normalizeTime(String val, String fallback) {
        if (val == null || val.isBlank()) {
            return fallback;
        }
        String trimmed = val.trim();
        if ("1-2 hours".equalsIgnoreCase(trimmed) || "1–2 hours".equalsIgnoreCase(trimmed)) {
            return "1–2 hours";
        }
        if ("3-5 hours".equalsIgnoreCase(trimmed) || "3–5 hours".equalsIgnoreCase(trimmed)) {
            return "3–5 hours";
        }
        if ("More than 5 hours".equalsIgnoreCase(trimmed)) {
            return "More than 5 hours";
        }
        return trimmed;
    }

    /**
     * Validates raw submitted form parameters against allowed questionnaire options.
     *
     * @return List of human-readable validation errors (empty if valid)
     */
    public static List<String> validateInputs(String petType, String livingArrangement, String availableTime,
                                              String petSize, String experience, String activityLevel, String petAge) {
        List<String> errors = new ArrayList<>();
        if (!matchesAnyIgnoreCase(petType, VALID_PET_TYPES)) {
            errors.add("Please select a valid preferred pet type (Dog, Cat, Rabbit, Bird, or Any).");
        }
        if (!matchesAnyIgnoreCase(livingArrangement, VALID_LIVING_ARRANGEMENTS)) {
            errors.add("Please select a valid living arrangement (Apartment or Independent House).");
        }
        if (!matchesAnyIgnoreCase(availableTime, VALID_AVAILABLE_TIMES)) {
            errors.add("Please select a valid daily available time (1–2 hours, 3–5 hours, or More than 5 hours).");
        }
        if (!matchesAnyIgnoreCase(petSize, VALID_PET_SIZES)) {
            errors.add("Please select a valid preferred pet size (Small, Medium, Large, or Any).");
        }
        if (!matchesAnyIgnoreCase(experience, VALID_EXPERIENCES)) {
            errors.add("Please indicate your previous pet ownership experience (Yes or No).");
        }
        if (!matchesAnyIgnoreCase(activityLevel, VALID_ACTIVITY_LEVELS)) {
            errors.add("Please select a valid activity level (Low, Moderate, or High).");
        }
        if (!matchesAnyIgnoreCase(petAge, VALID_PET_AGES)) {
            errors.add("Please select a valid preferred pet age (Baby, Young, Adult, or Any).");
        }
        return errors;
    }

    private static boolean matchesAnyIgnoreCase(String value, Set<String> allowed) {
        if (value == null || value.isBlank()) {
            return false;
        }
        String trimmed = value.trim();
        for (String opt : allowed) {
            if (opt.equalsIgnoreCase(trimmed)) {
                return true;
            }
        }
        return false;
    }

    public boolean isValid() {
        return petType != null && livingArrangement != null && availableTime != null &&
               petSize != null && experience != null && activityLevel != null && petAge != null;
    }

    // Getters and Setters
    public String getPetType() {
        return petType;
    }

    public void setPetType(String petType) {
        this.petType = normalize(petType, "Any");
    }

    public String getLivingArrangement() {
        return livingArrangement;
    }

    public void setLivingArrangement(String livingArrangement) {
        this.livingArrangement = normalize(livingArrangement, "Apartment");
    }

    public String getAvailableTime() {
        return availableTime;
    }

    public void setAvailableTime(String availableTime) {
        this.availableTime = normalizeTime(availableTime, "3–5 hours");
    }

    public String getPetSize() {
        return petSize;
    }

    public void setPetSize(String petSize) {
        this.petSize = normalize(petSize, "Any");
    }

    public String getExperience() {
        return experience;
    }

    public void setExperience(String experience) {
        this.experience = normalize(experience, "No");
    }

    public String getActivityLevel() {
        return activityLevel;
    }

    public void setActivityLevel(String activityLevel) {
        this.activityLevel = normalize(activityLevel, "Moderate");
    }

    public String getPetAge() {
        return petAge;
    }

    public void setPetAge(String petAge) {
        this.petAge = normalize(petAge, "Any");
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        PetPreference that = (PetPreference) o;
        return Objects.equals(petType, that.petType) &&
               Objects.equals(livingArrangement, that.livingArrangement) &&
               Objects.equals(availableTime, that.availableTime) &&
               Objects.equals(petSize, that.petSize) &&
               Objects.equals(experience, that.experience) &&
               Objects.equals(activityLevel, that.activityLevel) &&
               Objects.equals(petAge, that.petAge);
    }

    @Override
    public int hashCode() {
        return Objects.hash(petType, livingArrangement, availableTime, petSize, experience, activityLevel, petAge);
    }

    @Override
    public String toString() {
        return "PetPreference{" +
                "petType='" + petType + '\'' +
                ", livingArrangement='" + livingArrangement + '\'' +
                ", availableTime='" + availableTime + '\'' +
                ", petSize='" + petSize + '\'' +
                ", experience='" + experience + '\'' +
                ", activityLevel='" + activityLevel + '\'' +
                ", petAge='" + petAge + '\'' +
                '}';
    }
}
