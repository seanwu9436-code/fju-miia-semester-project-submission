package com.slc.incd.dao.patientBasic;

import java.time.LocalDate;
import java.time.LocalTime;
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

import com.slc.incd.common.Argon2Utility;
import com.slc.incd.entity.patientBasic.PatientBasicForm;

@Component
public class PatientBasicDaoImpl implements PatientBasicDao {

    private static final Logger log = LoggerFactory.getLogger("ptlog");

    private LocalDate parseBirthDate(String birth) {
        if (birth == null || birth.isEmpty())
            return null;
        String s = birth.replace("-", "");
        if (s.length() != 8)
            return null;
        try {
            return LocalDate.parse(s, java.time.format.DateTimeFormatter.ofPattern("yyyyMMdd"));
        } catch (Exception e) {
            return null;
        }
    }

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private NamedParameterJdbcTemplate namedParameterJdbcTemplate;

    @Override
    public List getPatientListData(String s_registered_date, String s_case_id, String s_nic, String s_pid,
            String s_first_name, String s_last_name, String s_birth) {
        return getPatientListData(s_registered_date, s_case_id, s_nic, s_pid, s_first_name, s_last_name, s_birth, "",
                "");
    }

    @Override
    public List getPatientListData(String s_registered_date, String s_case_id, String s_nic, String s_pid,
            String s_first_name, String s_last_name, String s_birth, String s_city, String s_district) {
        List dataList = new ArrayList();
        StringBuffer sql = new StringBuffer();
        try {
            List<Object> params = new ArrayList<>();

            sql.append("select a.* ");
            sql.append(
                    ",(select report_no from incd.incdthealthscreeningtbl where case_id=a.case_id and status in (1,2) order by create_date desc,create_time desc fetch first 1 rows only) ");
            sql.append(",(select community_name from incd.incdbcommunitytbl where community_id=a.community_id) ");
            sql.append("from incd.incdbpatientbasictbl a ");

            List<String> whereClauses = new ArrayList<>();
            if (s_registered_date != null && !"".equals(s_registered_date)) {
                whereClauses.add("a.create_date=? ");
                params.add(s_registered_date);
            }
            if (s_case_id != null && !"".equals(s_case_id)) {
                whereClauses.add("a.case_id=? ");
                params.add(s_case_id);
            }
            if (s_nic != null && !"".equals(s_nic)) {
                whereClauses.add("a.nic=? ");
                params.add(s_nic);
            }
            if (s_pid != null && !"".equals(s_pid)) {
                whereClauses.add("a.patient_id=? ");
                params.add(s_pid);
            }
            // 🔒 【Bug 修正】轉換為大寫以精準對齊 SQL UPPER()
            if (s_first_name != null && !"".equals(s_first_name)) {
                whereClauses.add("UPPER(a.first_name)=? ");
                params.add(s_first_name.toUpperCase());
            }
            if (s_last_name != null && !"".equals(s_last_name)) {
                whereClauses.add("UPPER(a.last_name)=? ");
                params.add(s_last_name.toUpperCase());
            }
            if (s_birth != null && !"".equals(s_birth)) {
                whereClauses.add("a.birth=? ");
                try {
                    java.time.LocalDate birthDate = java.time.LocalDate.parse(s_birth,
                            java.time.format.DateTimeFormatter.ofPattern("yyyyMMdd"));
                    params.add(birthDate);
                } catch (Exception parseEx) {
                    params.add(s_birth);
                }
            }
            if (s_city != null && !"".equals(s_city.trim())) {
                whereClauses.add("a.city LIKE ? ");
                params.add("%" + s_city.trim() + "%");
            }
            if (s_district != null && !"".equals(s_district.trim())) {
                whereClauses.add("a.district LIKE ? ");
                params.add("%" + s_district.trim() + "%");
            }

            whereClauses.add("a.isdc=false ");

            sql.append("where ").append(String.join(" and ", whereClauses));
            sql.append("order by a.case_id ");
            dataList = jdbcTemplate.queryForList(sql.toString(), params.toArray());

        } catch (Exception e) {
            log.info("PatientBasicDaoImpl-getPatientListData:" + e.toString());
        }
        return dataList;
    }

