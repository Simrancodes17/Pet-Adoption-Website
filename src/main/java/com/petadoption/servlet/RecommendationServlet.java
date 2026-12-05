package com.petadoption.servlet;

import com.petadoption.exception.DatabaseException;
import com.petadoption.model.Pet;
import com.petadoption.model.PetPreference;
import com.petadoption.model.PetRecommendation;
import com.petadoption.model.User;
import com.petadoption.service.RecommendationService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.util.*;

/**
 * Controller serving the "Find Your Perfect Companion" AI-Based Pet Recommendation System.
 * - Renders the interactive 7-question pet preference questionnaire.
 * - Validates inputs and executes the multi-factor smart recommendation algorithm.
 * - Presents the top five matching available pets with compatibility percentages and match reasons.
 * - Supports session + optional database preference saving for logged-in users.
 * - Handles interactive AJAX wishlist toggles without breaking existing auth or session state.
 */
@WebServlet(name = "RecommendationServlet", urlPatterns = {"/recommendations", "/recommendation"})
public class RecommendationServlet extends BaseServlet {
    private static final long serialVersionUID = 1L;

    private static final Logger logger = LoggerFactory.getLogger(RecommendationServlet.class);
    public static final String SESSION_PREFERENCES_KEY = "userPreferences";
    public static final String SESSION_WISHLIST_KEY = "userWishlist";

    private RecommendationService recommendationService;

    @Override
    public void init() {
        this.recommendationService = new RecommendationService();
    }

    public RecommendationServlet() {
        super();
    }

    public RecommendationServlet(RecommendationService recommendationService) {
        this.recommendationService = recommendationService;
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String action = req.getParameter("action");

        if ("wishlist".equalsIgnoreCase(action)) {
            handleWishlistToggle(req, resp);
            return;
        }

        if ("wishlistList".equalsIgnoreCase(action)) {
            handleWishlistListJson(req, resp);
            return;
        }

        HttpSession session = req.getSession(false);
        PetPreference savedPref = null;
        if (session != null && session.getAttribute(SESSION_PREFERENCES_KEY) instanceof PetPreference) {
            savedPref = (PetPreference) session.getAttribute(SESSION_PREFERENCES_KEY);
        }

        // If logged in and no session preference yet, try loading saved preference from database
        User loggedInUser = getLoggedInUser(req);
        if (savedPref == null && loggedInUser != null) {
            savedPref = recommendationService.getUserPreferences(loggedInUser.getId()).orElse(null);
            if (savedPref != null) {
                req.getSession(true).setAttribute(SESSION_PREFERENCES_KEY, savedPref);
            }
        }

        if (savedPref == null) {
            savedPref = new PetPreference();
        }

        populateWishlistAttributes(req);
        req.setAttribute("preference", savedPref);
        req.setAttribute("pageTitle", "Find Your Perfect Companion | AI Pet Matcher");
        forward(req, resp, "recommendation/questionnaire.jsp");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String action = req.getParameter("action");
        if ("wishlist".equalsIgnoreCase(action)) {
            handleWishlistToggle(req, resp);
            return;
        }

        String petType = req.getParameter("petType");
        String livingArrangement = req.getParameter("livingArrangement");
        String availableTime = req.getParameter("availableTime");
        String petSize = req.getParameter("petSize");
        String experience = req.getParameter("experience");
        String activityLevel = req.getParameter("activityLevel");
        String petAge = req.getParameter("petAge");

        // Validate questionnaire inputs
        List<String> validationErrors = PetPreference.validateInputs(
                petType, livingArrangement, availableTime, petSize, experience, activityLevel, petAge
        );

        PetPreference preference = new PetPreference(
                petType, livingArrangement, availableTime, petSize, experience, activityLevel, petAge
        );

        if (!validationErrors.isEmpty()) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            req.setAttribute("errorMessage", String.join(" ", validationErrors));
            req.setAttribute("preference", preference);
            populateWishlistAttributes(req);
            req.setAttribute("pageTitle", "Find Your Perfect Companion | AI Pet Matcher");
            forward(req, resp, "recommendation/questionnaire.jsp");
            return;
        }

        logger.info("Computing AI Pet Recommendations for preferences: {}", preference);

