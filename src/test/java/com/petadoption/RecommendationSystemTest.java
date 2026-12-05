package com.petadoption;

import com.petadoption.dao.PetDAO;
import com.petadoption.dao.UserDAO;
import com.petadoption.dao.UserPreferenceDAO;
import com.petadoption.dao.impl.PetDAOImpl;
import com.petadoption.dao.impl.UserDAOImpl;
import com.petadoption.dao.impl.UserPreferenceDAOImpl;
import com.petadoption.model.*;
import com.petadoption.service.ApplicationService;
import com.petadoption.service.RecommendationService;
import com.petadoption.servlet.BaseServlet;
import com.petadoption.servlet.RecommendationServlet;
import com.petadoption.util.DBConnectionUtil;
import com.petadoption.util.Result;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.lang.reflect.Proxy;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Comprehensive verification suite for the AI-Based Pet Recommendation System.
 * Covers:
 * - Database connectivity and real DB pet loading
 * - Weighted 100-point scoring & descending sort order
 * - Exclusion of ADOPTED, PENDING, and unapproved pets
 * - Species-aware sizing and diverse preference profiles
 * - Input validation and logged-in user preference persistence
 * - Servlet endpoints for questionnaire, results, and AJAX wishlist toggle
 * - Compatibility with existing adoption application flow
 */
class RecommendationSystemTest {

    private static DBConnectionUtil dbUtil;
    private static PetDAO petDAO;
    private static UserDAO userDAO;
    private static UserPreferenceDAO preferenceDAO;
    private static RecommendationService recommendationService;
    private static ApplicationService applicationService;

    @BeforeAll
    static void setUp() {
        dbUtil = DBConnectionUtil.getInstance();
        petDAO = new PetDAOImpl(dbUtil);
        userDAO = new UserDAOImpl(dbUtil);
        preferenceDAO = new UserPreferenceDAOImpl(dbUtil);
        recommendationService = new RecommendationService(petDAO, preferenceDAO);
        applicationService = new ApplicationService();
    }

    @Test
    @DisplayName("Algorithm: Returns top 5 available approved pets sorted descending by compatibility")
    void testTopFiveSortedAndExcludesUnavailablePets() {
        PetPreference pref = new PetPreference("Dog", "Independent House", "More than 5 hours", "Large", "Yes", "High", "Young");
        List<PetRecommendation> results = recommendationService.getRecommendations(pref, 5);

        assertNotNull(results);
        assertEquals(5, results.size(), "Should return top 5 matching pets");

        // Verify strictly descending score order
        for (int i = 0; i < results.size() - 1; i++) {
            assertTrue(results.get(i).getCompatibilityScore() >= results.get(i + 1).getCompatibilityScore(),
                    "Recommendations must be sorted highest to lowest compatibility");
        }

        // Verify top match is a Dog (since Dog=30 pts) and every pet is strictly AVAILABLE & APPROVED
        assertEquals("Dog", results.get(0).getPet().getType());
        for (PetRecommendation rec : results) {
            assertEquals(Pet.ADOPTION_AVAILABLE, rec.getPet().getAdoptionStatus());
            assertEquals(Pet.APPROVAL_APPROVED, rec.getPet().getApprovalStatus());
            assertTrue(rec.getCompatibilityScore() >= 0 && rec.getCompatibilityScore() <= 100);
            assertEquals(rec.getCompatibilityScore() + "%", rec.getCompatibilityPercentage());
            assertNotNull(rec.getMatchReason());
            assertFalse(rec.getMatchReason().isBlank());
            assertNotNull(rec.getSize());
            assertNotNull(rec.getPersonality());

            // Verify score breakdown sums to compatibilityScore
            int sum = rec.getScoreBreakdown().values().stream().mapToInt(Integer::intValue).sum();
            assertEquals(rec.getCompatibilityScore(), sum, "7-factor score breakdown must sum to total score");
        }

        // Verify unavailable/adopted/pending pets (Max=PENDING, Daisy=ADOPTED, Rocky=PENDING approval) are excluded
        List<String> names = results.stream().map(r -> r.getPet().getName()).toList();
        assertFalse(names.contains("Max"), "Pending adoption pet Max must be excluded");
        assertFalse(names.contains("Daisy"), "Adopted pet Daisy must be excluded");
        assertFalse(names.contains("Rocky"), "Unapproved pet Rocky must be excluded");
    }

