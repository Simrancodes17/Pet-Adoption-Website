package com.petadoption.dao.impl;

import com.petadoption.dao.UserPreferenceDAO;
import com.petadoption.model.PetPreference;
import com.petadoption.util.DBConnectionUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.util.Optional;

/**
 * JDBC implementation of UserPreferenceDAO.
 * Compatible with both MySQL 8.0+ and Embedded H2 (MySQL compatibility mode).
 * Lazily ensures the user_preferences table exists so existing databases work seamlessly.
 */
public class UserPreferenceDAOImpl implements UserPreferenceDAO {

    private static final Logger logger = LoggerFactory.getLogger(UserPreferenceDAOImpl.class);
    private final DBConnectionUtil dbUtil;
    private volatile boolean tableVerified = false;

    public UserPreferenceDAOImpl() {
        this.dbUtil = DBConnectionUtil.getInstance();
    }

    public UserPreferenceDAOImpl(DBConnectionUtil dbUtil) {
        this.dbUtil = dbUtil;
    }

    private void ensureTableExists(Connection conn) {
        if (tableVerified) {
            return;
        }
        String ddl = "CREATE TABLE IF NOT EXISTS user_preferences (" +
                "user_id INT PRIMARY KEY, " +
                "pet_type VARCHAR(50) NOT NULL, " +
                "living_arrangement VARCHAR(50) NOT NULL, " +
                "available_time VARCHAR(50) NOT NULL, " +
                "pet_size VARCHAR(50) NOT NULL, " +
                "experience VARCHAR(20) NOT NULL, " +
                "activity_level VARCHAR(50) NOT NULL, " +
                "pet_age VARCHAR(50) NOT NULL, " +
                "updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP, " +
                "CONSTRAINT fk_pref_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE" +
                ")";
        try (Statement stmt = conn.createStatement()) {
            stmt.execute(ddl);
            tableVerified = true;
        } catch (SQLException e) {
            logger.debug("Could not auto-create user_preferences table (may already exist or lack DDL rights): {}", e.getMessage());
        }
    }

    @Override
    public boolean saveOrUpdate(int userId, PetPreference preference) {
        if (userId <= 0 || preference == null) {
            return false;
        }

        String updateSql = "UPDATE user_preferences SET pet_type = ?, living_arrangement = ?, available_time = ?, " +
                "pet_size = ?, experience = ?, activity_level = ?, pet_age = ?, updated_at = CURRENT_TIMESTAMP " +
                "WHERE user_id = ?";
        String insertSql = "INSERT INTO user_preferences (user_id, pet_type, living_arrangement, available_time, " +
                "pet_size, experience, activity_level, pet_age) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = dbUtil.getConnection()) {
            ensureTableExists(conn);

            try (PreparedStatement updatePs = conn.prepareStatement(updateSql)) {
                updatePs.setString(1, preference.getPetType());
                updatePs.setString(2, preference.getLivingArrangement());
                updatePs.setString(3, preference.getAvailableTime());
                updatePs.setString(4, preference.getPetSize());
                updatePs.setString(5, preference.getExperience());
                updatePs.setString(6, preference.getActivityLevel());
                updatePs.setString(7, preference.getPetAge());
                updatePs.setInt(8, userId);

                if (updatePs.executeUpdate() > 0) {
                    return true;
                }
            }

            try (PreparedStatement insertPs = conn.prepareStatement(insertSql)) {
                insertPs.setInt(1, userId);
                insertPs.setString(2, preference.getPetType());
                insertPs.setString(3, preference.getLivingArrangement());
                insertPs.setString(4, preference.getAvailableTime());
                insertPs.setString(5, preference.getPetSize());
                insertPs.setString(6, preference.getExperience());
                insertPs.setString(7, preference.getActivityLevel());
                insertPs.setString(8, preference.getPetAge());

                return insertPs.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            logger.warn("Unable to persist preferences for user {}: {}", userId, e.getMessage());
            return false;
        }
    }

    @Override
    public Optional<PetPreference> findByUserId(int userId) {
        if (userId <= 0) {
            return Optional.empty();
        }

        String sql = "SELECT pet_type, living_arrangement, available_time, pet_size, experience, activity_level, pet_age " +
                "FROM user_preferences WHERE user_id = ?";
        try (Connection conn = dbUtil.getConnection()) {
            ensureTableExists(conn);
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, userId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        PetPreference pref = new PetPreference(
                                rs.getString("pet_type"),
                                rs.getString("living_arrangement"),
                                rs.getString("available_time"),
                                rs.getString("pet_size"),
                                rs.getString("experience"),
                                rs.getString("activity_level"),
                                rs.getString("pet_age")
                        );
                        return Optional.of(pref);
                    }
                }
            }
        } catch (SQLException e) {
            logger.warn("Unable to load preferences for user {}: {}", userId, e.getMessage());
        }
        return Optional.empty();
    }
}
