package com.slc.incd.repository;

import com.slc.incd.entity.line.HealthScreeningRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface HealthScreeningRecordRepository
        extends JpaRepository<HealthScreeningRecord, String> {

    @Query(value = """
            SELECT *
            FROM incd.incdthealthscreeningtbl
            WHERE (case_id = :caseId OR receive_case_id = :caseId)
              AND isdc = false
              AND status IN (10, 11)
            ORDER BY create_date DESC, create_time DESC, report_no DESC
            LIMIT 1
            """, nativeQuery = true)
    HealthScreeningRecord findByCaseId(@Param("caseId") String caseId);
}
