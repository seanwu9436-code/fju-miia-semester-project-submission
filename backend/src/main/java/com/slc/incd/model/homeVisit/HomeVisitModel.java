package com.slc.incd.model.homeVisit;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.slc.incd.common.TimeUtility;
import com.slc.incd.common.Toolkit;
import com.slc.incd.dao.homeVisit.HomeVisitDao;
import com.slc.incd.entity.homeVisit.HomeVisitForm;
import com.slc.incd.entity.homeVisit.HomeVisitWound;

@Component
public class HomeVisitModel {
    private static final Logger log = LoggerFactory.getLogger("hvlog");
    private static final int wound_count = 5;

    @Autowired
    HomeVisitDao homeVisitDao;

    public Map<String, Object> getReportData(String report_no) {
        Map<String, Object> reportData = new HashMap<>();
        try {
            reportData = homeVisitDao.getReportData(report_no);
            List<HomeVisitWound> woundList = homeVisitDao.getWoundListByReportNo(report_no);
            Map<String, HomeVisitWound> woundMap = woundList.stream()
                    .collect(Collectors.toMap(w -> String.valueOf(w.getWOUND_SORT()), Function.identity()));
            for (int i = 0; i < wound_count; i++) {
                int sort = i + 1;
                reportData.put(String.format("wound%s_sort", i + 1), i + 1);
                HomeVisitWound wound = woundMap.get(String.valueOf(sort));
                if (wound != null) {
                    reportData.put(String.format("wound%s_l", sort), wound.getWOUND_LENGTH());
                    reportData.put(String.format("wound%s_w", sort), wound.getWOUND_WIDTH());
                    reportData.put(String.format("wound%s_d", sort), wound.getWOUND_DEPTH());
                    reportData.put(String.format("wound%s_name", sort), wound.getIMAGE_NAME());
                } else {
                    reportData.put(String.format("wound%s_l", sort), null);
                    reportData.put(String.format("wound%s_w", sort), null);
                    reportData.put(String.format("wound%s_d", sort), null);
                    reportData.put(String.format("wound%s_name", sort), null);
                }
            }
        } catch (Exception e) {
            log.error("HomeVisitModel-getReportData error, report_no={}", report_no, e);
        }
        return reportData;
    }

    public List<Map<String, Object>> getWoundListByCaseID(String case_id, boolean limit, int fetch) {
        try {
            return homeVisitDao.getWoundListByCaseID(case_id, limit, fetch);
        } catch (Exception e) {
            log.error("HomeVisitModel-getWoundListByCaseID error, case_id={}", case_id, e);
            return Collections.EMPTY_LIST;
        }
    }

    public int getWoundCountByCaseID(String case_id) {
        try {
            return homeVisitDao.getWoundCountByCaseID(case_id);
        } catch (Exception e) {
            log.error("HomeVisitModel-getWoundCountByCaseID error, case_id={}", case_id, e);
            return 0;
        }
    }

    public List<HomeVisitWound> getWoundListByReportNo(String report_no) {
        try {
            return homeVisitDao.getWoundListByReportNo(report_no);
        } catch (Exception e) {
            log.error("HomeVisitModel-getWoundListByReportNo error, report_no={}", report_no, e);
            return Collections.emptyList();
        }
    }

    public List<Map<String, Object>> getAllData(String case_id) {
        try {
            return homeVisitDao.getAllData(case_id);
        } catch (Exception e) {
            log.error("HomeVisitModel-getAllData error, case_id={}", case_id, e);
            return Collections.emptyList();
        }
    }

    public String getReportNoSerial() {
        try {
            String report_no_serial = homeVisitDao.getReportNoSerial();
            // ex:H202509241546010001
            return String.format("H%s%s%s",
                    TimeUtility.createDate(),
                    TimeUtility.createTime6(),
                    Toolkit.appendZero(String.valueOf(report_no_serial), 4));
        } catch (Exception e) {
            log.error("HomeVisitModel-getReportNoSerial error" + e);
            return "";
        }
    }

    public Map<String, Object> renewReport(HomeVisitForm homeVisitForm, String sqlAction, String sys_use_username,
            String report_no,
            String tablet_case_id, String tablet_report_no) {
        Map<String, Object> dataMap = new HashMap();
        String case_id = homeVisitForm.getCASE_ID();
        String receive_case_id = homeVisitForm.getRECEIVE_CASE_ID();
        String receive_report_no = homeVisitForm.getRECEIVE_REPORT_NO();

        try {
            boolean isOk = false;
            if ("I".equals(sqlAction)) { // insert資料
                isOk = homeVisitDao.insertReport(homeVisitForm);
                dataMap.put("SAVE_ST", "I");
                log.info("renewReport - Insert report");
            } else { // update資料
                Map<String, Object> reportData = homeVisitDao.getReportData(report_no);
                reportData.put("timestamp", System.currentTimeMillis());
                isOk = homeVisitDao.insertLogReport(report_no);

                // 寫入LOG成功才進行更新
                if (isOk) {
                    isOk = homeVisitDao.updateReport(homeVisitForm);
                }
                dataMap.put("SAVE_ST", "U");
                log.info("renewReport - Update report");
            }

            dataMap.put("ISOK", isOk);
            dataMap.put("CASE_ID", case_id);
            dataMap.put("REPORT_NO", report_no);
            if (tablet_case_id != null && !tablet_case_id.isEmpty()) {
                dataMap.put("RECEIVE_CASE_ID", tablet_case_id);
                dataMap.put("RECEIVE_REPORT_NO", tablet_report_no);
            }
        } catch (Exception e) {
            String caseId = (receive_case_id != null && !receive_case_id.isEmpty()) ? receive_case_id : case_id;
            String reportNo = (receive_report_no != null && !receive_report_no.isEmpty()) ? receive_report_no
                    : report_no;
            log.error("HomeVisitModel-renewReport error, sqlAction={}, sysUseUsername={}, caseId={}, reportNo={}",
                    sqlAction, sys_use_username, caseId, reportNo, e);
            dataMap.put("ISOK", "false");
            dataMap.put("EXCEPTION", e.getMessage());
        }
        return dataMap;
    }

    public boolean renewWound(String report_no, List<HomeVisitWound> woundList) {
        try {
            boolean isOk = homeVisitDao.insertLogWound(report_no);
            homeVisitDao.deleteWound(report_no, 0);
            if (isOk) {
                for (HomeVisitWound wound : woundList) {
                    isOk = homeVisitDao.insertUpdateWound(wound);
                }
            }
            return isOk;
        } catch (Exception e) {
            log.error("HomeVisitModel-renewWound error, reportNo={}", report_no, e);
            return false;
        }
    }

    public boolean deleteData(String username, String report_no) {
        try {
            return homeVisitDao.deleteData(username, report_no);
        } catch (Exception e) {
            log.error("HomeVisitModel-deleteData error, username={}, reportNo={}", username, report_no, e);
            return false;
        }
    }
}
