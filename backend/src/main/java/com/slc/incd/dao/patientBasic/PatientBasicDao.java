package com.slc.incd.dao.patientBasic;

import java.util.List;
import java.util.Map;

import com.slc.incd.entity.patientBasic.PatientBasicForm;

public interface PatientBasicDao {
    public List getPatientListData(String s_registered_date,String s_case_id,String s_nic,String s_pid,String s_first_name,String s_last_name,String s_birth);
    public List getPatientListData(String s_registered_date,String s_case_id,String s_nic,String s_pid,String s_first_name,String s_last_name,String s_birth,String s_city,String s_district);
    public String getCaseSerial();
    public boolean insertReport(PatientBasicForm PatientBasicForm);
    public Map getPatientData(String case_id);
    public Map getPatientDataByUsername(String username);
    public Map pidGetPatientData(String patient_id);
    public Map getPatientByCredentials(String username, String encryptedPassword);
    public boolean insertLogReport(Map reportData);
    public boolean updateReport(PatientBasicForm PatientBasicForm);
    public String queryCaseId(String first_name,String last_name,String sex,String birth);
    public boolean deleteData(String username,String case_id);

}
