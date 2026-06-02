package com.slc.incd.model.patientBasic;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.slc.incd.dao.patientBasic.PatientBasicDao;
import com.slc.incd.dao.patientBasic.PatientPidDao;

@Component
public class PatientPidModel {

    private static final Logger log = LoggerFactory.getLogger("ptlog");

    @Autowired
    PatientBasicDao patientBasicDao;

    @Autowired
    PatientPidDao patientPidDao;
    public List getPatientNoPidData(String sys_use_username){
        List dataList = new ArrayList();
        try{
            dataList = patientPidDao.getPatientPidData(sys_use_username,"");
        }catch (Exception e) {
            log.info("PatientPiddMoel-getPatientPidData-e:"+ e);
            e.printStackTrace();
        }
        return dataList;
    }

    public List getPatientPidData(String patient_id){
        List dataList = new ArrayList();
        try{
            dataList = patientPidDao.getPatientPidData("",patient_id);
        }catch (Exception e) {
            log.info("PatientPiddMoel-getPatientPidData-e:"+ e);
            e.printStackTrace();
        }
        return dataList;
    }

    public Map renewPid(String case_id,String patient_id,String sys_use_username) {
        Map resultMap = new HashMap();
        try {
            boolean isOk = false;

            Map reportData = patientBasicDao.getPatientData(case_id);
            reportData.put("TIMESTAMP", System.currentTimeMillis());
            isOk = patientBasicDao.insertLogReport(reportData);

            if (isOk) {
                isOk = patientPidDao.updatePid(case_id,patient_id,sys_use_username);
            }

            resultMap.put("SAVE_ST", "U");
            resultMap.put("ISOK", isOk);
            resultMap.put("CASE_ID", case_id);

        } catch (Exception e) {
            log.info("PatientBasicModel-renewReport:" + e);
            resultMap.put("ISOK", false);
            resultMap.put("EXCEPTION", "PatientPiddMoel-renewPid:"+e);
            e.printStackTrace();
        }
        return resultMap;
    }

}
