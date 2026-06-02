package com.slc.incd.model.login;

import java.util.HashMap;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.slc.incd.dao.login.LoginDao;

@Component
public class LoginModel {

    private static final Logger log = LoggerFactory.getLogger("loginlog");

    @Autowired
    LoginDao loginDao;

    public Map getUserData(String username, String password) {
        Map dataMap = new HashMap<>();
        try {
            dataMap = loginDao.getUserData(username, password);
        } catch (Exception e) {
            log.info("LoginModel-getUserData:username:" + username + " ; e:" + e);
        }
        return dataMap;
    }

    public int saveLoginLog(String username, String ip) {
        int dataCount = 0;
        try {
            dataCount = loginDao.saveLoginLog(username, ip);
        } catch (Exception e) {
            log.info("LoginModel-saveLoginLog:username:" + username + " ; e:" + e);
        }
        return dataCount;
    }
}