    @Test
    @DisplayName("Algorithm: Explicitly excludes ADOPTED and PENDING pets even when they match 100%")
    void testAdoptedAndPendingPetsAreExcluded() {
        List<User> shelters = userDAO.findByRole("SHELTER");
        assertFalse(shelters.isEmpty());
        int shelterId = shelters.get(0).getId();

        long ts = System.currentTimeMillis();
        Pet adoptedRabbit = new Pet(0, shelterId, "AdoptedBunny_" + ts, "Rabbit", "Holland Lop", 1, "Female",
                "Austin, TX", "Sweet bunny", null, Pet.ADOPTION_ADOPTED, Pet.APPROVAL_APPROVED, null);
        Pet pendingRabbit = new Pet(0, shelterId, "PendingBunny_" + ts, "Rabbit", "Holland Lop", 1, "Male",
                "Austin, TX", "Playful bunny", null, Pet.ADOPTION_PENDING, Pet.APPROVAL_APPROVED, null);

        int adoptedId = petDAO.save(adoptedRabbit);
        int pendingId = petDAO.save(pendingRabbit);
        assertTrue(adoptedId > 0 && pendingId > 0);

        try {
            PetPreference rabbitPref = new PetPreference("Rabbit", "Apartment", "1–2 hours", "Small", "No", "Low", "Baby");
            List<PetRecommendation> recs = recommendationService.getRecommendations(rabbitPref, 20);
            Set<Integer> recommendedIds = new HashSet<>();
            for (PetRecommendation r : recs) {
                recommendedIds.add(r.getPet().getId());
            }

            assertFalse(recommendedIds.contains(adoptedId), "ADOPTED pet must never be recommended");
            assertFalse(recommendedIds.contains(pendingId), "PENDING pet must never be recommended");
        } finally {
            petDAO.deleteById(adoptedId);
            petDAO.deleteById(pendingId);
        }
    }

    @Test
    @DisplayName("Algorithm: Different lifestyle profiles produce distinct relevant top matches")
    void testDifferentPreferenceProfiles() {
        // Profile A: Apartment, busy schedule, small cat lover
        PetPreference catApartmentPref = new PetPreference("Cat", "Apartment", "1–2 hours", "Small", "No", "Low", "Young");
        List<PetRecommendation> catResults = recommendationService.getRecommendations(catApartmentPref, 5);
        assertFalse(catResults.isEmpty());
        assertEquals("Cat", catResults.get(0).getPet().getType());
        assertTrue(catResults.get(0).getCompatibilityScore() >= 85);

        // Profile B: Bird enthusiast in apartment
        PetPreference birdPref = new PetPreference("Bird", "Apartment", "1–2 hours", "Small", "No", "Low", "Baby");
        List<PetRecommendation> birdResults = recommendationService.getRecommendations(birdPref, 5);
        assertFalse(birdResults.isEmpty());
        assertEquals("Bird", birdResults.get(0).getPet().getType());
        assertEquals("Small", birdResults.get(0).getSize(), "Birds should be classified as Small");

        // Profile C: Active dog owner in independent house
        PetPreference activeDogPref = new PetPreference("Dog", "Independent House", "More than 5 hours", "Large", "Yes", "High", "Young");
        List<PetRecommendation> dogResults = recommendationService.getRecommendations(activeDogPref, 5);
        assertFalse(dogResults.isEmpty());
        assertEquals("Dog", dogResults.get(0).getPet().getType());
        assertEquals("Large", dogResults.get(0).getSize());
        assertTrue(dogResults.get(0).getMatchReason().contains("independent house"));
    }

