package com.slc.incd.dao.common;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Component;

@Component
public class CommonDaoImpl implements CommonDao {

    private static final Logger log = LoggerFactory.getLogger("commonlog");

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private NamedParameterJdbcTemplate namedParameterJdbcTemplate;

    @Override
    public List getAccountData() {
        List jdbc_result = new ArrayList();
        StringBuffer sql = new StringBuffer();
        try {
            sql.append(" select * from incd.incdbusertbl where inactivate='N' order by modify_date desc,modify_time desc ");

            jdbc_result = jdbcTemplate.queryForList(sql.toString());
        } catch (Exception e) {
            log.info("CommonDaoImpl-getAccountData:" + e.toString());

        }
        return jdbc_result;
    }

    @Override
    public List getRoleData() {
        List jdbc_result = new ArrayList();
        StringBuffer sql = new StringBuffer();
        try {
            sql.append(" select * from incd.incdbsysroletbl where inactivate='N' order by role_id ");

            jdbc_result = jdbcTemplate.queryForList(sql.toString());
        } catch (Exception e) {
            log.info("CommonDaoImpl-getRoleData:" + e.toString());

        }
        return jdbc_result;
    }

    @Override
    public List getJobData() {
        List jdbc_result = new ArrayList();
        StringBuffer sql = new StringBuffer();
        try {
            sql.append(" select * from incd.incdbjobstbl where isdc='N' order by seq ");

            jdbc_result = jdbcTemplate.queryForList(sql.toString());
        } catch (Exception e) {
            log.info("CommonDaoImpl-getJobData:" + e.toString());

        }
        return jdbc_result;
    }

    @Override
    public List getFacilityData(String health_region) {
        //Facility ==> Wellness Center
        List jdbc_result = new ArrayList();
        StringBuffer sql = new StringBuffer();
        try {
            sql.append(" select * from incd.incdbfacilitiestbl ");
            sql.append("where isdc='N' ");
            if(!"".equals(health_region)){
                sql.append("and health_region=? ");
            }
            sql.append("order by seq ");
            if(!"".equals(health_region)){
                jdbc_result = jdbcTemplate.queryForList(sql.toString(),health_region);
            }else{
                jdbc_result = jdbcTemplate.queryForList(sql.toString());
            }
        } catch (Exception e) {
            log.info("CommonDaoImpl-getFacilityData:" + e.toString());

        }
        return jdbc_result;
    }

    @Override
    public List getCountryData() {
        List jdbc_result = new ArrayList();
        StringBuffer sql = new StringBuffer();
        try {
            sql.append(" select * from incd.incdbcountriestbl where isdc='N' order by seq ");

            jdbc_result = jdbcTemplate.queryForList(sql.toString());

        } catch (Exception e) {
            log.info("CommonDaoImpl-getCountryData:" + e.toString());

        }
        return jdbc_result;
    }

    @Override
    public List getEthnicityData() {
        List jdbc_result = new ArrayList();
        StringBuffer sql = new StringBuffer();
        try {
            sql.append(" select * from incd.incdbethnicitiestbl where isdc='N' order by seq ");

            jdbc_result = jdbcTemplate.queryForList(sql.toString());
        } catch (Exception e) {
            log.info("CommonDaoImpl-getEthnicityData:" + e.toString());

        }
        return jdbc_result;
    }

    @Override
    public List getMunicipalityData() {
        List jdbc_result = new ArrayList();
        StringBuffer sql = new StringBuffer();
        try {
            sql.append(" select * from incd.incdbmunicipalitiestbl where isdc='N' order by seq ");

            jdbc_result = jdbcTemplate.queryForList(sql.toString());
        } catch (Exception e) {
            log.info("CommonDaoImpl-getMunicipalityDate:" + e.toString());

        }
        return jdbc_result;
    }

    @Override
    public List getDistricData() {
        List jdbc_result = new ArrayList();
        StringBuffer sql = new StringBuffer();
        try {
            sql.append(" select * from incd.incdbdistricttbl where isdc='N' order by seq ");

            jdbc_result = jdbcTemplate.queryForList(sql.toString());
        } catch (Exception e) {
            log.info("CommonDaoImpl-getDistricData:" + e.toString());

        }
        return jdbc_result;
    }

    @Override
    public List getCommunityData(String district_id) {
        List jdbc_result = new ArrayList();
        StringBuffer sql = new StringBuffer();
        try {
            sql.append("select * from incd.incdbcommunitytbl  where  ");

            if(!"".equals(district_id)){
                sql.append("district_id=? and ");
            }
            sql.append(" isdc='N' ");
            sql.append(" order by seq ");

            if(!"".equals(district_id)){
                jdbc_result = jdbcTemplate.queryForList(sql.toString() , district_id);
            }else{
                jdbc_result = jdbcTemplate.queryForList(sql.toString());
            }

        } catch (Exception e) {
            log.info("CommonDaoImpl-getCommunityData:" + e.toString());

        }
        return jdbc_result;
    }

    @Override
    public List getUserUseFunction(String username) {
        List jdbc_result = new ArrayList();
        StringBuffer sql = new StringBuffer();
        try {
            sql.append("select a.username,a.role_id, ");
            sql.append("c.fun_no,c.fun_name,c.url,c.icon_name ");
            sql.append("from incd.incdtuserroletbl a,incd.incdbsysroleauthtbl b,incd.incdbsysfunctiontbl c ");
            sql.append("where a.username=? and a.inactivate='N' and a.role_id=b.role_id and b.inactivate='N' ");
            sql.append("and b.fun_no=c.fun_no and c.inactivate='N' ");
            sql.append("order by c.fnu_sort ");

            jdbc_result = jdbcTemplate.queryForList(sql.toString(),username);
        } catch (Exception e) {
            log.info("CommonDaoImpl-getUserUseFunction:" + e.toString());

        }
        return jdbc_result;
    }

    public Map getAppVersion(){
        Map dataMap = new HashMap();
        try {
            StringBuffer sql = new StringBuffer();
            sql.append("SELECT app_version, app_download_url FROM incd.incdbappversiontbl WHERE app_name='i_Screen' ");
            dataMap = jdbcTemplate.queryForMap(sql.toString());
        } catch (Exception e) {
            log.info("HealthScreeningDaoImpl-getAppVersion:" + e.toString());

        }
        return dataMap;
    }
}
