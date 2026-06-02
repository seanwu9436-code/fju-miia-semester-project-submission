package com.slc.incd.dao.login;

import java.util.HashMap;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import com.slc.incd.common.Argon2Utility;
import com.slc.incd.common.TimeUtility;

@Component
public class LoginDaoImpl implements LoginDao {

    private static final Logger log = LoggerFactory.getLogger("loginlog");

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Override
    public Map getUserData(String username, String password) {
        Map dataMap = new HashMap();
        try {
            StringBuffer sql = new StringBuffer();
            sql.append(
                    "select a.username, a.password as password_hash, a.first_name, a.surname, a.job_id, a.facility_id, a.inactivate, b.role_id ");
            sql.append("from incd.incdbusertbl a, incd.incdtuserroletbl b ");
            sql.append("where a.username=? and a.inactivate='N' ");
            sql.append("and a.username=b.username and b.inactivate='N' ");

            Map<String, Object> dbUser = jdbcTemplate.queryForMap(sql.toString(), username);
            if (dbUser != null && dbUser.containsKey("password_hash")) {
                String storedHash = (String) dbUser.get("password_hash");

                // 🔒 運用 Argon2Utility 校驗密碼（含舊版 SHA-1 fallback 相容）
                if (Argon2Utility.verify(storedHash, password)) {
                    dataMap = new HashMap(dbUser);
                    dataMap.remove("password_hash"); // 基於資安防護移除密碼雜湊值
                } else {
                    log.info("LoginDaoImpl-getUserData: 密碼校驗未通過, username: " + username);
                }
            }

        } catch (Exception e) {
            log.info("LoginDaoImpl-getUserData:" + e.toString());
        }
        return dataMap;
    }

    @Override
    public int saveLoginLog(String username, String ip) {
        int dataCount = 0;
        StringBuffer sql = new StringBuffer();

        try {
            sql.append("insert into incd.incdtsysloginlogtbl (login_date, logi_time, username, ip) VALUES (?,?,?,?) ");
            dataCount = jdbcTemplate.update(sql.toString(),
                    new Object[] { TimeUtility.createDate(), TimeUtility.createTime6(), username, ip });
        } catch (Exception e) {
            log.info("LoginDaoImpl-saveLoginLog:" + e.toString() + " (data:" + TimeUtility.createDate() + " ,time:"
                    + TimeUtility.createTime6() + ", username:" + username + " ,ip: " + ip + " )");
        }
        return dataCount;
    }
}