    @Override
    public String getCaseSerial() {
        String case_serial = "";
        StringBuffer sql = new StringBuffer();
        sql.append("SELECT nextval('incd.case_serial')");
        try {
            Object res = jdbcTemplate.queryForObject(sql.toString(), Object.class);
            if (res != null) {
                case_serial = res.toString();
            }
        } catch (Exception e) {
            log.info("PatientBasicDaoImpl-getCaseSerial:" + e.toString());
        }
        return case_serial;
    }

    @Override
    public boolean insertReport(PatientBasicForm patientBasicForm) {
        int updateCount = 0;
        try {
            StringBuffer sql = new StringBuffer();
            sql.append("INSERT INTO incd.incdbpatientbasictbl (");
            sql.append("case_id,create_date,create_time,create_username,modify_date,modify_time,modify_username,isdc ");
            sql.append(",nic,mpi_id,patient_id,first_name,last_name,alias,sex,phone,place_birth ");
            sql.append(",birth,estimated_age,passport,driver_license,docket,education_level,ed_level_ot,country_id ");
            sql.append(",district_id,community_id,receive_date,receive_time,receive_case_id,phone2 ");
            sql.append(",receive_modify_date,receive_modify_time ");
            sql.append(",username,password,city,district ");
            sql.append(")");
            sql.append(" VALUES (");
            sql.append(
                    ":case_id,:create_date,:create_time,:create_username,:modify_date,:modify_time,:modify_username,:isdc ");
            sql.append(",:nic,:mpi_id,:patient_id,:first_name,:last_name,:alias,:sex,:phone,:place_birth ");
            sql.append(
                    ",:birth,:estimated_age,:passport,:driver_license,:docket,:education_level,:ed_level_ot,:country_id ");
            sql.append(",:district_id,:community_id,:receive_date,:receive_time,:receive_case_id,:phone2 ");
            sql.append(",:receive_modify_date,:receive_modify_time ");
            sql.append(",:username,:password,:city,:district ");
            sql.append(")");

            SqlParameterSource parameters = new MapSqlParameterSource()
                    .addValue("case_id", patientBasicForm.getCASE_ID())
                    .addValue("create_date", patientBasicForm.getCREATE_DATE())
                    .addValue("create_time", patientBasicForm.getCREATE_TIME())
                    .addValue("create_username", patientBasicForm.getCREATE_USERNAME())
                    .addValue("modify_date", patientBasicForm.getMODIFY_DATE())
                    .addValue("modify_time", patientBasicForm.getMODIFY_TIME())
                    .addValue("modify_username", patientBasicForm.getMODIFY_USERNAME())
                    .addValue("isdc", patientBasicForm.isISDC())
                    .addValue("nic", patientBasicForm.getNIC())
                    .addValue("mpi_id", patientBasicForm.getMPI_ID())
                    .addValue("patient_id", patientBasicForm.getPATIENT_ID())
                    .addValue("first_name", patientBasicForm.getFIRST_NAME())
                    .addValue("last_name", patientBasicForm.getLAST_NAME())
                    .addValue("alias", patientBasicForm.getALIAS())
                    .addValue("sex", patientBasicForm.getSEX())
                    .addValue("phone", patientBasicForm.getPHONE())
                    .addValue("place_birth", patientBasicForm.getPLACE_BIRTH())
                    .addValue("birth", parseBirthDate(patientBasicForm.getBIRTH()))
                    .addValue("estimated_age", patientBasicForm.getESTIMATED_AGE())
                    .addValue("passport", patientBasicForm.getPASSPORT())
                    .addValue("driver_license", patientBasicForm.getDRIVER_LICENSE())
                    .addValue("docket", patientBasicForm.getDOCKET())
                    .addValue("education_level", patientBasicForm.getEDUCATION_LEVEL())
                    .addValue("ed_level_ot", patientBasicForm.getED_LEVEL_OT())
                    .addValue("country_id", patientBasicForm.getCOUNTRY_ID())
                    .addValue("district_id", patientBasicForm.getDISTRICT_ID())
                    .addValue("community_id", patientBasicForm.getCOMMUNITY_ID())
                    .addValue("receive_date", patientBasicForm.getRECEIVE_DATE())
                    .addValue("receive_time", patientBasicForm.getRECEIVE_TIME())
                    .addValue("receive_case_id", patientBasicForm.getRECEIVE_CASE_ID())
                    .addValue("phone2", patientBasicForm.getPHONE2())
                    .addValue("receive_modify_date", patientBasicForm.getRECEIVE_MODIFY_DATE())
                    .addValue("receive_modify_time", patientBasicForm.getRECEIVE_MODIFY_TIME())
                    .addValue("username", patientBasicForm.getUSERNAME())
                    .addValue("password", patientBasicForm.getPASSWORD())
                    .addValue("city", patientBasicForm.getCITY())
                    .addValue("district", patientBasicForm.getDISTRICT());

            // 🟢 【修正】使用 sql.toString()
            updateCount = namedParameterJdbcTemplate.update(sql.toString(), parameters);

        } catch (Exception e) {
            log.info("PatientBasicDaoImpl-insertReport: ", e);
            updateCount = 0;
        }
        return updateCount > 0;
    }

