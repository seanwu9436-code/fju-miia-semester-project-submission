package com.slc.incd.entity.patientBasic;

import lombok.Data;

import java.time.LocalDate;
import java.time.LocalTime;

@Data
public class PatientBasicForm {
    private LocalDate CREATE_DATE;
    private LocalTime CREATE_TIME;
    private String CREATE_USERNAME;
    private LocalDate MODIFY_DATE;
    private LocalTime MODIFY_TIME;
    private String MODIFY_USERNAME;
    private LocalDate DC_DATE;
    private LocalTime DC_TIME;
    private String DC_USERNAME;
    private boolean ISDC;

    private String CASE_ID;
    private String NIC;
    private String MPI_ID;
    private String PATIENT_ID;
    private String FIRST_NAME;
    private String LAST_NAME;
    private String ALIAS;
    private String SEX;
    private String PHONE;
    private String PLACE_BIRTH;
    private String BIRTH;
    private Integer ESTIMATED_AGE;
    private String PASSPORT;
    private String DRIVER_LICENSE;
    private String DOCKET;
    private String EDUCATION_LEVEL;
    private String ED_LEVEL_OT;
    private Integer COUNTRY_ID;
    // private String ETHNICITY_ID;
    // private String MUNICIPALITY_ID;
    private LocalDate LAST_RECORD_DATE;
    private LocalDate RECEIVE_DATE;
    private LocalTime RECEIVE_TIME;
    private String RECEIVE_CASE_ID;
    private Integer DISTRICT_ID;
    private Integer COMMUNITY_ID;
    private String PHONE2;
    private LocalDate RECEIVE_MODIFY_DATE;
    private LocalTime RECEIVE_MODIFY_TIME;

    private String USERNAME;
    private String PASSWORD;
    private String CITY;
    private String DISTRICT;
}
