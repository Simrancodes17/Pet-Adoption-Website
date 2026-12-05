package com.petadoption.service;

import com.petadoption.dao.PetDAO;
import com.petadoption.dao.UserPreferenceDAO;
import com.petadoption.dao.impl.PetDAOImpl;
import com.petadoption.dao.impl.UserPreferenceDAOImpl;
import com.petadoption.model.BreedProfile;
import com.petadoption.model.Pet;
import com.petadoption.model.PetPreference;
import com.petadoption.model.PetRecommendation;
import com.petadoption.util.BreedDirectory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.*;

/**
 * Service orchestrating the AI-Based Smart Pet Recommendation Engine.
 * Evaluates user lifestyle preferences against available database pet listings
 * using a deterministic weighted multi-factor scoring algorithm (normalized to 100%).
 */
public class RecommendationService {

    private static final Logger logger = LoggerFactory.getLogger(RecommendationService.class);
    public static final int MAX_TOTAL_POINTS = 100;

    private final PetDAO petDAO;
    private final UserPreferenceDAO userPreferenceDAO;

    public RecommendationService() {
        this.petDAO = new PetDAOImpl();
        this.userPreferenceDAO = new UserPreferenceDAOImpl();
    }

    public RecommendationService(PetDAO petDAO) {
        this.petDAO = petDAO;
        this.userPreferenceDAO = null;
    }

    public RecommendationService(PetDAO petDAO, UserPreferenceDAO userPreferenceDAO) {
        this.petDAO = petDAO;
        this.userPreferenceDAO = userPreferenceDAO;
    }

    /**
     * Computes top pet recommendations matching user preferences.
     * Strictly evaluates pets with adoption_status = 'AVAILABLE' and approval_status = 'APPROVED'.
     *
     * @param preferences User questionnaire answers
     * @param limit       Maximum number of top pets to return (e.g., 5)
     * @return List of PetRecommendation sorted by compatibility score descending
     */
    public List<PetRecommendation> getRecommendations(PetPreference preferences, int limit) {
        if (preferences == null) {
            preferences = new PetPreference();
        }

        List<Pet> availablePets = petDAO.findAvailablePets();
        if (availablePets == null || availablePets.isEmpty()) {
            logger.info("No available pets found in database for recommendations.");
            return Collections.emptyList();
        }

        List<PetRecommendation> recommendations = new ArrayList<>();

        for (Pet pet : availablePets) {
            if (pet == null) {
                continue;
            }
            // Enforce strictly AVAILABLE and APPROVED pets
            if (!Pet.ADOPTION_AVAILABLE.equalsIgnoreCase(pet.getAdoptionStatus()) ||
                !Pet.APPROVAL_APPROVED.equalsIgnoreCase(pet.getApprovalStatus())) {
                continue;
            }

            recommendations.add(evaluatePet(pet, preferences));
        }

        // Sort highest to lowest compatibility
        Collections.sort(recommendations);

        int maxResults = (limit > 0) ? limit : 5;
        if (recommendations.size() > maxResults) {
            return new ArrayList<>(recommendations.subList(0, maxResults));
        }
        return recommendations;
    }

    /**
     * Persists logged-in user preferences cleanly without disrupting core auth/session flows.
     */
    public boolean saveUserPreferences(int userId, PetPreference preferences) {
        if (userPreferenceDAO == null || userId <= 0 || preferences == null) {
            return false;
        }
        return userPreferenceDAO.saveOrUpdate(userId, preferences);
    }

    /**
     * Loads previously saved preferences for a logged-in user, if any.
     */
    public Optional<PetPreference> getUserPreferences(int userId) {
        if (userPreferenceDAO == null || userId <= 0) {
            return Optional.empty();
        }
        return userPreferenceDAO.findByUserId(userId);
    }

    /**
     * Resolves current available pet details for a set of wishlisted pet IDs.
     */
    public List<Pet> getWishlistPets(Collection<Integer> petIds) {
        if (petIds == null || petIds.isEmpty()) {
            return Collections.emptyList();
        }
        List<Pet> result = new ArrayList<>();
        for (Integer petId : petIds) {
            if (petId == null || petId <= 0) {
                continue;
            }
            try {
                petDAO.findById(petId).ifPresent(result::add);
            } catch (Exception e) {
                logger.debug("Skipping unavailable wishlist pet {}: {}", petId, e.getMessage());
            }
        }
        return result;
    }