    @Test
    @DisplayName("Validation & Persistence: Rejects invalid inputs and persists logged-in user preferences")
    void testInputValidationAndPreferencePersistence() {
        // Invalid inputs
        List<String> errors = PetPreference.validateInputs("Dragon", "Castle", "Never", "Giant", "Maybe", "Extreme", "Ancient");
        assertEquals(7, errors.size(), "All 7 invalid fields should produce validation errors");

        // Valid inputs
        List<String> noErrors = PetPreference.validateInputs("Cat", "Apartment", "1–2 hours", "Small", "No", "Low", "Adult");
        assertTrue(noErrors.isEmpty(), "Valid questionnaire answers should pass validation");

        // Persist and reload for a logged-in user
        String uniqueEmail = "pref.user." + System.currentTimeMillis() + "@example.com";
        int userId = userDAO.save(UserFactory.createUser(0, "Pref Tester", uniqueEmail, "pwd", "ADOPTER", "Austin", null));
        assertTrue(userId > 0);

        try {
            PetPreference saved = new PetPreference("Rabbit", "Apartment", "3–5 hours", "Small", "No", "Moderate", "Young");
            assertTrue(recommendationService.saveUserPreferences(userId, saved));

            Optional<PetPreference> loaded = recommendationService.getUserPreferences(userId);
            assertTrue(loaded.isPresent());
            assertEquals(saved, loaded.get());
        } finally {
            userDAO.deleteById(userId);
        }
    }

    @Test
    @DisplayName("Servlet & Wishlist/Adoption Flow: End-to-end controller, wishlist toggle, and adoption compatibility")
    void testServletQuestionnaireResultsWishlistAndAdoptFlow() throws Exception {
        RecommendationServlet servlet = new RecommendationServlet(recommendationService);

        Map<String, Object> sessionAttrs = new HashMap<>();
        HttpSession session = createMockSession(sessionAttrs);

        // 1. POST valid questionnaire
        Map<String, String> postParams = Map.of(
                "petType", "Cat",
                "livingArrangement", "Apartment",
                "availableTime", "1–2 hours",
                "petSize", "Small",
                "experience", "No",
                "activityLevel", "Low",
                "petAge", "Any"
        );
        Map<String, Object> reqAttrs = new HashMap<>();
        List<String> forwardedTo = new ArrayList<>();
        StringWriter respBody = new StringWriter();
        int[] statusHolder = {200};

        HttpServletRequest req = createMockRequest("POST", postParams, session, reqAttrs, forwardedTo);
        HttpServletResponse resp = createMockResponse(respBody, statusHolder);

        servlet.service(req, resp);

        assertEquals(200, statusHolder[0]);
        assertEquals(List.of("/WEB-INF/jsp/recommendation/results.jsp"), forwardedTo);

        @SuppressWarnings("unchecked")
        List<PetRecommendation> recs = (List<PetRecommendation>) reqAttrs.get("recommendations");
        assertNotNull(recs);
        assertEquals(5, recs.size());
        int recommendedPetId = recs.get(0).getPet().getId();

        // 2. Toggle Wishlist ON via AJAX action=wishlist
        StringWriter wishBody1 = new StringWriter();
        HttpServletRequest wishReq1 = createMockRequest("POST",
                Map.of("action", "wishlist", "petId", String.valueOf(recommendedPetId)),
                session, new HashMap<>(), new ArrayList<>());
        HttpServletResponse wishResp1 = createMockResponse(wishBody1, new int[]{200});
        servlet.service(wishReq1, wishResp1);

        assertTrue(wishBody1.toString().contains("\"success\":true"));
        assertTrue(wishBody1.toString().contains("\"inWishlist\":true"));
        assertTrue(wishBody1.toString().contains("\"count\":1"));

        // 3. Toggle Wishlist OFF
        StringWriter wishBody2 = new StringWriter();
        HttpServletRequest wishReq2 = createMockRequest("POST",
                Map.of("action", "wishlist", "petId", String.valueOf(recommendedPetId)),
                session, new HashMap<>(), new ArrayList<>());
        HttpServletResponse wishResp2 = createMockResponse(wishBody2, new int[]{200});
        servlet.service(wishReq2, wishResp2);

        assertTrue(wishBody2.toString().contains("\"inWishlist\":false"));
        assertTrue(wishBody2.toString().contains("\"count\":0"));

        // 4. Verify recommended pet can receive a real adoption application (Adopt Now flow)
        List<User> adopters = userDAO.findByRole("ADOPTER");
        assertFalse(adopters.isEmpty());
        String uniqueAdopterEmail = "rec.adopter." + System.currentTimeMillis() + "@example.com";
        int adopterId = userDAO.save(UserFactory.createUser(0, "Rec Adopter", uniqueAdopterEmail, "pwd", "ADOPTER", "Austin", null));
        try {
            Result<Application> appResult = applicationService.submitApplication(
                    recommendedPetId, adopterId, "Loving home ready for my recommended companion!"
            );
            assertTrue(appResult.isSuccess(), "Adopt Now flow should accept application for recommended available pet");
        } finally {
            userDAO.deleteById(adopterId);
        }

        // 5. Invalid questionnaire input returns 400 and forwards back to questionnaire.jsp
        Map<String, Object> errAttrs = new HashMap<>();
        List<String> errForwards = new ArrayList<>();
        int[] errStatus = {200};
        HttpServletRequest badReq = createMockRequest("POST",
                Map.of("petType", "InvalidType"),
                session, errAttrs, errForwards);
        HttpServletResponse badResp = createMockResponse(new StringWriter(), errStatus);
        servlet.service(badReq, badResp);

        assertEquals(400, errStatus[0]);
        assertEquals(List.of("/WEB-INF/jsp/recommendation/questionnaire.jsp"), errForwards);
        assertNotNull(errAttrs.get("errorMessage"));
    }