    @Override
    public Map getPatientData(String case_id) {
        Map dataMap = new HashMap();
        try {
            StringBuffer sql = new StringBuffer();
            sql.append("select * from incd.incdbpatientbasictbl where case_id=? ");
            dataMap = jdbcTemplate.queryForMap(sql.toString(), case_id);
        } catch (Exception e) {
            log.info("PatientBasicDaoImpl-getPatientData:" + e.toString());
        }
        return dataMap;
    }

    @Override
    public Map getPatientDataByUsername(String username) {
        Map dataMap = new HashMap();
        try {
            List<Map<String, Object>> list = jdbcTemplate.queryForList(
                    "select * from incd.incdbpatientbasictbl where username=? and isdc=false ", username);
            if (list != null && !list.isEmpty()) {
                dataMap = list.get(0);
            }
        } catch (Exception e) {
            log.info("PatientBasicDaoImpl-getPatientDataByUsername:" + e.toString());
        }
        return dataMap;
    }

    @Override
    public Map pidGetPatientData(String patient_id) {
        Map dataMap = new HashMap();
        try {
            StringBuffer sql = new StringBuffer();
            sql.append("select * from incd.incdbpatientbasictbl where patient_id=? ");
            dataMap = jdbcTemplate.queryForMap(sql.toString(), patient_id);
        } catch (Exception e) {
            log.info("PatientBasicDaoImpl-pidGetPatientData:" + e.toString());
        }
        return dataMap;
    }

    @Override
    public String queryCaseId(String first_name, String last_name, String sex, String birth) {
        String case_id = null;
        StringBuffer sql = new StringBuffer();
        sql.append(
                "SELECT case_id from incd.incdbpatientbasictbl where first_name=? and last_name=? and sex=? and birth=? ");
        try {
            java.time.LocalDate birthDate = null;
            if (birth != null && !birth.isEmpty()) {
                birthDate = java.time.LocalDate.parse(birth, java.time.format.DateTimeFormatter.ofPattern("yyyyMMdd"));
            }
            java.util.List<String> results = jdbcTemplate.queryForList(sql.toString(), String.class, first_name,
                    last_name, sex, birthDate);
            case_id = results.isEmpty() ? "" : results.get(0);
        } catch (Exception e) {
            log.info("PatientBasicDaoImpl-queryCaseId: ", e);
        }
        return null == case_id ? "" : case_id;
    }

