package com.slc.incd.model.report;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.slc.incd.dao.report.ReportDao;

@Component
public class ReportModel {

    private static final Logger log = LoggerFactory.getLogger("reportlog");

    @Autowired
    ReportDao reportDao;

    public int saveUseLog(String use_class, String report_no, String username, String ip) {
        int dataCount = 0;
        try {
            dataCount = reportDao.saveUseLog(use_class, report_no, username, ip);

        } catch (Exception e) {
            log.info("ReportModel-saveUseLog: use_class" + use_class + " ,report_no:" + report_no + " ,username: "
                    + username + " ,ip: " + ip + " ; e:" + e);
        }
        return dataCount;
    }

    public String doQueryReportTitle(String dataReportClass) {
        String reportTitle = null;
        try {
            reportTitle = reportDao.doQueryReportTitle(dataReportClass);
        } catch (Exception dbe) {
            log.info("ReportModel-doQueryReportTitle:" + dbe);
            dbe.printStackTrace();
        }
        return reportTitle;
    }

    public Map doQueryTitle(String dataReportClass) {
        Map dataMap = new LinkedHashMap<>();
        try {
            dataMap = reportDao.doQueryTitle(dataReportClass);
        } catch (Exception dbe) {
            log.info("ReportModel-doQueryTitle:" + dbe);
            dbe.printStackTrace();
        }
        return dataMap;
    }

    public List doQuerReportList(String dataReportClass, HashMap parameterMap) {
        List dataList = new ArrayList<>();
        try {
            dataList = reportDao.doQuerReportList(dataReportClass, parameterMap);
        } catch (Exception dbe) {
            log.info("ReportModel-doQuerReportList:" + dbe);
            dbe.printStackTrace();
        }
        return dataList;
    }

    public List doQueryDashboardData(String[] category, HashMap parameterMap) {
        List dataList = new ArrayList<>();
        try {
            dataList = reportDao.doQueryDashboardData(category, parameterMap);
        } catch (Exception dbe) {
            log.info("ReportModel-doQueryDashboardData:" + dbe);
            dbe.printStackTrace();
        }
        return dataList;
    }

    public List doQueryReportBasicList() {
        List dataList = new ArrayList<>();
        try {
            dataList = reportDao.doQueryReportBasicList();
        } catch (Exception dbe) {
            log.info("ReportModel-doQueryReportBasicList:" + dbe);
            dbe.printStackTrace();
        }
        return dataList;
    }

    public List doQueryDashboardBasicList() {
        List dataList = new ArrayList<>();
        try {
            dataList = reportDao.doQueryDashboardBasicList();
        } catch (Exception dbe) {
            log.info("ReportModel-doQueryDashboardBasicList:" + dbe);
            dbe.printStackTrace();
        }
        return dataList;
    }

    public List processDashboardData(String start_date, String end_date, List criteria_dataList,
            List screen_dataList) {
        List dataList = new ArrayList<>();
        Map date_dataMap = new TreeMap<>();
        Map record_dataMap = new HashMap<>();
        Map dataMap = new HashMap<>();
        try {

            // 定義日期格式
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMdd");

            // 開始與結束日期
            LocalDate startDate = LocalDate.parse(start_date, formatter);
            LocalDate endDate = LocalDate.parse(end_date, formatter);

            // 使用 LinkedHashMap 保持插入順序
            Map<String, String> dateMap = new LinkedHashMap<>();

            // 迴圈逐日增加
            LocalDate current = startDate;
            while (!current.isAfter(endDate)) {
                String key = current.format(formatter);
                dateMap.put(key, ""); // value 可依需求放資料，這裡先放空字串

                date_dataMap.put(key, key);
                record_dataMap.put(key + "_conform", "0");
                record_dataMap.put(key + "_total", "0");

                current = current.plusDays(1);

            }

            String record_month = null;
            String record_count = null;
            for (int i = 0; i < criteria_dataList.size(); i++) {
                Map criteria_Map = (Map) criteria_dataList.get(i);
                record_month = null == criteria_Map.get("record_month") ? ""
                        : criteria_Map.get("record_month").toString();
                record_count = null == criteria_Map.get("record_count") ? "0"
                        : criteria_Map.get("record_count").toString();
                record_dataMap.put(record_month + "_conform", record_count);
            }

            record_month = null;
            record_count = null;
            for (int i = 0; i < screen_dataList.size(); i++) {
                Map screen_Map = (Map) screen_dataList.get(i);
                record_month = null == screen_Map.get("record_month") ? "" : screen_Map.get("record_month").toString();
                record_count = null == screen_Map.get("record_count") ? "0" : screen_Map.get("record_count").toString();
                record_dataMap.put(record_month + "_total", record_count);
            }

            for (Object key : date_dataMap.keySet()) {
                dataMap = new HashMap<>();
                dataMap.put("title", date_dataMap.get(key));
                dataMap.put("conform", record_dataMap.get(key + "_conform"));
                dataMap.put("total", record_dataMap.get(key + "_total"));
                dataList.add(dataMap);
            }

        } catch (Exception dbe) {
            log.info("ReportModel-processDashboardData:" + dbe);
            dbe.printStackTrace();
        }
        return dataList;
    }

