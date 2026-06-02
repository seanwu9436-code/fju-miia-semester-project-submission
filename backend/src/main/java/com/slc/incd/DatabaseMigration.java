package com.slc.incd;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

@Component
public class DatabaseMigration implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DatabaseMigration.class);

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Override
    public void run(String... args) throws Exception {
        log.info("Starting database migration check...");
        try {
            // Check if we are running in H2 (unit test) environment
            String dbProduct = jdbcTemplate.execute((java.sql.Connection conn) -> conn.getMetaData().getDatabaseProductName());
            if ("H2".equalsIgnoreCase(dbProduct)) {
                log.info("H2 database detected. Skipping database migrations since tables do not exist in test context.");
                return;
            }

            // For incdbpatientbasictbl
            jdbcTemplate.execute("ALTER TABLE incd.incdbpatientbasictbl ADD COLUMN IF NOT EXISTS username VARCHAR(50)");
            jdbcTemplate.execute("ALTER TABLE incd.incdbpatientbasictbl ADD COLUMN IF NOT EXISTS password VARCHAR(100)");
            jdbcTemplate.execute("ALTER TABLE incd.incdbpatientbasictbl ADD COLUMN IF NOT EXISTS city VARCHAR(50)");
            jdbcTemplate.execute("ALTER TABLE incd.incdbpatientbasictbl ADD COLUMN IF NOT EXISTS district VARCHAR(50)");

            // For incdbpatientbasiclogtbl
            jdbcTemplate.execute("ALTER TABLE incd.incdbpatientbasiclogtbl ADD COLUMN IF NOT EXISTS username VARCHAR(50)");
            jdbcTemplate.execute("ALTER TABLE incd.incdbpatientbasiclogtbl ADD COLUMN IF NOT EXISTS password VARCHAR(100)");
            jdbcTemplate.execute("ALTER TABLE incd.incdbpatientbasiclogtbl ADD COLUMN IF NOT EXISTS city VARCHAR(50)");
            jdbcTemplate.execute("ALTER TABLE incd.incdbpatientbasiclogtbl ADD COLUMN IF NOT EXISTS district VARCHAR(50)");

            log.info("Database migration completed successfully.");
        } catch (Exception e) {
            log.error("Database migration failed: ", e);
            throw e;
        }
    }
}
