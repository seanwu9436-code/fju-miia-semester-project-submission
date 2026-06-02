package com.slc.incd.dao.patientBasic;

import java.util.List;

public interface PatientPidDao {

    public List getPatientPidData(String sys_use_username, String patient_id);

    public boolean updatePid(String case_id, String patient_id, String sys_use_username);

}
