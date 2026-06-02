package com.slc.incd.model.common;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.slc.incd.dao.common.CommonDao;

@Component
public class CommonModel {

    private static final Logger log = LoggerFactory.getLogger("commonlog");

    @Autowired
    CommonDao commonDao;

    public List getAccountData(){
        List dataList = new ArrayList();
        try{
            dataList = commonDao.getAccountData();

        }catch (Exception e) {
            log.info("CommonModel-getAccountData-e:"+ e);
            e.printStackTrace();
        }
        return dataList;
    }

    public List getRoleData(){
        List dataList = new ArrayList();
        try{
            dataList = commonDao.getRoleData();

        }catch (Exception e) {
            log.info("CommonModel-getRoleData-e:"+ e);
            e.printStackTrace();
        }
        return dataList;
    }

    public List getJobData(){
        List dataList = new ArrayList();
        try{
            dataList = commonDao.getJobData();

        }catch (Exception e) {
            log.info("CommonModel-getJobData-e:"+ e);
            e.printStackTrace();
        }
        return dataList;
    }

    public List getFacilityData(String health_region){
        List dataList = new ArrayList();
        try{
            dataList = commonDao.getFacilityData(health_region);

        }catch (Exception e) {
            log.info("CommonModel-getFacilityData-e:"+ e);
            e.printStackTrace();
        }
        return dataList;
    }

    public List getCountryData(){
        List dataList = new ArrayList();
        try{
            dataList = commonDao.getCountryData();

        }catch (Exception e) {
            log.info("CommonModel-getCountryData-e:"+ e);
            e.printStackTrace();
        }
        return dataList;
    }

    public List getEthnicityData(){
        List dataList = new ArrayList();
        try{
            dataList = commonDao.getEthnicityData();

        }catch (Exception e) {
            log.info("CommonModel-getEthnicityData-e:"+ e);
            e.printStackTrace();
        }
        return dataList;
    }

    public List getMunicipalityData(){
        List dataList = new ArrayList();
        try{
            dataList = commonDao.getMunicipalityData();

        }catch (Exception e) {
            log.info("CommonModel-getMunicipalityData-e:"+ e);
            e.printStackTrace();
        }
        return dataList;
    }

    public List getDistricData(){
        List dataList = new ArrayList();
        try{
            dataList = commonDao.getDistricData();
        }catch (Exception e) {
            log.info("CommonModel-getDistricData-e:"+ e);
            e.printStackTrace();
        }
        return dataList;
    }

    public List getCommunityData(String district_id){
        List dataList = new ArrayList();
        try{
            dataList = commonDao.getCommunityData(district_id);

        }catch (Exception e) {
            log.info("CommonModel-getCommunityData-e:"+ e);
            e.printStackTrace();
        }
        return dataList;
    }

    public List getUserUseFunction(String username){
        List dataList = new ArrayList();
        try{
            dataList = commonDao.getUserUseFunction(username);

        }catch (Exception e) {
            log.info("CommonModel-getUserUseFunction-e:"+ e);
            e.printStackTrace();
        }
        return dataList;
    }

    public Map getAppVersion(){
        Map dataMap = new HashMap<>();
        try{
            dataMap = commonDao.getAppVersion();

        }catch (Exception e) {
            log.info("CommonModel-getAppVersion-e:"+ e);
            e.printStackTrace();
        }
        return dataMap;
    }


}
