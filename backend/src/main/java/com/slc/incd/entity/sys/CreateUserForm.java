package com.slc.incd.entity.sys;

public class CreateUserForm {
    private String USERNAME;
    private String PASSWORD;
    private String FIRST_NAME;
    private String MIDDLE_NAME;
    private String SURNAME;
    private String JOB_ID;
    private String FACILITY_ID;
    private String CREATE_DATE; // formatted as yyyyMMdd or similar
    private String CREATE_TIME; // formatted as HHmmss
    private String CREATE_USERNAME;
    private String MODIFY_DATE;
    private String MODIFY_TIME;
    private String MODIFY_USERNAME;
    private String INACTIVATE; // "N" or "Y"
    private String INACTIVATE_DATE;
    private String INACTIVATE_TIME;
    private String INACTIVATE_USERNAME;
    private String ROLE;

    // Getters and Setters
    public String getUSERNAME() {
        return USERNAME;
    }

    public void setUSERNAME(String USERNAME) {
        this.USERNAME = USERNAME;
    }

    public String getPASSWORD() {
        return PASSWORD;
    }

    public void setPASSWORD(String PASSWORD) {
        this.PASSWORD = PASSWORD;
    }

    public String getFIRST_NAME() {
        return FIRST_NAME;
    }

    public void setFIRST_NAME(String FIRST_NAME) {
        this.FIRST_NAME = FIRST_NAME;
    }

    public String getMIDDLE_NAME() {
        return MIDDLE_NAME;
    }

    public void setMIDDLE_NAME(String MIDDLE_NAME) {
        this.MIDDLE_NAME = MIDDLE_NAME;
    }

    public String getSURNAME() {
        return SURNAME;
    }

    public void setSURNAME(String SURNAME) {
        this.SURNAME = SURNAME;
    }

    public String getJOB_ID() {
        return JOB_ID;
    }

    public void setJOB_ID(String JOB_ID) {
        this.JOB_ID = JOB_ID;
    }

    public String getFACILITY_ID() {
        return FACILITY_ID;
    }

    public void setFACILITY_ID(String FACILITY_ID) {
        this.FACILITY_ID = FACILITY_ID;
    }

    public String getCREATE_DATE() {
        return CREATE_DATE;
    }

    public void setCREATE_DATE(String CREATE_DATE) {
        this.CREATE_DATE = CREATE_DATE;
    }

    public String getCREATE_TIME() {
        return CREATE_TIME;
    }

    public void setCREATE_TIME(String CREATE_TIME) {
        this.CREATE_TIME = CREATE_TIME;
    }

    public String getCREATE_USERNAME() {
        return CREATE_USERNAME;
    }

    public void setCREATE_USERNAME(String CREATE_USERNAME) {
        this.CREATE_USERNAME = CREATE_USERNAME;
    }

    public String getMODIFY_DATE() {
        return MODIFY_DATE;
    }

    public void setMODIFY_DATE(String MODIFY_DATE) {
        this.MODIFY_DATE = MODIFY_DATE;
    }

    public String getMODIFY_TIME() {
        return MODIFY_TIME;
    }

    public void setMODIFY_TIME(String MODIFY_TIME) {
        this.MODIFY_TIME = MODIFY_TIME;
    }

    public String getMODIFY_USERNAME() {
        return MODIFY_USERNAME;
    }

    public void setMODIFY_USERNAME(String MODIFY_USERNAME) {
        this.MODIFY_USERNAME = MODIFY_USERNAME;
    }

    public String getINACTIVATE() {
        return INACTIVATE;
    }

    public void setINACTIVATE(String INACTIVATE) {
        this.INACTIVATE = INACTIVATE;
    }

    public String getINACTIVATE_DATE() {
        return INACTIVATE_DATE;
    }

    public void setINACTIVATE_DATE(String INACTIVATE_DATE) {
        this.INACTIVATE_DATE = INACTIVATE_DATE;
    }

    public String getINACTIVATE_TIME() {
        return INACTIVATE_TIME;
    }

    public void setINACTIVATE_TIME(String INACTIVATE_TIME) {
        this.INACTIVATE_TIME = INACTIVATE_TIME;
    }

    public String getINACTIVATE_USERNAME() {
        return INACTIVATE_USERNAME;
    }

    public void setINACTIVATE_USERNAME(String INACTIVATE_USERNAME) {
        this.INACTIVATE_USERNAME = INACTIVATE_USERNAME;
    }

    public String getROLE() {
        return ROLE;
    }

    public void setROLE(String ROLE) {
        this.ROLE = ROLE;
    }
}
