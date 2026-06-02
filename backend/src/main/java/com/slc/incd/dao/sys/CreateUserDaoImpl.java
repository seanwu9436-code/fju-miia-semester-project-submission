
package com.slc.incd.dao.sys;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.jdbc.core.namedparam.SqlParameterSource;
import org.springframework.stereotype.Component;

import com.slc.incd.common.TimeUtility;
import com.slc.incd.entity.sys.CreateUserForm;

@Component
public class CreateUserDaoImpl implements CreateUserDao {

    private static final Logger log = LoggerFactory.getLogger("syslog");

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private NamedParameterJdbcTemplate namedParameterJdbcTemplate;

    @Override
    public List getUserListData(String s_username, String s_first_name, String s_middle_name, String s_surname,
            String s_facility_id) {
        List dataList = new ArrayList();
        StringBuffer sql = new StringBuffer();
        try {
            StringBuffer st_rule = new StringBuffer();
            String stObj1 = null;
            String stObj2 = null;
            String stObj3 = null;
            String stObj4 = null;
            String stObj5 = null;

            int stobjCount = 0;

            sql.append("select a.* ");
            sql.append(",(select aa.job_name from incd.incdbjobstbl aa where aa.job_id=a.job_id) ");
            sql.append(
                    ",(select aa.facility_name from incd.incdbfacilitiestbl aa where aa.facility_id=a.facility_id) ");
            sql.append("from incd.incdbusertbl a where ");

            if (!"".equals(s_username)) {
                st_rule.append("a.username=? ");
                stObj1 = s_username;
                stobjCount++;
            }

            if (!"".equals(s_first_name)) {
                stobjCount++;
                if (stobjCount == 2) {
                    stObj2 = s_first_name;
                } else {
                    stObj1 = s_first_name;
                }
                st_rule.append((st_rule.length() > 0 ? " and " : "") + "a.first_name=? ");
            }
            if (!"".equals(s_middle_name)) {
                stobjCount++;
                if (stobjCount == 3) {
                    stObj3 = s_middle_name;
                } else if (stobjCount == 2) {
                    stObj2 = s_middle_name;
                } else {
                    stObj1 = s_middle_name;
                }
                st_rule.append((st_rule.length() > 0 ? " and " : "") + "a.middle_name=? ");

            }
            if (!"".equals(s_surname)) {
                stobjCount++;
                if (stobjCount == 4) {
                    stObj4 = s_surname;
                } else if (stobjCount == 3) {
                    stObj3 = s_surname;
                } else if (stobjCount == 2) {
                    stObj2 = s_surname;
                } else {
                    stObj1 = s_surname;
                }
                st_rule.append((st_rule.length() > 0 ? " and " : "") + "a.surname=? ");
            }

            if (!"".equals(s_facility_id)) {
                stobjCount++;
                if (stobjCount == 5) {
                    stObj5 = s_facility_id;
                } else if (stobjCount == 4) {
                    stObj4 = s_facility_id;
                } else if (stobjCount == 3) {
                    stObj3 = s_facility_id;
                } else if (stobjCount == 2) {
                    stObj2 = s_facility_id;
                } else {
                    stObj1 = s_facility_id;
                }
                st_rule.append((st_rule.length() > 0 ? " and " : "") + "a.facility_id=? ");
            }

            sql.append(st_rule.toString());
            sql.append("order by a.username ");
            if (stobjCount == 5) {
                dataList = jdbcTemplate.queryForList(sql.toString(), stObj1, stObj2, stObj3, stObj4, stObj5);
            } else if (stobjCount == 4) {
                dataList = jdbcTemplate.queryForList(sql.toString(), stObj1, stObj2, stObj3, stObj4);
            } else if (stobjCount == 3) {
                dataList = jdbcTemplate.queryForList(sql.toString(), stObj1, stObj2, stObj3);
            } else if (stobjCount == 2) {
                dataList = jdbcTemplate.queryForList(sql.toString(), stObj1, stObj2);
            } else {
                dataList = jdbcTemplate.queryForList(sql.toString(), stObj1);
            }

        } catch (Exception e) {
            log.info("CreateUserDaoImpl-getUserListData:" + e.toString());

        }
        return dataList;
    }

    @Override
    public Map getUserData(String username) {
        Map dataMap = new HashMap();
        try {
            StringBuffer sql = new StringBuffer();

            sql.append("select a.* ");
            sql.append(",(select aa.role_id from incd.incdtuserroletbl aa where aa.username=a.username) ");
            sql.append(",(select aa.job_name from incd.incdbjobstbl aa where aa.job_id=a.job_id) ");
            sql.append(
                    ",(select aa.facility_name from incd.incdbfacilitiestbl aa where aa.facility_id=a.facility_id) ");
            sql.append("from incd.incdbusertbl a where username=? ");
            dataMap = jdbcTemplate.queryForMap(sql.toString(), username);

        } catch (Exception e) {
            log.info("CreateUserDaoImpl-getUserData:" + e.toString());

        }
        return dataMap;
    }

