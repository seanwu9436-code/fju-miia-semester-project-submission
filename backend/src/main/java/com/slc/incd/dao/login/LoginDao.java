package com.slc.incd.dao.login;

import java.util.Map;

public interface LoginDao {
    public Map getUserData(String username, String password);
    public int saveLoginLog(String username, String ip);
}