    /**
     * Evaluates a single pet against user preferences across 7 weighted factors:
     * - Pet type: 30 points
     * - Living arrangement: 15 points
     * - Available time: 15 points
     * - Pet size: 15 points
     * - Experience: 10 points
     * - Activity level: 10 points
     * - Pet age: 5 points
     * Total = 100 points, normalized to a percentage out of 100.
     */
    public PetRecommendation evaluatePet(Pet pet, PetPreference pref) {
        Optional<BreedProfile> profile = BreedDirectory.findProfile(pet.getType(), pet.getBreed());

        String size = determinePetSize(pet, profile);
        String activity = determineActivityLevel(pet, profile);
        String personality = determinePersonality(pet, profile);

        Map<String, Integer> breakdown = new LinkedHashMap<>();

        int typeScore = scorePetType(pet, pref.getPetType());
        breakdown.put("petType", typeScore);

        int livingScore = scoreLivingArrangement(pet, pref.getLivingArrangement(), size, activity);
        breakdown.put("livingArrangement", livingScore);

        int timeScore = scoreAvailableTime(pet, pref.getAvailableTime(), activity);
        breakdown.put("availableTime", timeScore);

        int sizeScore = scorePetSize(size, pref.getPetSize());
        breakdown.put("petSize", sizeScore);

        int expScore = scoreExperience(pet, pref.getExperience(), profile);
        breakdown.put("experience", expScore);

        int activityScore = scoreActivityLevel(activity, pref.getActivityLevel());
        breakdown.put("activityLevel", activityScore);

        int ageScore = scorePetAge(pet.getAge(), pref.getPetAge());
        breakdown.put("petAge", ageScore);

        int rawScore = typeScore + livingScore + timeScore + sizeScore + expScore + activityScore + ageScore;
        int normalizedScore = (int) Math.round((rawScore * 100.0) / MAX_TOTAL_POINTS);
        normalizedScore = Math.max(0, Math.min(100, normalizedScore));

        String matchReason = buildMatchReason(pet, pref, normalizedScore, size, activity, profile);

        return new PetRecommendation(pet, normalizedScore, matchReason, size, personality, activity, breakdown);
    }

    // -------------------------------------------------------------------------
    // SCORING COMPONENT ALGORITHMS
    // -------------------------------------------------------------------------

    protected int scorePetType(Pet pet, String prefType) {
        if (prefType == null || prefType.equalsIgnoreCase("Any") || prefType.isBlank()) {
            return 30;
        }
        if (pet.getType() != null && pet.getType().equalsIgnoreCase(prefType.trim())) {
            return 30;
        }
        return 0;
    }

    protected int scoreLivingArrangement(Pet pet, String prefLiving, String petSize, String activityLevel) {
        boolean isApartment = "Apartment".equalsIgnoreCase(prefLiving);
        String type = (pet.getType() != null) ? pet.getType().toLowerCase() : "";

        if (isApartment) {
            if ("Small".equalsIgnoreCase(petSize) || !type.equals("dog")) {
                return 15;
            }
            if ("Medium".equalsIgnoreCase(petSize)) {
                return "High".equalsIgnoreCase(activityLevel) ? 8 : 12;
            }
            return "Low".equalsIgnoreCase(activityLevel) ? 7 : 4;
        } else {
            if ("Large".equalsIgnoreCase(petSize) || "High".equalsIgnoreCase(activityLevel)) {
                return 15;
            }
            return 14;
        }
    }

    protected int scoreAvailableTime(Pet pet, String prefTime, String activityLevel) {
        String time = (prefTime != null) ? prefTime.toLowerCase() : "";
        String type = (pet.getType() != null) ? pet.getType().toLowerCase() : "";
        int age = pet.getAge();

        if (time.contains("1-2") || time.contains("1–2") || time.contains("1 to 2")) {
            if (!type.equals("dog") || "Low".equalsIgnoreCase(activityLevel)) {
                return 15;
            }
            if ("Moderate".equalsIgnoreCase(activityLevel) && age >= 2) {
                return 8;
            }
            return 3;
        } else if (time.contains("3-5") || time.contains("3–5") || time.contains("3 to 5")) {
            if (type.equals("dog") || "Moderate".equalsIgnoreCase(activityLevel) || "High".equalsIgnoreCase(activityLevel)) {
                return 15;
            }
            return 13;
        } else {
            if ("High".equalsIgnoreCase(activityLevel) || age <= 1 || type.equals("dog")) {
                return 15;
            }
            return 14;
        }
    }

    protected int scorePetSize(String petSize, String prefSize) {
        if (prefSize == null || prefSize.equalsIgnoreCase("Any") || prefSize.isBlank()) {
            return 15;
        }
        if (petSize != null && petSize.equalsIgnoreCase(prefSize.trim())) {
            return 15;
        }
        if (("Medium".equalsIgnoreCase(petSize) && ("Small".equalsIgnoreCase(prefSize) || "Large".equalsIgnoreCase(prefSize))) ||
            ("Medium".equalsIgnoreCase(prefSize) && ("Small".equalsIgnoreCase(petSize) || "Large".equalsIgnoreCase(petSize)))) {
            return 8;
        }
        return 3;
    }

