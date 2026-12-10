package com.urlshortener.service;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

@Service
public class GlobalCounterService {

    private final JdbcTemplate jdbcTemplate;

    public GlobalCounterService(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public long getNextId() {
        return jdbcTemplate.queryForObject(
            "SELECT nextval('global_counter')",
            Long.class
        );
    }
}