    @Override
    public boolean insertReport(CreateUserForm createUserForm) {
        int updateCount = 0;
        try {
            StringBuffer sql = new StringBuffer();
            sql.append("INSERT INTO incd.incdbusertbl (");
            sql.append("username,password,first_name,surname,job_id,facility_id");
            sql.append(",create_date,create_time,create_username,modify_date,modify_time,modify_username,inactivate");
            sql.append(")");
            sql.append(" VALUES (");
            sql.append(":username,:password,:first_name,:surname,:job_id,:facility_id");
            sql.append(
                    ",:create_date,:create_time,:create_username,:modify_date,:modify_time,:modify_username,:inactivate");
            sql.append(")");

            SqlParameterSource parameters = new MapSqlParameterSource()
                    .addValue("username", createUserForm.getUSERNAME())
                    .addValue("password", createUserForm.getPASSWORD())
                    .addValue("first_name", createUserForm.getFIRST_NAME())
                    .addValue("surname", createUserForm.getSURNAME())
                    .addValue("job_id", createUserForm.getJOB_ID())
                    .addValue("facility_id", createUserForm.getFACILITY_ID())
                    .addValue("create_date", createUserForm.getCREATE_DATE())
                    .addValue("create_time", createUserForm.getCREATE_TIME())
                    .addValue("create_username", createUserForm.getCREATE_USERNAME())
                    .addValue("modify_date", createUserForm.getMODIFY_DATE())
                    .addValue("modify_time", createUserForm.getMODIFY_TIME())
                    .addValue("modify_username", createUserForm.getMODIFY_USERNAME())
                    .addValue("inactivate", createUserForm.getINACTIVATE());

            updateCount = namedParameterJdbcTemplate.update(sql.toString(), parameters);

        } catch (Exception e) {
            log.info("CreateUserDaoImpl-insertReport:" + e.toString());
            updateCount = 0;
        }
        return updateCount > 0 ? true : false;
    }

    @Override
    public boolean updateReport(CreateUserForm createUserForm, String change_pwd) {
        int updateCount = 0;
        try {
            String inactivate = createUserForm.getINACTIVATE();
            StringBuffer sql = new StringBuffer();
            sql.append("UPDATE incd.incdbusertbl SET ");
            if ("1".equals(change_pwd)) {
                sql.append("password=:password,");
            }
            sql.append("first_name=:first_name,surname=:surname");
            sql.append(",job_id=:job_id,facility_id=:facility_id");
            sql.append(",modify_date=:modify_date,modify_time=:modify_time,modify_username=:modify_username ");
            sql.append(",inactivate=:inactivate ");
            if ("Y".equals(inactivate)) {
                sql.append(
                        ",inactivate_date=:inactivate_date,inactivate_time=:inactivate_time,inactivate_username=:inactivate_username ");
            }
            sql.append("WHERE username=:username ");

            SqlParameterSource parameters = new MapSqlParameterSource()
                    .addValue("username", createUserForm.getUSERNAME())
                    .addValue("password", createUserForm.getPASSWORD())
                    .addValue("first_name", createUserForm.getFIRST_NAME())
                    .addValue("surname", createUserForm.getSURNAME())
                    .addValue("job_id", createUserForm.getJOB_ID())
                    .addValue("facility_id", createUserForm.getFACILITY_ID())
                    .addValue("modify_date", createUserForm.getMODIFY_DATE())
                    .addValue("modify_time", createUserForm.getMODIFY_TIME())
                    .addValue("modify_username", createUserForm.getMODIFY_USERNAME())
                    .addValue("inactivate", inactivate)
                    .addValue("inactivate_date", createUserForm.getINACTIVATE_DATE())
                    .addValue("inactivate_time", createUserForm.getINACTIVATE_TIME())
                    .addValue("inactivate_username", createUserForm.getINACTIVATE_USERNAME());

            updateCount = namedParameterJdbcTemplate.update(sql.toString(), parameters);

        } catch (Exception e) {
            log.info("CreateUserDaoImpl-updateReport:" + e.toString());
            updateCount = 0;
        }
        return updateCount > 0 ? true : false;
    }