    @Override
    public boolean insertLogReport(Map reportData) {
        int updateCount = 0;
        try {
            String case_id = reportData.get("case_id").toString();
            updateCount = jdbcTemplate.update(
                    "INSERT INTO incd.incdbpatientbasiclogtbl " +
                            "(\"timestamp\",case_id,nic,mpi_id,patient_id,first_name,last_name,alias,sex,phone,place_birth,birth,"
                            +
                            "estimated_age,passport,driver_license,docket,education_level,ed_level_ot,country_id,ethnicity_id,"
                            +
                            "district_id,community_id,last_record_date,receive_date,receive_time,receive_case_id," +
                            "create_date,create_time,create_username,modify_date,modify_time,modify_username," +
                            "isdc,dc_date,dc_time,dc_username,phone2,receive_modify_date,receive_modify_time,username,password,city,district) "
                            +
                            "SELECT CURRENT_TIMESTAMP,case_id,nic,mpi_id,patient_id,first_name,last_name,alias,sex,phone,place_birth,birth,"
                            +
                            "estimated_age,passport,driver_license,docket,education_level,ed_level_ot,country_id,ethnicity_id,"
                            +
                            "district_id,community_id,last_record_date,receive_date,receive_time,receive_case_id," +
                            "create_date,create_time,create_username,modify_date,modify_time,modify_username," +
                            "isdc,dc_date,dc_time,dc_username,phone2,receive_modify_date,receive_modify_time,username,password,city,district "
                            +
                            "FROM incd.incdbpatientbasictbl WHERE case_id=?",
                    case_id);
        } catch (Exception e) {
            log.info("PatientBasicDaoImpl-insertLogReport:" + e.toString());
            updateCount = 0;
        }
        return updateCount > 0;
    }

    @Override
    public boolean updateReport(PatientBasicForm patientBasicForm) {
        int updateCount = 0;
        try {
            StringBuffer sql = new StringBuffer();
            sql.append("UPDATE incd.incdbpatientbasictbl SET ");
            sql.append("modify_date=:modify_date,modify_time=:modify_time,modify_username=:modify_username ");
            sql.append(",nic=:nic,mpi_id=:mpi_id,patient_id=:patient_id,first_name=:first_name,last_name=:last_name ");
            sql.append(
                    ",alias=:alias,sex=:sex,phone=:phone,place_birth=:place_birth,birth=:birth,estimated_age=:estimated_age,passport=:passport ");
            sql.append(
                    ",driver_license=:driver_license,docket=:docket,education_level=:education_level,ed_level_ot=:ed_level_ot,country_id=:country_id ");
            sql.append(",district_id=:district_id,community_id=:community_id ");
            sql.append(
                    ",receive_modify_date=:receive_modify_date,receive_modify_time=:receive_modify_time,receive_case_id=:receive_case_id ");
            sql.append(",phone2=:phone2 ");
            sql.append(",username=:username,password=:password,city=:city,district=:district ");
            sql.append("WHERE case_id=:case_id ");

            SqlParameterSource parameters = new MapSqlParameterSource()
                    .addValue("case_id", patientBasicForm.getCASE_ID())
                    .addValue("modify_date", patientBasicForm.getMODIFY_DATE())
                    .addValue("modify_time", patientBasicForm.getMODIFY_TIME())
                    .addValue("modify_username", patientBasicForm.getMODIFY_USERNAME())
                    .addValue("nic", patientBasicForm.getNIC())
                    .addValue("mpi_id", patientBasicForm.getMPI_ID())
                    .addValue("patient_id", patientBasicForm.getPATIENT_ID())
                    .addValue("first_name", patientBasicForm.getFIRST_NAME())
                    .addValue("last_name", patientBasicForm.getLAST_NAME())
                    .addValue("alias", patientBasicForm.getALIAS())
                    .addValue("sex", patientBasicForm.getSEX())
                    .addValue("phone", patientBasicForm.getPHONE())
                    .addValue("place_birth", patientBasicForm.getPLACE_BIRTH())
                    .addValue("birth", parseBirthDate(patientBasicForm.getBIRTH()))
                    .addValue("estimated_age", patientBasicForm.getESTIMATED_AGE())
                    .addValue("passport", patientBasicForm.getPASSPORT())
                    .addValue("driver_license", patientBasicForm.getDRIVER_LICENSE())
                    .addValue("docket", patientBasicForm.getDOCKET())
                    .addValue("education_level", patientBasicForm.getEDUCATION_LEVEL())
                    .addValue("ed_level_ot", patientBasicForm.getED_LEVEL_OT())
                    .addValue("country_id", patientBasicForm.getCOUNTRY_ID())
                    .addValue("district_id", patientBasicForm.getDISTRICT_ID())
                    .addValue("community_id", patientBasicForm.getCOMMUNITY_ID())
                    .addValue("receive_modify_date", patientBasicForm.getRECEIVE_MODIFY_DATE())
                    .addValue("receive_modify_time", patientBasicForm.getRECEIVE_MODIFY_TIME())
                    .addValue("receive_case_id", patientBasicForm.getRECEIVE_CASE_ID())
                    .addValue("phone2", patientBasicForm.getPHONE2())
                    .addValue("username", patientBasicForm.getUSERNAME())
                    .addValue("password", patientBasicForm.getPASSWORD())
                    .addValue("city", patientBasicForm.getCITY())
                    .addValue("district", patientBasicForm.getDISTRICT());

            // 🟢 【修正】使用 sql.toString()
            updateCount = namedParameterJdbcTemplate.update(sql.toString(), parameters);

        } catch (Exception e) {
            log.info("PatientBasicDaoImpl-updateReport:" + e.toString());
            updateCount = 0;
        }
        return updateCount > 0;
    }