    protected int scoreExperience(Pet pet, String prefExp, Optional<BreedProfile> profile) {
        boolean experienced = "Yes".equalsIgnoreCase(prefExp);
        if (experienced) {
            return 10;
        }

        String bestSuited = profile.map(BreedProfile::getBestSuitedFor).orElse("").toLowerCase();
        String breed = (pet.getBreed() != null) ? pet.getBreed().toLowerCase() : "";
        String type = (pet.getType() != null) ? pet.getType().toLowerCase() : "";

        if (bestSuited.contains("experienced") || breed.contains("shepherd") || breed.contains("husky") || breed.contains("rottweiler")) {
            return 3;
        }

        if (bestSuited.contains("first-time") || bestSuited.contains("families") || !type.equals("dog") ||
            breed.contains("retriever") || breed.contains("pug") || breed.contains("shih tzu") || breed.contains("lop")) {
            return 10;
        }

        return 7;
    }

    protected int scoreActivityLevel(String petActivity, String prefActivity) {
        if (prefActivity == null || prefActivity.isBlank()) {
            return 10;
        }
        if (petActivity != null && petActivity.equalsIgnoreCase(prefActivity.trim())) {
            return 10;
        }
        if ("Moderate".equalsIgnoreCase(petActivity) || "Moderate".equalsIgnoreCase(prefActivity)) {
            return 6;
        }
        return 2;
    }

    protected int scorePetAge(int age, String prefAge) {
        if (prefAge == null || prefAge.equalsIgnoreCase("Any") || prefAge.isBlank()) {
            return 5;
        }
        String category;
        if (age <= 1) {
            category = "Baby";
        } else if (age <= 3) {
            category = "Young";
        } else {
            category = "Adult";
        }

        if (category.equalsIgnoreCase(prefAge.trim())) {
            return 5;
        }
        if (("Baby".equalsIgnoreCase(prefAge) && "Young".equalsIgnoreCase(category)) ||
            ("Young".equalsIgnoreCase(prefAge) && ("Baby".equalsIgnoreCase(category) || "Adult".equalsIgnoreCase(category)))) {
            return 3;
        }
        return 1;
    }

    // -------------------------------------------------------------------------
    // ATTRIBUTE DETERMINATION HELPERS
    // -------------------------------------------------------------------------

    /**
     * Determines standardized pet size category (Small, Medium, Large)
     * using species-aware rules so smaller companion species are never misclassified as Large dogs.
     */
    public String determinePetSize(Pet pet, Optional<BreedProfile> profile) {
        String type = (pet.getType() != null) ? pet.getType().trim().toLowerCase() : "";
        String breed = (pet.getBreed() != null) ? pet.getBreed().trim().toLowerCase() : "";

        if ("bird".equals(type) || "hamster".equals(type) || "turtle".equals(type)) {
            return "Small";
        }

        if ("rabbit".equals(type)) {
            if (breed.contains("rex") || breed.contains("flemish") || breed.contains("giant")) {
                return "Medium";
            }
            return "Small";
        }

        if ("cat".equals(type)) {
            if (breed.contains("maine coon") || breed.contains("ragdoll") || breed.contains("british shorthair")) {
                return "Medium";
            }
            return "Small";
        }

        if (profile.isPresent() && profile.get().getSize() != null) {
            String s = profile.get().getSize().toLowerCase();
            if (s.contains("large")) return "Large";
            if (s.contains("medium")) return "Medium";
            if (s.contains("small") || s.contains("toy") || s.contains("tiny")) return "Small";
        }

        if (!"dog".equals(type)) {
            return "Small";
        }

        if (breed.contains("retriever") || breed.contains("shepherd") || breed.contains("husky") ||
            breed.contains("labrador") || breed.contains("rottweiler")) {
            return "Large";
        }
        if (breed.contains("beagle") || breed.contains("corgi") || breed.contains("bulldog")) {
            return "Medium";
        }
        if (breed.contains("pug") || breed.contains("shih tzu") || breed.contains("chihuahua") || breed.contains("terrier")) {
            return "Small";
        }
        return "Medium";
    }

