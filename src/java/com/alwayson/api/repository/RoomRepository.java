package com.alwayson.api.repository;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class RoomRepository {

    private final JdbcTemplate jdbcTemplate;

    public RoomRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public void save(String name, String createdBy) {
        jdbcTemplate.update("CALL sp_create_room(?, ?)", name, createdBy);
    }

    public List<String> findAllNames() {
        return jdbcTemplate.queryForList("CALL sp_get_all_rooms()", String.class);
    }
}
