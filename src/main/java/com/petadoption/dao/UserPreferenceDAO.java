package com.petadoption.dao;

import com.petadoption.model.PetPreference;

import java.util.Optional;

/**
 * Data Access Object interface for persisting user recommendation preferences.
 */
public interface UserPreferenceDAO {

    /**
     * Saves or updates the pet preference profile for a logged-in user.
     *
     * @param userId     User ID
     * @param preference User preferences
     * @return true if saved successfully
     */
    boolean saveOrUpdate(int userId, PetPreference preference);

    /**
     * Retrieves saved preferences for a logged-in user, if present.
     *
     * @param userId User ID
     * @return Optional containing PetPreference if previously saved
     */
    Optional<PetPreference> findByUserId(int userId);
}
