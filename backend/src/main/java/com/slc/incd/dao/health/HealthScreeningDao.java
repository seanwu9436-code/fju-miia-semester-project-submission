package com.slc.incd.dao.health;

import java.util.List;
import java.util.Map;

import com.slc.incd.entity.health.HealthScreeningForm;

public interface HealthScreeningDao {

    public List getAllData(String case_id,String order_by);
    public List pidGetAllData(String patient_id);
    public String getReportNoSerial();
    public boolean insertReport(HealthScreeningForm healthScreeningForm);
    public Map getReportData(String report_no);
    public boolean insertLogReport(Map reportData);
    public boolean updateReport(HealthScreeningForm healthScreeningForm);
    public boolean upLastRecordDate(String case_id, java.time.LocalDate last_record_date, String modify_userno);
    public boolean deleteData(String username,String report_no);
    public boolean deleteAllData(String username,String case_id);

}