    public List processDashboardDataH(String start_date, String end_date, List criteria_dataList,
            List screen_dataList) {
        List dataList = new ArrayList<>();
        Map health_region_dataMap = new TreeMap<>();
        Map record_dataMap = new HashMap<>();
        Map dataMap = new HashMap<>();
        try {
            String health_region_array[] = { "1", "2", "3", "4", "5", "6", "7", "8A", "8B" };
            String health_region = null;

            for (int i = 0; i < health_region_array.length; i++) {

                health_region = health_region_array[i];
                health_region_dataMap.put(health_region, health_region);
                record_dataMap.put(health_region + "_conform", "0");
                record_dataMap.put(health_region + "_total", "0");
            }

            health_region = null;
            String record_count = null;
            for (int i = 0; i < criteria_dataList.size(); i++) {
                Map criteria_Map = (Map) criteria_dataList.get(i);
                health_region = null == criteria_Map.get("health_region") ? ""
                        : criteria_Map.get("health_region").toString();
                record_count = null == criteria_Map.get("record_count") ? "0"
                        : criteria_Map.get("record_count").toString();

                record_dataMap.put(health_region + "_conform", record_count);
            }

            health_region = null;
            for (int i = 0; i < screen_dataList.size(); i++) {
                Map screen_Map = (Map) screen_dataList.get(i);
                health_region = null == screen_Map.get("health_region") ? ""
                        : screen_Map.get("health_region").toString();
                record_count = null == screen_Map.get("record_count") ? "0" : screen_Map.get("record_count").toString();
                record_dataMap.put(health_region + "_total", record_count);
            }
            String conform_data = "";
            String total_data = "";
            int all_conform = 0;
            int all_total = 0;
            for (Object key : health_region_dataMap.keySet()) {
                dataMap = new HashMap<>();
                conform_data = null == record_dataMap.get(key + "_conform") ? "0"
                        : record_dataMap.get(key + "_conform").toString();
                total_data = null == record_dataMap.get(key + "_total") ? "0"
                        : record_dataMap.get(key + "_total").toString();
                dataMap.put("title", health_region_dataMap.get(key));
                dataMap.put("conform", conform_data);
                dataMap.put("total", total_data);
                dataList.add(dataMap);

                all_conform = all_conform + Integer.parseInt(conform_data);
                all_total = all_total + Integer.parseInt(total_data);

            }
            dataMap = new HashMap<>();
            dataMap.put("title", "All Regions");
            dataMap.put("conform", all_conform);
            dataMap.put("total", all_total);
            dataList.add(dataMap);

        } catch (Exception dbe) {
            log.info("ReportModel-processDashboardDataH:" + dbe);
            dbe.printStackTrace();
        }
        return dataList;
    }

    public List processDashboardDataW(String start_date, String end_date, List criteria_dataList,
            List screen_dataList) {
        List dataList = new ArrayList<>();
        Map facility_dataMap = new TreeMap<>();
        Map record_dataMap = new HashMap<>();
        Map dataMap = new HashMap<>();
        try {
            String facility_id = null;
            String facility_name = null;

            String record_count = null;
            for (int i = 0; i < criteria_dataList.size(); i++) {
                Map criteria_Map = (Map) criteria_dataList.get(i);
                facility_id = null == criteria_Map.get("facility_id") ? "" : criteria_Map.get("facility_id").toString();
                facility_name = null == criteria_Map.get("facility_name") ? ""
                        : criteria_Map.get("facility_name").toString();
                record_count = null == criteria_Map.get("record_count") ? "0"
                        : criteria_Map.get("record_count").toString();
                facility_dataMap.put(facility_id, facility_name);
                record_dataMap.put(facility_id + "_conform", record_count);
            }

            facility_id = null;
            facility_name = null;
            for (int i = 0; i < screen_dataList.size(); i++) {
                Map screen_Map = (Map) screen_dataList.get(i);
                facility_id = null == screen_Map.get("facility_id") ? "" : screen_Map.get("facility_id").toString();
                facility_name = null == screen_Map.get("facility_name") ? ""
                        : screen_Map.get("facility_name").toString();
                record_count = null == screen_Map.get("record_count") ? "0" : screen_Map.get("record_count").toString();
                record_dataMap.put(facility_id + "_total", record_count);
            }

            String conform_data = "";
            String total_data = "";
            int all_conform = 0;
            int all_total = 0;
            for (Object key : facility_dataMap.keySet()) {
                dataMap = new HashMap<>();
                conform_data = null == record_dataMap.get(key + "_conform") ? "0"
                        : record_dataMap.get(key + "_conform").toString();
                total_data = null == record_dataMap.get(key + "_total") ? "0"
                        : record_dataMap.get(key + "_total").toString();

                dataMap.put("title", facility_dataMap.get(key));
                dataMap.put("conform", conform_data);
                dataMap.put("total", total_data);
                dataList.add(dataMap);

                all_conform = all_conform + Integer.parseInt(conform_data);
                all_total = all_total + Integer.parseInt(total_data);

            }
            dataMap = new HashMap<>();
            dataMap.put("title", "This region’s facilities");
            dataMap.put("conform", all_conform);
            dataMap.put("total", all_total);
            dataList.add(dataMap);

        } catch (Exception dbe) {
            log.info("ReportModel-processDashboardDataW:" + dbe);
            dbe.printStackTrace();
        }
        return dataList;
    }

