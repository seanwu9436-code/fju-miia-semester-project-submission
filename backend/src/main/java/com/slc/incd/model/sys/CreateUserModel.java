package com.slc.incd.model.sys;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.slc.incd.dao.sys.CreateUserDao;
import com.slc.incd.entity.sys.CreateUserForm;

@Component
public class CreateUserModel {

    private static final Logger log = LoggerFactory.getLogger("syslog");

    @Autowired
    private CreateUserDao createUserDao;

    public List getUserListData(String s_username, String s_first_name, String s_middle_name, String s_surname, String s_facility_id) {
        List dataList = new ArrayList();
        try {
            dataList = createUserDao.getUserListData(s_username, s_first_name, s_middle_name, s_surname, s_facility_id);
        } catch (Exception e) {
            log.info("CreateUserModel-getUserListData-e:" + e);
            e.printStackTrace();
        }
        return dataList;
    }

    public Map getUserData(String username) {
        Map patientData = new HashMap<>();
        try {
            patientData = createUserDao.getUserData(username);
        } catch (Exception e) {
            log.info("CreateUserModel-getUserData:" + e);
            e.printStackTrace();
        }
        return patientData;
    }

    public Map renewReport(CreateUserForm createUserForm, String sqlAction, String change_pwd) {
        Map resultMap = new HashMap();
        resultMap.put("ISOK", false);
        try {
            boolean isOk = false;
            if ("I".equals(sqlAction)) {
                isOk = createUserDao.insertReport(createUserForm);
            } else {
                Map reportData = getUserData(createUserForm.getUSERNAME());
                reportData.put("timestamp", System.currentTimeMillis());
                isOk = createUserDao.insertLogReport(reportData);
                if (isOk) {
                    isOk = createUserDao.updateReport(createUserForm, change_pwd);
                }
            }
            if (isOk) {
                isOk = renewUserRole(createUserForm.getMODIFY_USERNAME(), createUserForm.getUSERNAME(), createUserForm.getROLE());
            }
            resultMap.put("ISOK", isOk);
        } catch (Exception e) {
            resultMap.put("ISOK", false);
            log.info("CreateUserModel-renewReport:" + e);
            e.printStackTrace();
        }
        return resultMap;
    }

    public boolean renewUserRole(String sys_use_username, String username, String role) {
        boolean isOk = false;
        try {
            Map userRoleMap = createUserDao.getUserRole(username);
            if (null != userRoleMap.get("username") && !"".equals(userRoleMap.get("username"))) {
                userRoleMap.put("timestamp", System.currentTimeMillis());
                isOk = createUserDao.insertUserRoleLog(userRoleMap);
                if (isOk) {
                    isOk = createUserDao.deleteUserRole(username);
                }
            } else {
                isOk = true;
            }
            if (isOk) {
                isOk = createUserDao.insertUserRole(sys_use_username, username, role);
            }
        } catch (Exception e) {
            isOk = false;
            log.info("CreateUserModel-renewUserRole:" + e);
            e.printStackTrace();
        }
        return isOk;
    }
}
