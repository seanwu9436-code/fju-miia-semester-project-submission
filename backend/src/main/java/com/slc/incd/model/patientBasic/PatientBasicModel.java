package com.slc.incd.model.patientBasic;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.slc.incd.common.TimeUtility;
import com.slc.incd.common.Toolkit;
import com.slc.incd.dao.health.HealthScreeningDao;
import com.slc.incd.dao.patientBasic.PatientBasicDao;
import com.slc.incd.entity.patientBasic.PatientBasicForm;

@Component
public class PatientBasicModel {

    private static final Logger log = LoggerFactory.getLogger("ptlog");

    @Autowired
    PatientBasicDao patientBasicDao;

    @Autowired
    HealthScreeningDao healthScreeningDao;

    public List getPatientListData(String s_registered_date, String s_case_id, String s_nic, String s_pid,
            String s_first_name, String s_last_name, String s_birth) {
        return getPatientListData(s_registered_date, s_case_id, s_nic, s_pid, s_first_name, s_last_name, s_birth, "",
                "");
    }

    public List getPatientListData(String s_registered_date, String s_case_id, String s_nic, String s_pid,
            String s_first_name, String s_last_name, String s_birth, String s_city, String s_district) {
        List dataList = new ArrayList();
        try {
            dataList = patientBasicDao.getPatientListData(s_registered_date, s_case_id, s_nic, s_pid, s_first_name,
                    s_last_name, s_birth, s_city, s_district);
        } catch (Exception e) {
            log.info("PatientBasicModel-getPatientListData-e:" + e);
            e.printStackTrace();
        }
        return dataList;
    }

    public String getCaseSerial() {
        String getCaseId = "";
        try {
            String case_serial = patientBasicDao.getCaseSerial();
            getCaseId = TimeUtility.createDate() + Toolkit.appendZero(String.valueOf(case_serial), 6);// ex:20240101000002

        } catch (Exception e) {
            log.info("PatientBasicModel-getCaseSerial:" + e);
            e.printStackTrace();
        }
        return getCaseId;
    }

    public Map renewReport(PatientBasicForm PatientBasicForm, String sqlAction, String userno, String case_id,
            String tablet_case_id) {
        Map resultMap = new HashMap();
        try {
            boolean isOk = false;

            if ("I".equals(sqlAction)) { // insert資料
                isOk = patientBasicDao.insertReport(PatientBasicForm);
                resultMap.put("SAVE_ST", "I");
            } else { // upDate資料

                Map reportData = patientBasicDao.getPatientData(case_id);
                if (reportData != null && reportData.get("case_id") != null) {
                    reportData.put("TIMESTAMP", System.currentTimeMillis());
                    isOk = patientBasicDao.insertLogReport(reportData);
                } else {
                    isOk = true;
                }

                if (isOk) {
                    isOk = patientBasicDao.updateReport(PatientBasicForm);
                }
                resultMap.put("SAVE_ST", "U");
            }

            resultMap.put("ISOK", isOk);
            /*
             * resultMap.put("CASE_ID",
             * null!=receive_case_id&&!"".equals(receive_case_id)?receive_case_id:case_id);
             * if(null!=receive_case_id&&!"".equals(receive_case_id)){
             * resultMap.put("RECEIVE_CASE_ID",
             * isOk?(null==PatientBasicForm.getCASE_ID()?"":PatientBasicForm.getCASE_ID().
             * toString()):null);
             * }
             */
            resultMap.put("CASE_ID", case_id);
            if (null != tablet_case_id && !"".equals(tablet_case_id)) {
                resultMap.put("RECEIVE_CASE_ID", tablet_case_id);
            }
        } catch (Exception e) {
            log.info("PatientBasicModel-renewReport:" + e);
            resultMap.put("ISOK", false);
            resultMap.put("EXCEPTION", "PatientBasicModel-renewReport:" + e);
            e.printStackTrace();
        }
        return resultMap;
    }

    public Map getPatientData(String case_id) {
        Map patientData = new HashMap<>();
        try {
            patientData = patientBasicDao.getPatientData(case_id);
        } catch (Exception e) {
            log.info("PatientBasicModel-getPatientData:" + e);
            e.printStackTrace();
        }
        return patientData;
    }

    public Map getPatientDataByUsername(String username) {
        Map patientData = new HashMap<>();
        try {
            patientData = patientBasicDao.getPatientDataByUsername(username);
        } catch (Exception e) {
            log.info("PatientBasicModel-getPatientDataByUsername:" + e);
        }
        return patientData;
    }

    public Map pidGetPatientData(String patient_id) {
        Map patientData = new HashMap<>();
        try {
            patientData = patientBasicDao.pidGetPatientData(patient_id);
        } catch (Exception e) {
            log.info("PatientBasicModel-pidGetPatientData:" + e);
            e.printStackTrace();
        }
        return patientData;
    }

    public String queryCaseId(String first_name, String last_name, String sex, String birth) {
        String case_id = null;
        try {
            case_id = patientBasicDao.queryCaseId(first_name, last_name, sex, birth);
        } catch (Exception e) {
            log.info("PatientBasicModel-queryCaseId:" + e);
            e.printStackTrace();
        }
        return case_id;
    }

    public Map deleteData(String username, String case_id) {
        Map resultMap = new HashMap();
        try {
            boolean isOk = patientBasicDao.deleteData(username, case_id);
            if (isOk) {
                isOk = healthScreeningDao.deleteAllData(username, case_id);
            }

            resultMap.put("ISOK", isOk);

        } catch (Exception dbe) {
            resultMap.put("ISOK", false);
            resultMap.put("Data_Staus", dbe.toString());
            log.info("PatientBasicModel-deleteData:dbe:" + dbe);
            dbe.printStackTrace();
        }
        return resultMap;
    }

    public Map getPatientByCredentials(String username, String encryptedPassword) {
        Map patientData = new HashMap<>();
        try {
            patientData = patientBasicDao.getPatientByCredentials(username, encryptedPassword);
        } catch (Exception e) {
            log.info("PatientBasicModel-getPatientByCredentials:" + e);
            e.printStackTrace();
        }
        return patientData;
    }

}