        try {
            List<PetRecommendation> recommendations = recommendationService.getRecommendations(preference, 5);

            // Save in session
            HttpSession session = req.getSession(true);
            session.setAttribute(SESSION_PREFERENCES_KEY, preference);

            // Optionally save to database if user is logged in (without disrupting session/auth)
            boolean persistedToAccount = false;
            User loggedInUser = getLoggedInUser(req);
            if (loggedInUser != null) {
                persistedToAccount = recommendationService.saveUserPreferences(loggedInUser.getId(), preference);
                logger.debug("Preferences saved for logged-in user {} (persisted={})",
                        loggedInUser.getEmail(), persistedToAccount);
            }

            populateWishlistAttributes(req);
            req.setAttribute("preference", preference);
            req.setAttribute("recommendations", recommendations);
            req.setAttribute("topMatch", recommendations.isEmpty() ? null : recommendations.get(0));
            req.setAttribute("preferencesSavedToAccount", persistedToAccount);
            req.setAttribute("pageTitle", "Your Top Companion Matches | Find Your Perfect Companion");

            forward(req, resp, "recommendation/results.jsp");

        } catch (DatabaseException e) {
            logger.error("Database error while computing pet recommendations: {}", e.getMessage(), e);
            req.setAttribute("errorMessage", "We encountered a database connection issue while matching pets. Please try again shortly.");
            req.setAttribute("preference", preference);
            populateWishlistAttributes(req);
            forward(req, resp, "recommendation/questionnaire.jsp");
        } catch (Exception e) {
            logger.error("Unexpected error executing recommendation algorithm: {}", e.getMessage(), e);
            setFlashError(req, "Unable to compute recommendations right now. Please try again.");
            redirect(req, resp, "/recommendations");
        }
    }

    /**
     * Toggles a pet in the user's session wishlist and returns a JSON response.
     */
    private void handleWishlistToggle(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("application/json;charset=UTF-8");
        int petId = getIntParameter(req, "petId", -1);

        if (petId <= 0) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().write("{\"success\":false,\"message\":\"Invalid pet ID\"}");
            return;
        }

        HttpSession session = req.getSession(true);
        Set<Integer> wishlist = getOrCreateWishlist(session);

        boolean inWishlist;
        String message;
        if (wishlist.contains(petId)) {
            wishlist.remove(petId);
            inWishlist = false;
            message = "Removed from your Wishlist.";
        } else {
            wishlist.add(petId);
            inWishlist = true;
            message = "Added to your Wishlist!";
        }

        resp.getWriter().write(String.format(
                "{\"success\":true,\"inWishlist\":%b,\"count\":%d,\"petId\":%d,\"message\":\"%s\"}",
                inWishlist, wishlist.size(), petId, escapeJson(message)
        ));
    }

    /**
     * Returns JSON details for all currently wishlisted pets in the session.
     */
    private void handleWishlistListJson(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("application/json;charset=UTF-8");
        HttpSession session = req.getSession(false);
        Set<Integer> wishlist = (session != null) ? getWishlistReadOnly(session) : Collections.emptySet();
        List<Pet> pets = recommendationService.getWishlistPets(wishlist);

        StringBuilder sb = new StringBuilder("{\"success\":true,\"count\":");
        sb.append(pets.size()).append(",\"pets\":[");
        for (int i = 0; i < pets.size(); i++) {
            Pet p = pets.get(i);
            if (i > 0) sb.append(",");
            sb.append("{")
              .append("\"id\":").append(p.getId()).append(",")
              .append("\"name\":\"").append(escapeJson(p.getName())).append("\",")
              .append("\"type\":\"").append(escapeJson(p.getType())).append("\",")
              .append("\"breed\":\"").append(escapeJson(p.getBreed())).append("\",")
              .append("\"age\":").append(p.getAge()).append(",")
              .append("\"adoptionStatus\":\"").append(escapeJson(p.getAdoptionStatus())).append("\",")
              .append("\"photoPath\":\"").append(escapeJson(p.getPhotoPath())).append("\"")
              .append("}");
        }
        sb.append("]}");
        resp.getWriter().write(sb.toString());
    }

    @SuppressWarnings("unchecked")
    private Set<Integer> getOrCreateWishlist(HttpSession session) {
        Object attr = session.getAttribute(SESSION_WISHLIST_KEY);
        if (attr instanceof Set<?>) {
            return (Set<Integer>) attr;
        }
        Set<Integer> wishlist = new LinkedHashSet<>();
        session.setAttribute(SESSION_WISHLIST_KEY, wishlist);
        return wishlist;
    }

    @SuppressWarnings("unchecked")
    private Set<Integer> getWishlistReadOnly(HttpSession session) {
        Object attr = session.getAttribute(SESSION_WISHLIST_KEY);
        if (attr instanceof Set<?>) {
            return (Set<Integer>) attr;
        }
        return Collections.emptySet();
    }

    private void populateWishlistAttributes(HttpServletRequest req) {
        HttpSession session = req.getSession(false);
        Set<Integer> wishlistIds = (session != null) ? getWishlistReadOnly(session) : Collections.emptySet();
        req.setAttribute("wishlistIds", wishlistIds);
        req.setAttribute("wishlistPets", recommendationService.getWishlistPets(wishlistIds));
    }

    private String escapeJson(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r");
    }
}
