package com.slc.incd.repository;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class PatientBasicRepository {

    private final JdbcTemplate jdbcTemplate;

    public PatientBasicRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public int countByCaseId(String caseId) {
        String sql = """
                SELECT COUNT(*)
                FROM incd.incdbpatientbasictbl
                WHERE case_id = ?
                """;

        Integer count = jdbcTemplate.queryForObject(sql, Integer.class, caseId);

        return count == null ? 0 : count;
    }
}
