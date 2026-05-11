package com.alwayson.api.repository;

import com.alwayson.api.model.Message;
import com.alwayson.api.util.EncryptionUtils;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class MessageRepository {
    private final JdbcTemplate jdbcTemplate;

    public MessageRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @org.springframework.lang.NonNull
    private final RowMapper<Message> messageRowMapper = (rs, rowNum) -> {
        Message msg = new Message();
        msg.setId(rs.getLong("id"));
        msg.setRoom(rs.getString("room"));
        msg.setSender(rs.getString("sender"));
        // Decrypt content for data-at-rest requirement
        String content = rs.getString("content");
        msg.setContent(EncryptionUtils.decrypt(content));
        msg.setStatus(rs.getInt("status"));
        java.sql.Timestamp ts = rs.getTimestamp("created_at");
        msg.setCreatedAt(ts != null ? ts.toLocalDateTime()
                .format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")) : "");
        return msg;
    };

    public Long save(Message msg) {
        try {
            // Encrypt content for data-at-rest requirement
            String encryptedContent = EncryptionUtils.encrypt(msg.getContent());
            Long id = jdbcTemplate.queryForObject("CALL sp_save_message(?, ?, ?)", Long.class, msg.getRoom(), msg.getSender(), encryptedContent);
            System.out.println("[DB] Saved message to room '" + msg.getRoom() + "' with ID: " + id);
            return id;
        } catch (Exception e) {
            System.err.println("[DB ERROR] Failed to save message: " + e.getMessage());
            return null;
        }
    }

    public void updateStatus(Long id, Integer status) {
        jdbcTemplate.update("CALL sp_update_message_status(?, ?)", id, status);
    }

    public List<Message> findByRoom(String room) {
        return jdbcTemplate.query("CALL sp_get_messages_by_room(?)", messageRowMapper, room);
    }
}