    private HttpSession createMockSession(Map<String, Object> attrs) {
        return (HttpSession) Proxy.newProxyInstance(
                HttpSession.class.getClassLoader(),
                new Class<?>[]{HttpSession.class},
                (proxy, method, args) -> {
                    switch (method.getName()) {
                        case "getAttribute": return attrs.get(args[0]);
                        case "setAttribute": attrs.put((String) args[0], args[1]); return null;
                        case "removeAttribute": attrs.remove(args[0]); return null;
                        default: return null;
                    }
                }
        );
    }

    private HttpServletRequest createMockRequest(String httpMethod, Map<String, String> params,
                                                 HttpSession session, Map<String, Object> attrs,
                                                 List<String> forwardedPaths) {
        return (HttpServletRequest) Proxy.newProxyInstance(
                HttpServletRequest.class.getClassLoader(),
                new Class<?>[]{HttpServletRequest.class},
                (proxy, method, args) -> {
                    switch (method.getName()) {
                        case "getMethod": return httpMethod;
                        case "getParameter": return params.get(args[0]);
                        case "getSession": return session;
                        case "getAttribute": return attrs.get(args[0]);
                        case "setAttribute": attrs.put((String) args[0], args[1]); return null;
                        case "getContextPath": return "/pet-adoption-platform";
                        case "getServletPath": return "/recommendations";
                        case "getRequestDispatcher":
                            String path = (String) args[0];
                            return Proxy.newProxyInstance(
                                    RequestDispatcher.class.getClassLoader(),
                                    new Class<?>[]{RequestDispatcher.class},
                                    (dProxy, dMethod, dArgs) -> {
                                        if ("forward".equals(dMethod.getName())) {
                                            forwardedPaths.add(path);
                                        }
                                        return null;
                                    }
                            );
                        default: return null;
                    }
                }
        );
    }

    private HttpServletResponse createMockResponse(StringWriter body, int[] statusHolder) {
        PrintWriter writer = new PrintWriter(body);
        return (HttpServletResponse) Proxy.newProxyInstance(
                HttpServletResponse.class.getClassLoader(),
                new Class<?>[]{HttpServletResponse.class},
                (proxy, method, args) -> {
                    switch (method.getName()) {
                        case "getWriter": return writer;
                        case "setStatus": statusHolder[0] = (Integer) args[0]; return null;
                        default: return null;
                    }
                }
        );
    }
}
