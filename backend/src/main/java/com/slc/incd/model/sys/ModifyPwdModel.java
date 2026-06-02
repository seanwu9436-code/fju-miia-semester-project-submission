/*
package com.slc.incd.model.sys;

import java.util.HashMap;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.slc.incd.dao.sys.CreateUserDao;
import com.slc.incd.dao.sys.ModifyPwdDao;
import com.slc.incd.entity.sys.CreateUserForm;

@Component
public class ModifyPwdModel {

    private static final Logger log = LoggerFactory.getLogger("syslog");

    @Autowired
    CreateUserModel createUserModel;

    @Autowired
    CreateUserDao createUserDao;

    @Autowired
    ModifyPwdDao modifyPwdDao;

    public Map renewPassword(CreateUserForm createUserForm) {
        Map resultMap = new HashMap();
        resultMap.put("ISOK", false);
        try {

            boolean isOk = false;

            Map reportData = createUserModel.getUserData(createUserForm.getUSERNAME());
            reportData.put("timestamp", System.currentTimeMillis());
            isOk = createUserDao.insertLogReport(reportData);

            if (isOk) {
                isOk = modifyPwdDao.updatePassword(createUserForm);
            }

            resultMap.put("ISOK", isOk);
        } catch (Exception e) {
            resultMap.put("ISOK", false);
            log.info("ModifyPwdModel-renewPassword:" + e);
            e.printStackTrace();
        }
        return resultMap;
    }
}
*/
