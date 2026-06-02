package com.slc.incd.entity.line;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "incdthealthscreeningtbl", schema = "incd")
public class HealthScreeningRecord {

    @Id
    @Column(name = "report_no")
    private String reportNo;

    @Column(name = "case_id")
    private String caseId;

    private Integer age;
    private Double height;
    private Double weight;
    private Double bmi;
    private Integer sbp;
    private Integer dbp;
    private Integer pulse;
    private Double rbs;
    private Double fbs;
    private Double cholesterol;
    private Double hba1c;
    private Boolean smoke;
    private String drink;

    @Column(name = "cv_risk_score")
    private Integer cvRiskScore;

    @Column(name = "dm_risk_score")
    private Integer dmRiskScore;

    public String getReportNo() {
        return reportNo;
    }

    public String getCaseId() {
        return caseId;
    }

    public Integer getAge() {
        return age;
    }

    public Double getHeight() {
        return height;
    }

    public Double getWeight() {
        return weight;
    }

    public Double getBmi() {
        return bmi;
    }

    public Integer getSbp() {
        return sbp;
    }

    public Integer getDbp() {
        return dbp;
    }

    public Integer getPulse() {
        return pulse;
    }

    public Double getRbs() {
        return rbs;
    }

    public Double getFbs() {
        return fbs;
    }

    public Double getCholesterol() {
        return cholesterol;
    }

    public Double getHba1c() {
        return hba1c;
    }

    public Boolean getSmoke() {
        return smoke;
    }

    public String getDrink() {
        return drink;
    }

    public Integer getCvRiskScore() {
        return cvRiskScore;
    }

    public Integer getDmRiskScore() {
        return dmRiskScore;
    }
}
