package com.slc.incd.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.slc.incd.entity.line.LineUserMapping;

public interface LineUserMappingRepository
        extends JpaRepository<LineUserMapping, Long> {

    @Query(value = """
            SELECT *
            FROM incd.line_user_mapping
            WHERE line_user_id = :lineUserId
            LIMIT 1
            """, nativeQuery = true)
    LineUserMapping findMappingByLineUserId(
            @Param("lineUserId") String lineUserId);
}
