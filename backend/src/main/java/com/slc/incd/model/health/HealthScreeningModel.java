package com.slc.incd.model.health;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedCaseInsensitiveMap;

import com.slc.incd.common.TimeUtility;
import com.slc.incd.common.Toolkit;
import com.slc.incd.dao.health.HealthScreeningDao;
import com.slc.incd.entity.health.HealthScreeningForm;

@Component
public class HealthScreeningModel {

    private static final Logger log = LoggerFactory.getLogger("htlog");

    @Autowired
    HealthScreeningDao healthScreeningDao;

    public List getAllData(String case_id, String order_by) {
        List dataList = new ArrayList();
        try {
            dataList = healthScreeningDao.getAllData(case_id, order_by);
        } catch (Exception dbe) {
            log.info("HealthScreeningModel-getAllData:case_id:" + case_id + " ; dbe:" + dbe);
            dbe.printStackTrace();
        }
        return dataList;
    }

    public String getReportNoSerial() {
        String getReportNo = "";
        try {
            String report_no_serial = healthScreeningDao.getReportNoSerial();
            getReportNo = TimeUtility.createDate() + TimeUtility.createTime6()
                    + Toolkit.appendZero(String.valueOf(report_no_serial), 4);// ex:202409241546010001

        } catch (Exception e) {
            log.info("HealthScreeningModel-getReportNoSerial:" + e);
            e.printStackTrace();
        }
        return getReportNo;
    }

