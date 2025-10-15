package com.genai.tutor.repository;

import com.genai.tutor.model.CodeSubmission;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.util.List;

@Repository
public class CodeSubmissionRepository {

    private final JdbcTemplate jdbcTemplate;

    public CodeSubmissionRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    // Save a new submission and return the generated ID
    public Long saveSubmission(String code, String language, String result) {
        String sql = "INSERT INTO submissions (code, language, result, submitted_at) VALUES (?, ?, ?, NOW())";
        KeyHolder keyHolder = new GeneratedKeyHolder();

        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, new String[] {"id"});
            ps.setString(1, code);
            ps.setString(2, language);
            ps.setString(3, result);
            return ps;
        }, keyHolder);

        return keyHolder.getKey().longValue();
    }

    // Fetch all submissions
    public List<CodeSubmission> findAll() {
        String sql = "SELECT id, code, language, result, submitted_at FROM submissions";
        return jdbcTemplate.query(sql, new BeanPropertyRowMapper<>(CodeSubmission.class));
    }
}
