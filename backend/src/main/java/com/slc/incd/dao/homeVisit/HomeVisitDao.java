package com.slc.incd.dao.homeVisit;

import java.util.List;
import java.util.Map;

import com.slc.incd.entity.homeVisit.HomeVisitForm;
import com.slc.incd.entity.homeVisit.HomeVisitWound;

public interface HomeVisitDao {

    public List<Map<String, Object>> getAllData(String case_id);

    public List<Map<String, Object>> getWoundListByCaseID(String case_id, boolean limit, int fetch);

    public int getWoundCountByCaseID(String case_id);

    public String getReportNoSerial();

    public Map<String, Object> getReportData(String report_no);

    public List<HomeVisitWound> getWoundListByReportNo(String report_no);

    public boolean insertReport(HomeVisitForm homeVisitForm);

    public boolean insertLogReport(Map<String, Object> reportData);

    public boolean insertLogReport(String report_no);

    public boolean updateReport(HomeVisitForm homeVisitForm);

    public boolean insertUpdateWound(HomeVisitWound homeVisitWound);

    public boolean insertLogWound(String report_no);

    public boolean deleteData(String username, String report_no);

    public void deleteWound(String username, int max_wound_order);

}