    public Map processData(List dataList) {
        Map returnMap = new HashMap<>();
        try {
            if (dataList.size() > 0) {
                int date_row = dataList.size();

                String smoke[] = new String[date_row];
                String drink[] = new String[date_row];
                String height[] = new String[date_row];
                String weight[] = new String[date_row];
                String bmi[] = new String[date_row];
                String waist_circum[] = new String[date_row];
                String pulse[] = new String[date_row];
                String blood_pressure[] = new String[date_row];
                String sugar_rbs[] = new String[date_row];
                String sugar_fbs[] = new String[date_row];
                String cholesterol[] = new String[date_row];
                String visceral_fat[] = new String[date_row];
                String body_fat[] = new String[date_row];
                String memo[] = new String[date_row];

                String data_smoke = null;
                String data_quit_smoke = null;
                String data_quantity_smoke = null;
                String data_drink = null;
                String data_quit_drink = null;
                String data_quantity_drink = null;
                String data_height = null;
                String data_weight = null;
                String data_bmi = null;
                String data_waist_circum = null;
                String data_pulse = null;
                String data_sbp = null;
                String data_dbp = null;
                String data_rbs = null;
                String data_fbs = null;
                String data_cholesterol = null;
                String data_visceral_fat = null;
                String data_body_fat = null;
                String data_memo = null;

                for (int i = 0; i < dataList.size(); i++) {
                    HashMap dataMap = (HashMap) dataList.get(i);
                    data_smoke = "".equals(dataMap.get("smoke")) ? "" : dataMap.get("smoke").toString();
                    data_smoke = "0".equals(data_smoke) ? "No." : "1".equals(data_smoke) ? "Yes." : data_smoke;
                    data_quit_smoke = "".equals(dataMap.get("quit_smoke")) ? "" : dataMap.get("quit_smoke").toString();
                    data_quit_smoke = "1".equals(data_quit_smoke) ? "Quit smoking." : data_quit_smoke;
                    data_quantity_smoke = "".equals(dataMap.get("quantity_smoke")) ? ""
                            : dataMap.get("quantity_smoke").toString();
                    data_quantity_smoke = "1".equals(data_quantity_smoke) ? "Not for sure"
                            : "2".equals(data_quantity_smoke) ? "＜half pack"
                                    : "3".equals(data_quantity_smoke) ? "half pack-1 pack"
                                            : "4".equals(data_quantity_smoke) ? "＞1 pack/day" : data_quantity_smoke;

                    data_drink = "".equals(dataMap.get("drink")) ? "" : dataMap.get("drink").toString();
                    data_drink = "0".equals(data_drink) ? "No." : "1".equals(data_drink) ? "Yes." : data_drink;
                    data_quit_drink = "".equals(dataMap.get("quit_drink")) ? "" : dataMap.get("quit_drink").toString();
                    data_quit_drink = "1".equals(data_quit_drink) ? "Quit drink." : data_quit_drink;
                    data_quantity_drink = "".equals(dataMap.get("quantity_drink")) ? ""
                            : dataMap.get("quantity_drink").toString();
                    data_quantity_drink = "1".equals(data_quantity_drink) ? "Not for sure"
                            : "2".equals(data_quantity_drink) ? "＜1 cup"
                                    : "3".equals(data_quantity_drink) ? "1 cup-2 cup"
                                            : "4".equals(data_quantity_drink) ? "＜half bottle"
                                                    : "5".equals(data_quantity_drink) ? "half bottle-1 bottle"
                                                            : "6".equals(data_quantity_drink) ? "＞1 bottle/day"
                                                                    : data_quantity_drink;

                    data_height = "".equals(dataMap.get("height")) ? "" : dataMap.get("height").toString();
                    data_weight = "".equals(dataMap.get("weight")) ? "" : dataMap.get("weight").toString();
                    data_bmi = "".equals(dataMap.get("bmi")) ? "" : dataMap.get("bmi").toString();
                    data_waist_circum = "".equals(dataMap.get("waist_circum")) ? ""
                            : dataMap.get("waist_circum").toString();
                    data_pulse = "".equals(dataMap.get("pulse")) ? "" : dataMap.get("pulse").toString();
                    data_sbp = "".equals(dataMap.get("sbp")) ? "" : dataMap.get("sbp").toString();
                    data_dbp = "".equals(dataMap.get("dbp")) ? "" : dataMap.get("dbp").toString();
                    data_rbs = "".equals(dataMap.get("rbs")) ? "" : dataMap.get("rbs").toString();
                    data_fbs = "".equals(dataMap.get("fbs")) ? "" : dataMap.get("fbs").toString();
                    data_cholesterol = "".equals(dataMap.get("cholesterol")) ? ""
                            : dataMap.get("cholesterol").toString();
                    data_visceral_fat = "".equals(dataMap.get("visceral_fat")) ? ""
                            : dataMap.get("visceral_fat").toString();
                    data_body_fat = "".equals(dataMap.get("body_fat")) ? "" : dataMap.get("body_fat").toString();
                    data_memo = "".equals(dataMap.get("memo")) ? "" : dataMap.get("memo").toString();

                    smoke[i] = data_smoke + data_quantity_smoke + data_quit_smoke;
                    drink[i] = data_drink + data_quantity_drink + data_quit_drink;
                    height[i] = data_height;
                    weight[i] = data_weight;
                    bmi[i] = data_bmi;
                    waist_circum[i] = data_waist_circum;
                    pulse[i] = data_pulse;
                    blood_pressure[i] = data_sbp + "/" + data_dbp;
                    sugar_rbs[i] = data_rbs;
                    sugar_fbs[i] = data_fbs;
                    cholesterol[i] = data_cholesterol;
                    visceral_fat[i] = data_visceral_fat;
                    body_fat[i] = data_body_fat;
                    memo[i] = data_memo;
                }
                returnMap.put("smoke", smoke);
                returnMap.put("drink", drink);
                returnMap.put("height", height);
                returnMap.put("weight", weight);
                returnMap.put("bmi", bmi);
                returnMap.put("waist_circum", waist_circum);
                returnMap.put("pulse", pulse);
                returnMap.put("blood_pressure", blood_pressure);
                returnMap.put("sugar_rbs", sugar_rbs);
                returnMap.put("sugar_fbs", sugar_fbs);
                returnMap.put("cholesterol", cholesterol);
                returnMap.put("visceral_fat", visceral_fat);
                returnMap.put("body_fat", body_fat);
                returnMap.put("memo", memo);
            }

        } catch (Exception dbe) {
            log.info("HealthScreeningModel-processData:dbe:" + dbe);
            dbe.printStackTrace();
        }
        return returnMap;
    }

