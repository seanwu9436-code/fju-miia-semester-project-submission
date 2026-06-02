package com.slc.incd.dao.common;

import java.util.List;
import java.util.Map;

public interface CommonDao {
    public List getAccountData();
    public List getRoleData();
    public List getJobData();
    public List getFacilityData(String health_region);//Wellness Center
    public List getCountryData();
    public List getEthnicityData();
    public List getMunicipalityData();
    public List getDistricData();
    public List getCommunityData(String district_id);
    public List getUserUseFunction(String username);
    public Map getAppVersion();
}