    @Override
    public boolean insertLogReport(Map reportData) {
        int updateCount = 0;
        try {
            StringBuffer sql = new StringBuffer();
            sql.append("INSERT INTO incd.incdbuserlogtbl (");
            sql.append("timestamp,username,password,first_name,middle_name,surname,job_id,facility_id");
            sql.append(",create_date,create_time,create_username,modify_date,modify_time,modify_username,inactivate");
            sql.append(",inactivate_date,inactivate_time,inactivate_username");
            sql.append(")");
            sql.append(" VALUES (");
            sql.append(":timestamp,:username,:password,:first_name,:middle_name,:surname,:job_id,:facility_id");
            sql.append(
                    ",:create_date,:create_time,:create_username,:modify_date,:modify_time,:modify_username,:inactivate");
            sql.append(",:inactivate_date,:inactivate_time,:inactivate_username");
            sql.append(")");
            MapSqlParameterSource input_data = new MapSqlParameterSource();
            // input_data.addValue("timestamp", reportData.get("timestamp"));
            for (Object key : reportData.keySet()) {
                // parameters.addValue(key.toString(),reportData.get(key.toString()));
                input_data.addValue(key.toString(), reportData.get(key.toString()));
            }
            SqlParameterSource parameters = input_data;
            updateCount = namedParameterJdbcTemplate.update(sql.toString(), parameters);

        } catch (Exception e) {
            log.info("CreateUserDaoImpl-insertLogReport:" + e.toString());
            updateCount = 0;
        }
        return updateCount > 0 ? true : false;
    }

    @Override
    public Map getUserRole(String username) {
        Map dataMap = new HashMap();
        try {
            StringBuffer sql = new StringBuffer();

            sql.append("select * from incd.incdtuserroletbl a where username=? ");
            dataMap = jdbcTemplate.queryForMap(sql.toString(), username);

        } catch (Exception e) {
            log.info("CreateUserDaoImpl-getUserRole:" + e.toString());

        }
        return dataMap;
    }

    @Override
    public boolean insertUserRoleLog(Map userRoleData) {
        int updateCount = 0;
        try {
            StringBuffer sql = new StringBuffer();
            sql.append("INSERT INTO incd.incdtuserrolelogtbl (");
            sql.append("timestamp,username,role_id,create_date,create_time,create_username ");
            sql.append(",inactivate,inactivate_date,inactivate_time,inactivate_username ");
            sql.append(")");
            sql.append(" VALUES (");
            sql.append(":timestamp,:username,:role_id,:create_date,:create_time,:create_username ");
            sql.append(",:inactivate,:inactivate_date,:inactivate_time,:inactivate_username ");
            sql.append(")");
            MapSqlParameterSource input_data = new MapSqlParameterSource();
            for (Object key : userRoleData.keySet()) {
                input_data.addValue(key.toString(), userRoleData.get(key.toString()));
            }
            SqlParameterSource parameters = input_data;
            updateCount = namedParameterJdbcTemplate.update(sql.toString(), parameters);

        } catch (Exception e) {
            log.info("CreateUserDaoImpl-insertUserRoleLog:" + e.toString());
            updateCount = 0;
        }
        return updateCount > 0 ? true : false;
    }

    @Override
    public boolean deleteUserRole(String username) {
        int updateCount = 0;
        try {
            StringBuffer sql = new StringBuffer();
            sql.append("DELETE FROM incd.incdtuserroletbl WHERE username=? ");
            updateCount = jdbcTemplate.update(sql.toString(), username);

        } catch (Exception e) {
            log.info("CreateUserDaoImpl-insertUserRoleLog:" + e.toString());
            updateCount = 0;
        }
        return updateCount > 0 ? true : false;
    }

    @Override
    public boolean insertUserRole(String sys_use_username, String username, String role) {
        int updateCount = 0;
        String now_date = TimeUtility.createDate();
        String now_time = TimeUtility.createTime6();
        try {
            StringBuffer sql = new StringBuffer();
            sql.append("INSERT INTO incd.incdtuserroletbl (");
            sql.append("username,role_id,create_date,create_time,create_username,inactivate");
            sql.append(")");
            sql.append(" VALUES (");
            sql.append(":username,:role_id,:create_date,:create_time,:create_username,:inactivate");
            sql.append(")");

            SqlParameterSource parameters = new MapSqlParameterSource()
                    .addValue("username", username)
                    .addValue("role_id", role)
                    .addValue("create_date", now_date)
                    .addValue("create_time", now_time)
                    .addValue("create_username", sys_use_username)
                    .addValue("inactivate", 'N');

            updateCount = namedParameterJdbcTemplate.update(sql.toString(), parameters);

        } catch (Exception e) {
            log.info("CreateUserDaoImpl-insertReport:" + e.toString());
            updateCount = 0;
        }
        return updateCount > 0 ? true : false;
    }

}