    public Map deleteData(String username, String report_no) {
        Map resultMap = new HashMap();
        try {
            boolean isOk = healthScreeningDao.deleteData(username, report_no);
            resultMap.put("ISOK", isOk);

        } catch (Exception dbe) {
            resultMap.put("ISOK", false);
            resultMap.put("Data_Staus", dbe.toString());
            log.info("HealthScreeningModel-deleteData:dbe:" + dbe);
            dbe.printStackTrace();
        }
        return resultMap;
    }

    /**
     *
     * @param healthScreeningForm
     * @param sqlAction
     * @param userno
     * @param report_no
     * @return
     */
    public Map renewReport(HealthScreeningForm healthScreeningForm, String sqlAction, String sys_use_username,
            String report_no, String tablet_case_id, String tablet_report_no) {
        Map resultMap = new HashMap();
        String case_id = null == healthScreeningForm.getCASE_ID() ? "" : healthScreeningForm.getCASE_ID().toString();
        String receive_case_id = null == healthScreeningForm.getRECEIVE_CASE_ID() ? ""
                : healthScreeningForm.getRECEIVE_CASE_ID().toString();
        String receive_report_no = null == healthScreeningForm.getRECEIVE_REPORT_NO() ? ""
                : healthScreeningForm.getRECEIVE_REPORT_NO().toString();

        try {
            boolean isOk = false;

            if (!"".equals(case_id.trim())) {

                if ("I".equals(sqlAction)) { // insert資料
                    isOk = healthScreeningDao.insertReport(healthScreeningForm);
                    resultMap.put("SAVE_ST", "I");
                } else { // upDate資料

                    Map reportData = healthScreeningDao.getReportData(report_no);
                    reportData.put("timestamp", System.currentTimeMillis());

                    isOk = healthScreeningDao.insertLogReport(reportData);

                    if (isOk) { // 寫入LOG成功才進行更新
                        isOk = healthScreeningDao.updateReport(healthScreeningForm);
                    }
                    resultMap.put("SAVE_ST", "U");
                }

            }

            resultMap.put("ISOK", isOk);

            resultMap.put("CASE_ID", case_id);
            resultMap.put("REPORT_NO", report_no);
            if (null != tablet_case_id && !"".equals(tablet_case_id)) {
                resultMap.put("RECEIVE_CASE_ID", tablet_case_id);
                resultMap.put("RECEIVE_REPORT_NO", tablet_report_no);
            }
        } catch (Exception dbe) {
            log.info("HealthScreeningModel-renewReport:sqlAction:" + sqlAction + " ,sys_use_username:"
                    + sys_use_username + " ,case_id:"
                    + (null != receive_case_id && !"".equals(receive_case_id) ? receive_case_id : case_id)
                    + " ,report_no:"
                    + (null != receive_report_no && !"".equals(receive_report_no) ? receive_report_no : report_no)
                    + " ; dbe:" + dbe);
            resultMap.put("ISOK", false);
            resultMap.put("CASE_ID", case_id);
            resultMap.put("REPORT_NO", report_no);
            if (null != tablet_case_id && !"".equals(tablet_case_id)) {
                resultMap.put("RECEIVE_CASE_ID", tablet_case_id);
                resultMap.put("RECEIVE_REPORT_NO", tablet_report_no);
            }
            resultMap.put("EXCEPTION", "HealthScreeningModel-renewReport:sqlAction:" + sqlAction + " ,sys_use_username:"
                    + sys_use_username + " ,case_id:"
                    + (null != receive_case_id && !"".equals(receive_case_id) ? receive_case_id : case_id)
                    + " ,report_no:"
                    + (null != receive_report_no && !"".equals(receive_report_no) ? receive_report_no : report_no)
                    + " ; dbe:" + dbe);
            dbe.printStackTrace();
        }
        return resultMap;
    }

    public Map getReportData(String report_no) {
        Map reportData = new HashMap<>();
        try {
            reportData = healthScreeningDao.getReportData(report_no);
        } catch (Exception e) {
            log.info("HealthScreeningModel-getReportData:" + e);
            e.printStackTrace();
        }
        return reportData;
    }

