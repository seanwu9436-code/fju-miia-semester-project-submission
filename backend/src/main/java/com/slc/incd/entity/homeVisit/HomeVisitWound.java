package com.slc.incd.entity.homeVisit;

import lombok.Data;

import java.time.LocalDate;
import java.time.LocalTime;

@Data
public class HomeVisitWound {

    public String SQL_ACTION;
    public LocalDate RECORD_DATE;
    public LocalTime RECORD_TIME;
    public String CASE_ID;
    public String REPORT_NO;
    public Integer WOUND_SORT;
    public Double WOUND_LENGTH;
    public Double WOUND_WIDTH;
    public Double WOUND_DEPTH;
    public String IMAGE_NAME;
}
