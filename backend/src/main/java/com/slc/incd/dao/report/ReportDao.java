package com.slc.incd.dao.report;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public interface ReportDao {

    public String doQueryReportTitle(String dataReportClass);

    public Map doQueryTitle(String dataReportClass);

    public List doQuerReportList(String dataReportClass, HashMap parameterMap);

    public List doQueryReportBasicList();

    public List doQueryDashboardBasicList();

    public List doQueryDashboardData(String[] category, HashMap parameterMap);

    public int saveUseLog(String use_class, String report_no, String username, String ip);

}