    // all wellness center
    public List processAllWDashboardData(String start_month, String end_month, List criteria_dataList,
            List screen_dataList) {
        List dataList = new ArrayList<>();
        Map record_dataMap = new HashMap<>();
        try {

            String health_region = null;
            String facility_id = null;
            String facility_name = null;
            String record_month = null;
            String record_count = null;

            for (int i = 0; i < criteria_dataList.size(); i++) {
                record_dataMap = new HashMap<>();
                Map criteria_Map = (Map) criteria_dataList.get(i);
                health_region = null == criteria_Map.get("health_region") ? ""
                        : criteria_Map.get("health_region").toString();
                facility_id = null == criteria_Map.get("facility_id") ? "" : criteria_Map.get("facility_id").toString();
                facility_name = null == criteria_Map.get("facility_name") ? ""
                        : criteria_Map.get("facility_name").toString();
                record_month = null == criteria_Map.get("record_month") ? ""
                        : criteria_Map.get("record_month").toString();
                record_count = null == criteria_Map.get("record_count") ? "0"
                        : criteria_Map.get("record_count").toString();
                record_dataMap.put("health_region", health_region);
                record_dataMap.put("facility_id", facility_id);
                record_dataMap.put("facility_name", facility_name);
                record_dataMap.put("record_month", record_month);
                record_dataMap.put("record_count", record_count);
                dataList.add(record_dataMap);
            }

            for (int i = 0; i < screen_dataList.size(); i++) {
                record_dataMap = new HashMap<>();
                Map screen_Map = (Map) screen_dataList.get(i);
                health_region = null == screen_Map.get("health_region") ? ""
                        : screen_Map.get("health_region").toString();
                record_month = null == screen_Map.get("record_month") ? "" : screen_Map.get("record_month").toString();
                record_count = null == screen_Map.get("record_count") ? "0" : screen_Map.get("record_count").toString();

                record_dataMap.put("health_region", "total");
                record_dataMap.put("facility_id", "total");
                record_dataMap.put("facility_name", "total");
                record_dataMap.put("record_month", record_month);
                record_dataMap.put("record_count", record_count);
                dataList.add(record_dataMap);
            }

        } catch (Exception dbe) {
            log.info("ReportModel-processAllWDashboardData:" + dbe);
            dbe.printStackTrace();
        }
        return dataList;
    }

    public List processAllDashboardData(String start_month, String end_month, List criteria_dataList,
            List screen_dataList) {
        List dataList = new ArrayList<>();
        Map record_dataMap = new HashMap<>();
        try {

            String health_region = null;
            String record_month = null;
            String record_count = null;
            for (int i = 0; i < criteria_dataList.size(); i++) {
                record_dataMap = new HashMap<>();
                Map criteria_Map = (Map) criteria_dataList.get(i);
                health_region = null == criteria_Map.get("health_region") ? ""
                        : criteria_Map.get("health_region").toString();
                record_month = null == criteria_Map.get("record_month") ? ""
                        : criteria_Map.get("record_month").toString();
                record_count = null == criteria_Map.get("record_count") ? "0"
                        : criteria_Map.get("record_count").toString();
                record_dataMap.put("health_region", health_region);
                record_dataMap.put("record_month", record_month);
                record_dataMap.put("record_count", record_count);
                dataList.add(record_dataMap);
            }

            for (int i = 0; i < screen_dataList.size(); i++) {
                record_dataMap = new HashMap<>();
                Map screen_Map = (Map) screen_dataList.get(i);
                health_region = null == screen_Map.get("health_region") ? ""
                        : screen_Map.get("health_region").toString();
                record_month = null == screen_Map.get("record_month") ? "" : screen_Map.get("record_month").toString();
                record_count = null == screen_Map.get("record_count") ? "0" : screen_Map.get("record_count").toString();

                record_dataMap.put("health_region", "total");
                record_dataMap.put("record_month", record_month);
                record_dataMap.put("record_count", record_count);
                dataList.add(record_dataMap);
            }

        } catch (Exception dbe) {
            log.info("ReportModel-processAllDashboardData:" + dbe);
            dbe.printStackTrace();
        }
        return dataList;
    }

}
