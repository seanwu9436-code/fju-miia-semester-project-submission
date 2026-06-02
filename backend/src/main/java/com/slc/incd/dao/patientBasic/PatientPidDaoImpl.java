package com.slc.incd.dao.patientBasic;

import java.util.ArrayList;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.jdbc.core.namedparam.SqlParameterSource;
import org.springframework.stereotype.Component;

import com.slc.incd.common.TimeUtility;

@Component
public class PatientPidDaoImpl implements PatientPidDao {

    private static final Logger log = LoggerFactory.getLogger("ptlog");

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private NamedParameterJdbcTemplate namedParameterJdbcTemplate;

    @Override
    public List getPatientPidData(String sys_use_username,String patient_id) {
        List dataList = new ArrayList();
        StringBuffer sql = new StringBuffer();
        try {
            sql.append("select '1' as user_class,a.* ");
            sql.append("from incd.incdbpatientbasictbl a ");
            sql.append("where ");
            //sql.append("modify_username=? ");
            sql.append("modify_username=:modify_username ");
            if("".equals(patient_id)){
                sql.append("and (patient_id is null or patient_id='') ");
            }else{
                //sql.append("and patient_id=? ");
                sql.append("and patient_id=:patient_id ");
            }
            sql.append("and isdc='N' ");
            sql.append("union all " );
            sql.append("select '2' as user_class,a.* ");
            sql.append("from incd.incdbpatientbasictbl a ");
            sql.append("where ");
            //sql.append("modify_username<>? ");
            sql.append("modify_username<>:modify_username ");
            if("".equals(patient_id)){
                sql.append("and (patient_id is null or patient_id='') ");
            }else{
                //sql.append("and patient_id=? ");
                sql.append("and patient_id<>:patient_id ");
            }
            sql.append("and isdc='N' ");
            sql.append("order by user_class,create_date desc,create_time desc ");

            MapSqlParameterSource parameters = new MapSqlParameterSource();
            parameters = parameters.addValue("modify_username", sys_use_username);
            if("".equals(patient_id)){
                parameters = parameters.addValue("patient_id", patient_id);
            }
            /*
            if("".equals(patient_id)){
                //dataList = jdbcTemplate.queryForList(sql.toString(), sys_use_username);
                dataList = namedParameterJdbcTemplate.queryForList(patient_id, parameters);
            }else{
                dataList = jdbcTemplate.queryForList(sql.toString(), sys_use_username, patient_id);
            }
                */
            dataList = namedParameterJdbcTemplate.queryForList(sql.toString(), parameters);
        } catch (Exception e) {
            log.info("PatientPidDaoImpl-getPatientPidData:" + e.toString());

        }
        return dataList;
    }

    @Override
    public boolean updatePid(String case_id,String patient_id,String sys_use_username) {
        int updateCount = 0;
        try {
            StringBuffer sql = new StringBuffer();
            sql.append("UPDATE incd.incdbpatientbasictbl SET ");
            sql.append("modify_date=:modify_date,modify_time=:modify_time,modify_username=:modify_username ");
            sql.append(",patient_id=:patient_id ");
            sql.append("WHERE case_id=:case_id ");

            SqlParameterSource parameters = new MapSqlParameterSource()
                    .addValue("case_id", case_id)
                    .addValue("modify_date", TimeUtility.createDate())
                    .addValue("modify_time", TimeUtility.createTime6())
                    .addValue("modify_username", sys_use_username)
                    .addValue("patient_id", patient_id);

            updateCount = namedParameterJdbcTemplate.update(sql.toString(), parameters);

        } catch (Exception e) {
            log.info("PatientPidDaoImpl-updateReport:" + e.toString());
            updateCount = 0;
        }
        return updateCount > 0 ? true : false;
    }
}
