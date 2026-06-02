/*
package com.slc.incd.dao.sys;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.jdbc.core.namedparam.SqlParameterSource;
import org.springframework.stereotype.Component;

import com.slc.incd.entity.sys.CreateUserForm;

@Component
public class ModifyPwdDaoImpl implements ModifyPwdDao {

    private static final Logger log = LoggerFactory.getLogger("syslog");

    @Autowired
    private NamedParameterJdbcTemplate namedParameterJdbcTemplate;

    @Override
    public boolean updatePassword(CreateUserForm createUserForm) {
        int updateCount = 0;
        try {
            String inactivate = createUserForm.getINACTIVATE();
            StringBuffer sql = new StringBuffer();
            sql.append("UPDATE incd.incdbusertbl SET ");
            sql.append("password=:password");
            sql.append(",modify_date=:modify_date,modify_time=:modify_time,modify_username=:modify_username ");
            sql.append("WHERE username=:username ");

            SqlParameterSource parameters = new MapSqlParameterSource()
                    .addValue("username", createUserForm.getUSERNAME())
                    .addValue("password", createUserForm.getPASSWORD())
                    .addValue("modify_date", createUserForm.getMODIFY_DATE())
                    .addValue("modify_time", createUserForm.getMODIFY_TIME())
                    .addValue("modify_username", createUserForm.getMODIFY_USERNAME());

            updateCount = namedParameterJdbcTemplate.update(sql.toString(), parameters);

        } catch (Exception e) {
            log.info("ModifyPwdDaoImpl-updatePassword:" + e.toString());
            updateCount = 0;
        }
        return updateCount > 0 ? true : false;
    }

}
*/