    // 🟢 【修正】完全符合介面的 deleteData(String, String) 簽章
    @Override
    public boolean deleteData(String username, String case_id) {
        int updateCount = 0;
        try {
            StringBuffer sql = new StringBuffer();
            sql.append("UPDATE incd.incdbpatientbasictbl SET ");
            sql.append(
                    "isdc=:isdc,modify_date=:modify_date,modify_time=:modify_time,modify_username=:modify_username ");
            sql.append(",dc_date=:modify_date,dc_time=:modify_time,dc_username=:modify_username ");
            sql.append("WHERE case_id=:case_id ");

            SqlParameterSource parameters = new MapSqlParameterSource()
                    .addValue("isdc", true)
                    .addValue("modify_date", LocalDate.now())
                    .addValue("modify_time", LocalTime.now())
                    .addValue("modify_username", username)
                    .addValue("case_id", case_id);

            updateCount = namedParameterJdbcTemplate.update(sql.toString(), parameters);

        } catch (Exception e) {
            log.info("PatientBasicDaoImpl-deleteData:" + e.toString());
            updateCount = 0;
        }
        return updateCount > 0;
    }

    @Override
    public Map getPatientByCredentials(String username, String encryptedPassword) {
        Map dataMap = new HashMap();
        try {
            StringBuffer sql = new StringBuffer();
            sql.append("select * from incd.incdbpatientbasictbl where username=? and isdc=false ");
            List<Map<String, Object>> list = jdbcTemplate.queryForList(sql.toString(), username);
            if (list != null && !list.isEmpty()) {
                Map<String, Object> patient = list.get(0);
                String storedHash = (String) patient.get("password");

                // 🔒 運用 Argon2Utility 校驗密碼（含舊版 SHA-1 fallback 相容）
                if (Argon2Utility.verify(storedHash, encryptedPassword)) {
                    dataMap = patient;
                } else {
                    log.info("PatientBasicDaoImpl-getPatientByCredentials: 密碼校驗未通過, username: " + username);
                }
            }
        } catch (Exception e) {
            log.info("PatientBasicDaoImpl-getPatientByCredentials:" + e.toString());
        }
        return dataMap;
    }
}
