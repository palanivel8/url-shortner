package com.urlshortener.repository;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.Optional;

@Repository
public class UrlRepository {

    private final JdbcTemplate jdbcTemplate;

    public UrlRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public boolean insert(
        long id,
        String code,
        String originalUrl,
        Instant expiresAt
    ) {
        int rows = jdbcTemplate.update(
            """
            INSERT INTO url_data
            (id, short_url, original_url, expires_at, created_at)
            VALUES (?, ?, ?, ?, ?)
            ON CONFLICT (short_url) DO NOTHING
            """,
            id,
            code,
            originalUrl,
            expiresAt == null ? null : Timestamp.from(expiresAt),
            Timestamp.from(Instant.now())
        );

        return rows == 1;
    }

    public Optional<UrlRecord> findByShortCode(String code) {

        return jdbcTemplate.query(
            """
            SELECT id, short_url, original_url, expires_at
            FROM url_data
            WHERE short_url = ?
            """,
            rs -> {
                if (!rs.next()) {
                    return Optional.empty();
                }

                Timestamp expiry = rs.getTimestamp("expires_at");

                return Optional.of(new UrlRecord(
                    rs.getLong("id"),
                    rs.getString("short_url"),
                    rs.getString("original_url"),
                    expiry == null ? null : expiry.toInstant()
                ));
            },
            code
        );
    }
    
    public boolean existsByShortCode(String shortCode) {
        String sql = """
            SELECT EXISTS (
                SELECT 1
                FROM url_data
                WHERE short_url = ?
            )
            """;

        Boolean exists = jdbcTemplate.queryForObject(
            sql,
            Boolean.class,
            shortCode
        );

        return Boolean.TRUE.equals(exists);
    }

    public record UrlRecord(
        long id,
        String shortCode,
        String originalUrl,
        Instant expiresAt
    ) {}
}