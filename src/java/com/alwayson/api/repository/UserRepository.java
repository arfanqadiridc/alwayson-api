package com.alwayson.api.repository;

import com.alwayson.api.model.User;
import com.alwayson.api.dto.UserSummaryDTO;
import com.alwayson.api.dto.UserDetailDTO;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Uses raw JDBC via Spring's JdbcTemplate.
 * This completely prevents SQL Injection by utilizing PreparedStatement variable bindings (the ? placeholders).
 * It bypasses heavy ORMs for raw processing speed and manual SQL control.
 */
@Repository
public class UserRepository {

    private final JdbcTemplate jdbcTemplate;

    public UserRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }
    @org.springframework.lang.NonNull
    private final RowMapper<User> userRowMapper = (rs, rowNum) -> {
        User user = new User();
        user.setId(rs.getLong("id"));
        user.setUsername(rs.getString("username"));
        user.setPassword(rs.getString("password"));
        user.setRole(rs.getString("role"));
        user.setPublicKey(rs.getString("public_key"));
        user.setEncryptedPrivateKey(rs.getString("encrypted_private_key"));
        return user;
    };

    public Optional<User> findByUsername(String username) {
        String sql = "CALL sp_get_user_by_username(?)";
        List<User> results = jdbcTemplate.query(sql, userRowMapper, username);
        return results.stream().findFirst();
    }

    public void save(User user) {
        String sql = "CALL sp_create_user(?, ?, ?)";
        jdbcTemplate.update(sql, user.getUsername(), user.getPassword(), user.getRole());
    }

    public void updateKeys(String username, String publicKey, String encryptedPrivateKey) {
        String sql = "CALL sp_update_user_keys(?, ?, ?)";
        jdbcTemplate.update(sql, username, publicKey, encryptedPrivateKey);
    }
    
    public List<String> findAllUsernames() {
        return jdbcTemplate.queryForList("CALL sp_get_all_usernames()", String.class);
    }

    /**
     * PROJECTION: Returns only lightweight summary data for all users.
     * @return List of UserSummaryDTO objects
     */
    public List<UserSummaryDTO> findAllSummaries() {
        return jdbcTemplate.query("CALL sp_get_user_summaries()", (rs, rowNum) -> 
            new UserSummaryDTO(
                rs.getLong("id"),
                rs.getString("username"),
                rs.getString("role")
            )
        );
    }

    /**
     * PROJECTION: Returns detailed data for a specific user, excluding credentials.
     * @param id The unique identifier of the user
     * @return Optional containing UserDetailDTO if found, empty otherwise
     */
    public Optional<UserDetailDTO> findDetailById(Long id) {
        List<UserDetailDTO> results = jdbcTemplate.query("CALL sp_get_user_details(?)", (rs, rowNum) -> 
            new UserDetailDTO(
                rs.getLong("id"),
                rs.getString("username"),
                rs.getString("role"),
                rs.getString("public_key")
            ), 
            id
        );
        return results.stream().findFirst();
    }
}