    public List pidGetAllData(String patient_id) {
        List dataList = new ArrayList();
        try {
            dataList = healthScreeningDao.pidGetAllData(patient_id);
        } catch (Exception dbe) {
            log.info("HealthScreeningModel-pidGetAllData:patient_id:" + patient_id + " ; dbe:" + dbe);
            dbe.printStackTrace();
        }
        return dataList;
    }

    public Map formatSLCHISHSData(List dataList) {

        Map formatBasicMap = new LinkedHashMap();
        List formatDataList = new ArrayList();
        Map formatDataMap = new LinkedHashMap<>();
        if (dataList.size() > 0) {
            for (int i = 0; i < dataList.size(); i++) {
                formatDataMap = new LinkedHashMap<>();
                LinkedCaseInsensitiveMap dataMap = (LinkedCaseInsensitiveMap) dataList.get(i);
                if (i == 0) {
                    formatBasicMap.put("patient_id", dataMap.get("patient_id"));
                    formatBasicMap.put("first_name", dataMap.get("first_name"));
                    formatBasicMap.put("last_name", dataMap.get("last_name"));
                    formatBasicMap.put("sex", dataMap.get("sex"));
                    formatBasicMap.put("birth", dataMap.get("birth"));
                    formatBasicMap.put("case_id", dataMap.get("case_id"));
                }
                formatDataMap.put("report_no", dataMap.get("report_no"));
                formatDataMap.put("record_date", dataMap.get("record_date"));
                formatDataMap.put("record_time", dataMap.get("record_time"));
                formatDataMap.put("age", dataMap.get("age"));
                formatDataMap.put("pa_vi", dataMap.get("pa_vi"));
                formatDataMap.put("pa_walk", dataMap.get("pa_walk"));
                formatDataMap.put("pa_mi", dataMap.get("pa_mi"));
                formatDataMap.put("rda_food_fv", dataMap.get("rda_food_fv"));
                formatDataMap.put("rda_food_sd", dataMap.get("rda_food_sd"));
                formatDataMap.put("drink", dataMap.get("drink"));
                formatDataMap.put("quit_drink", dataMap.get("quit_drink"));
                formatDataMap.put("so_show_drink", dataMap.get("so_show_drink"));
                formatDataMap.put("frequency_drink", dataMap.get("frequency_drink"));
                formatDataMap.put("help_quit_drink", dataMap.get("help_quit_drink"));
                formatDataMap.put("cage_drink", dataMap.get("cage_drink"));
                formatDataMap.put("cage_annoyed_drink", dataMap.get("cage_annoyed_drink"));
                formatDataMap.put("cage_guilty_drink", dataMap.get("cage_guilty_drink"));
                formatDataMap.put("cage_morning_drink", dataMap.get("cage_morning_drink"));
                formatDataMap.put("cage_suggest", dataMap.get("cage_suggest"));
                formatDataMap.put("smoke", dataMap.get("smoke"));
                formatDataMap.put("quit_smoke", dataMap.get("quit_smoke"));
                formatDataMap.put("cigar", dataMap.get("cigar"));
                formatDataMap.put("frequency_cigar", dataMap.get("frequency_cigar"));
                formatDataMap.put("cigarette", dataMap.get("cigarette"));
                formatDataMap.put("frequency_cigarette", dataMap.get("frequency_cigarette"));
                formatDataMap.put("mixed", dataMap.get("mixed"));
                formatDataMap.put("frequency_mixed", dataMap.get("frequency_mixed"));
                formatDataMap.put("vapes", dataMap.get("vapes"));
                formatDataMap.put("frequency_vapes", dataMap.get("frequency_vapes"));
                formatDataMap.put("tried_quit_smoke", dataMap.get("tried_quit_smoke"));
                formatDataMap.put("help_quit_smoke", dataMap.get("help_quit_smoke"));
                formatDataMap.put("ip_do_things", dataMap.get("ip_do_things"));
                formatDataMap.put("feeling", dataMap.get("feeling"));
                formatDataMap.put("phq_score", dataMap.get("phq_score"));
                formatDataMap.put("height", dataMap.get("height"));
                formatDataMap.put("weight", dataMap.get("weight"));
                formatDataMap.put("bmi", dataMap.get("bmi"));
                formatDataMap.put("waist_circum", dataMap.get("waist_circum"));
                formatDataMap.put("sbp", dataMap.get("sbp"));
                formatDataMap.put("dbp", dataMap.get("dbp"));
                formatDataMap.put("pulse", dataMap.get("pulse"));
                formatDataMap.put("visceral_fat", dataMap.get("visceral_fat"));
                formatDataMap.put("body_fat", dataMap.get("body_fat"));
                formatDataMap.put("rbs", dataMap.get("rbs"));
                formatDataMap.put("fbs", dataMap.get("fbs"));
                formatDataMap.put("cholesterol", dataMap.get("cholesterol"));
                formatDataMap.put("hba1c", dataMap.get("hba1c"));
                formatDataMap.put("protein", dataMap.get("protein"));
                formatDataMap.put("remark", dataMap.get("remark"));
                formatDataMap.put("cv", dataMap.get("cv"));
                formatDataMap.put("kidney", dataMap.get("kidney"));
                formatDataMap.put("diabetes", dataMap.get("diabetes"));
                formatDataMap.put("no_diseases", dataMap.get("no_diseases"));
                formatDataMap.put("cv_risk_score", dataMap.get("cv_risk_score"));
                formatDataMap.put("dm_risk_age", dataMap.get("dm_risk_age"));
                formatDataMap.put("dm_risk_family", dataMap.get("dm_risk_family"));
                formatDataMap.put("dm_risk_waist", dataMap.get("dm_risk_waist"));
                formatDataMap.put("dm_risk_pa", dataMap.get("dm_risk_pa"));
                formatDataMap.put("dm_risk_food", dataMap.get("dm_risk_food"));
                formatDataMap.put("dm_risk_med", dataMap.get("dm_risk_med"));
                formatDataMap.put("dm_risk_bg", dataMap.get("dm_risk_bg"));
                formatDataMap.put("dm_risk_bmi", dataMap.get("dm_risk_bmi"));
                formatDataMap.put("dm_risk_score", dataMap.get("dm_risk_score"));
                formatDataMap.put("ref_polyclinic", dataMap.get("ref_polyclinic"));
                formatDataMap.put("ref_nurse", dataMap.get("ref_nurse"));
                formatDataMap.put("ref_fnp", dataMap.get("ref_fnp"));
                formatDataMap.put("ref_pnp", dataMap.get("ref_pnp"));
                formatDataMap.put("ref_doctor", dataMap.get("ref_doctor"));
                formatDataMap.put("ref_nutritionist", dataMap.get("ref_nutritionist"));
                formatDataMap.put("ref_physical_activity", dataMap.get("ref_physical_activity"));
                formatDataMap.put("ref_cdsmp", dataMap.get("ref_cdsmp"));
                formatDataMap.put("ref_pharec", dataMap.get("ref_pharec"));
                formatDataMap.put("ref_specialist", dataMap.get("ref_specialist"));
                formatDataMap.put("ref_internist", dataMap.get("ref_internist"));
                formatDataMap.put("ref_nephrologist", dataMap.get("ref_nephrologist"));
                formatDataMap.put("ref_ophthalmologist", dataMap.get("ref_ophthalmologist"));
                formatDataMap.put("ref_podiatry", dataMap.get("ref_podiatry"));
                formatDataMap.put("follow_up_month", dataMap.get("follow_up_month"));
                // formatDataMap.put("user_district_id", dataMap.get("user_district_id"));
                // formatDataMap.put("user_community_id", dataMap.get("user_community_id"));
                formatDataMap.put("center_out", dataMap.get("center_out"));
                formatDataMap.put("cholesterol_hl", dataMap.get("cholesterol_hl"));
                formatDataMap.put("spo2", dataMap.get("spo2"));
                formatDataList.add(formatDataMap);
            }
            formatBasicMap.put("health_screen", formatDataList);
        }

        return formatBasicMap;
    }

}