    public String determineActivityLevel(Pet pet, Optional<BreedProfile> profile) {
        if (profile.isPresent() && profile.get().getActivityLevel() != null) {
            String a = profile.get().getActivityLevel().toLowerCase();
            if (a.contains("very high") || a.contains("high")) return "High";
            if (a.contains("low")) return "Low";
            if (a.contains("moderate")) return "Moderate";
        }
        String type = (pet.getType() != null) ? pet.getType().toLowerCase() : "";
        if (type.equals("cat")) {
            return (pet.getAge() >= 4) ? "Low" : "Moderate";
        }
        if (type.equals("rabbit") || type.equals("bird")) {
            return "Moderate";
        }
        if (type.equals("hamster") || type.equals("turtle")) {
            return "Low";
        }
        String breed = (pet.getBreed() != null) ? pet.getBreed().toLowerCase() : "";
        if (breed.contains("shepherd") || breed.contains("husky") || breed.contains("retriever") || breed.contains("labrador")) {
            return "High";
        }
        if (breed.contains("beagle")) {
            return "Moderate";
        }
        if (breed.contains("pug") || breed.contains("shih tzu")) {
            return "Low";
        }
        return "Moderate";
    }

    public String determinePersonality(Pet pet, Optional<BreedProfile> profile) {
        if (profile.isPresent() && profile.get().getTemperament() != null && !profile.get().getTemperament().isBlank()) {
            return profile.get().getTemperament();
        }
        if (pet.getDescription() != null && pet.getDescription().length() > 15) {
            int dot = pet.getDescription().indexOf('.');
            if (dot > 0 && dot < 100) {
                return pet.getDescription().substring(0, dot).trim();
            }
        }
        return "Affectionate, adaptable, and great with loving humans";
    }

    protected String buildMatchReason(Pet pet, PetPreference pref, int totalScore, String size,
                                      String activity, Optional<BreedProfile> profile) {
        StringBuilder reason = new StringBuilder();
        reason.append(pet.getName()).append(" is a ");
        if (totalScore >= 90) {
            reason.append("top ").append(totalScore).append("% match for your lifestyle. ");
        } else if (totalScore >= 75) {
            reason.append("strong ").append(totalScore).append("% match for your home. ");
        } else {
            reason.append(totalScore).append("% compatibility match. ");
        }

        List<String> points = new ArrayList<>();
        String petType = (pet.getType() != null) ? pet.getType() : "";

        // Pet type match
        if (!"Any".equalsIgnoreCase(pref.getPetType()) && petType.equalsIgnoreCase(pref.getPetType())) {
            points.add("matches your preference for a " + petType.toLowerCase());
        }

        // Living arrangement
        if ("Apartment".equalsIgnoreCase(pref.getLivingArrangement())) {
            if ("Small".equalsIgnoreCase(size) || !"dog".equalsIgnoreCase(petType)) {
                points.add("adapts comfortably to apartment living");
            }
        } else {
            if ("Large".equalsIgnoreCase(size) || "High".equalsIgnoreCase(activity)) {
                points.add("will thrive with the extra space of an independent house");
            } else {
                points.add("will feel right at home in an independent house");
            }
        }

        // Available time
        String time = (pref.getAvailableTime() != null) ? pref.getAvailableTime().toLowerCase() : "";
        if ((time.contains("1-2") || time.contains("1–2")) && ("Low".equalsIgnoreCase(activity) || !"dog".equalsIgnoreCase(petType))) {
            points.add("fits your 1–2 hours daily schedule with manageable care needs");
        } else if ((time.contains("3-5") || time.contains("3–5") || time.contains("more than 5") || time.contains("5+")) &&
                   ("Moderate".equalsIgnoreCase(activity) || "High".equalsIgnoreCase(activity))) {
            points.add("pairs well with your daily availability for play and bonding");
        }

        // Size
        if (!"Any".equalsIgnoreCase(pref.getPetSize()) && size.equalsIgnoreCase(pref.getPetSize())) {
            points.add("is your preferred " + size.toLowerCase() + " size");
        }

        // Activity
        if (activity.equalsIgnoreCase(pref.getActivityLevel())) {
            points.add("aligns with your " + activity.toLowerCase() + " activity pace");
        }

        // Experience
        if ("No".equalsIgnoreCase(pref.getExperience()) && scoreExperience(pet, pref.getExperience(), profile) >= 7) {
            points.add("is welcoming for first-time pet owners");
        }

        // Age
        if (!"Any".equalsIgnoreCase(pref.getPetAge()) && scorePetAge(pet.getAge(), pref.getPetAge()) == 5) {
            points.add("matches your " + pref.getPetAge().toLowerCase() + " age preference (" + pet.getAge() + (pet.getAge() == 1 ? " yr)" : " yrs)"));
        }

        if (!points.isEmpty()) {
            reason.append(Character.toUpperCase(points.get(0).charAt(0)))
                  .append(points.get(0).substring(1));
            for (int i = 1; i < points.size(); i++) {
                if (i == points.size() - 1) {
                    reason.append(", and ").append(points.get(i));
                } else {
                    reason.append(", ").append(points.get(i));
                }
            }
            reason.append(".");
        } else {
            reason.append("A wonderful ").append(pet.getBreed())
                  .append(" ready to bring warmth and companionship to your home.");
        }

        return reason.toString();
    }
}
