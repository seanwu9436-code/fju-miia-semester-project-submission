package com.slc.incd.controller.health;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import com.slc.incd.common.TimeUtility;
import com.slc.incd.entity.health.HealthScreeningForm;
import com.slc.incd.model.common.CommonModel;
import com.slc.incd.model.health.HealthScreeningModel;
import com.slc.incd.model.api.ApiModel;
import com.slc.incd.model.patientBasic.PatientBasicModel;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

@Controller
public class HealthScreeningController {

    private static final Logger log = LoggerFactory.getLogger("htlog");

    @Autowired
    CommonModel commonModel;

    @Autowired
    HealthScreeningModel healthScreeningModel;// healthScreening;

    @Autowired
    ApiModel apiModel;

    @Autowired
    PatientBasicModel patientBasicModel;
    /*
     * @RequestMapping(value = "/servlet/health/healthScreeningList", method = {
     * RequestMethod.POST, RequestMethod.GET })
     * public String healthScreeningList(Map<String, Object> model, HttpSession
     * session, HttpServletRequest request) {
     * String nowDate = TimeUtility.createDate();
     *
     * String registered_date = request.getParameter("registered_date") == null ?
     * nowDate : request.getParameter("registered_date").toString().replaceAll("-",
     * "");
     *
     * String s_nic = request.getParameter("s_nic") == null ? "" :
     * request.getParameter("s_nic").toString();
     * String s_birth = request.getParameter("s_birth") == null ? "" :
     * request.getParameter("s_birth").toString().replaceAll("-", "");
     * String s_mpi_id = request.getParameter("s_mpi_id") == null ? "" :
     * request.getParameter("s_mpi_id").toString();
     *
     * String queryType = request.getParameter("queryType") == null ? "" :
     * request.getParameter("queryType").toString();
     *
     * String userNo = null;
     * if("M".equals(queryType)){
     * userNo= session.getAttribute("USERNO").toString();
     * }
     * //List dataList =
     * patientBasicModel.getListPatientData(registered_date,s_nic,s_birth,s_mpi_id,
     * userNo);
     * //model.put("dataList", dataList);
     * model.put("s_nic", s_nic);
     * model.put("s_birth", s_birth);
     * model.put("s_mpi_id", s_mpi_id);
     * model.put("registered_date", registered_date);
     * return "health/HealthScreeningList";
     * }
     */

    @RequestMapping(value = "/servlet/health/healthScreening", method = { RequestMethod.POST, RequestMethod.GET })
    public String healthScreening(Map<String, Object> model, HttpSession session, HttpServletRequest request) {
        String case_id = request.getParameter("case_id") == null ? ""
                : request.getParameter("case_id").toString();
        String report_no = request.getParameter("report_no") == null ? ""
                : request.getParameter("report_no").toString();
        Map patientData = patientBasicModel.getPatientData(case_id);

        if (!"".equals(report_no)) {
            Map reportData = healthScreeningModel.getReportData(report_no);
            model.put("reportData", reportData);
        }

        List districList = commonModel.getDistricData();
        List communityList = commonModel.getCommunityData("");

        model.put("case_id", case_id);
        model.put("report_no", report_no);
        model.put("patientData", patientData);
        model.put("districList", districList);
        model.put("communityList", communityList);
        return "health/HealthScreening";
    }

    @RequestMapping(value = "/servlet/health/healthScreeningListData", method = { RequestMethod.POST,
            RequestMethod.GET })
    public String healthScreeningListData(String case_id, Map<String, Object> model, HttpSession session,
            HttpServletRequest request) {
        List dataList = healthScreeningModel.getAllData(case_id, "1");

        model.put("dataList", dataList);
        return "health/HealthScreeningData";
    }

    @RequestMapping(value = "/servlet/health/healthScreeningCurve", method = { RequestMethod.POST,
            RequestMethod.GET })
    public String healthScreeningCurve(String case_id, Map<String, Object> model, HttpSession session,
            HttpServletRequest request) {
        List dataList = healthScreeningModel.getAllData(case_id, "2");

        model.put("dataList", dataList);
        return "health/HealthScreeningCurve";
    }

    /**
     * @param session
     * @param request
     * @json 回應，新增修改報告
     */
    @ResponseBody
    @RequestMapping(value = "/servlet/health/deleteData", method = { RequestMethod.GET })
    public Map deleteData(HttpSession session, @RequestParam String report_no) {
        Map returnMap = new HashMap<>();
        if (!"".equals(report_no)) {
            String username = session.getAttribute("USERNAME") == null ? ""
                    : session.getAttribute("USERNAME").toString();
            returnMap = healthScreeningModel.deleteData(username, report_no);
        }
        return returnMap;
    }

    /**
     * @param session
     * @param request
     * @json 回應，新增修改報告
     */
    @ResponseBody
    @RequestMapping(value = "/servlet/health/renewData", method = { RequestMethod.POST, RequestMethod.GET })
    public Map renewData(HttpSession session, HttpServletRequest request) {
        String sys_use_username = session.getAttribute("USERNAME") == null ? ""
                : session.getAttribute("USERNAME").toString();
        String case_id = request.getParameter("case_id") == null ? ""
                : request.getParameter("case_id").toString();
        String report_no = request.getParameter("report_no") == null ? ""
                : request.getParameter("report_no").toString();

        String nowDate = TimeUtility.createDate();
        String nowTime = TimeUtility.createTime6();

        String sqlAction = null;
        if ("".equals(report_no)) {
            sqlAction = "I";
            report_no = healthScreeningModel.getReportNoSerial();
        } else {
            sqlAction = "U";
        }

        Map<String, Object> reqMap = new java.util.HashMap<>();
        request.getParameterMap().forEach((k, v) -> {
            if (v != null && v.length > 0) reqMap.put(k, v[0]);
        });
        reqMap.put("case_id", case_id);
        reqMap.put("report_no", report_no);

        String record_hour = request.getParameter("record_hour") == null ? "00" : request.getParameter("record_hour").toString();
        String record_min = request.getParameter("record_min") == null ? "00" : request.getParameter("record_min").toString();
        reqMap.put("record_time", record_hour + record_min);

        HealthScreeningForm healthScreeningForm = apiModel.transFormHealthScreeningData(reqMap, "web", sqlAction);

        if ("I".equals(sqlAction)) {
            healthScreeningForm.setCREATE_DATE(java.time.LocalDate.parse(nowDate, java.time.format.DateTimeFormatter.ofPattern("yyyyMMdd")));
            healthScreeningForm.setCREATE_TIME(java.time.LocalTime.parse(nowTime, java.time.format.DateTimeFormatter.ofPattern("HHmmss")));
            healthScreeningForm.setCREATE_USERNAME(sys_use_username);

            healthScreeningForm.setRECEIVE_DATE(java.time.LocalDate.parse(nowDate, java.time.format.DateTimeFormatter.ofPattern("yyyyMMdd")));
            healthScreeningForm.setRECEIVE_TIME(java.time.LocalTime.parse(nowTime, java.time.format.DateTimeFormatter.ofPattern("HHmmss")));
        }
        healthScreeningForm.setMODIFY_DATE(java.time.LocalDate.parse(nowDate, java.time.format.DateTimeFormatter.ofPattern("yyyyMMdd")));
        healthScreeningForm.setMODIFY_TIME(java.time.LocalTime.parse(nowTime, java.time.format.DateTimeFormatter.ofPattern("HHmmss")));
        healthScreeningForm.setMODIFY_USERNAME(sys_use_username);
        healthScreeningForm.setISDC(false);
        healthScreeningForm.setDC_DATE(null);
        healthScreeningForm.setDC_TIME(null);
        healthScreeningForm.setDC_USERNAME("");
        healthScreeningForm.setRECEIVE_MODIFY_DATE(java.time.LocalDate.parse(nowDate, java.time.format.DateTimeFormatter.ofPattern("yyyyMMdd")));
        healthScreeningForm.setRECEIVE_MODIFY_TIME(java.time.LocalTime.parse(nowTime, java.time.format.DateTimeFormatter.ofPattern("HHmmss")));

        String r_case_id = request.getParameter("receive_case_id") == null || "".equals(request.getParameter("receive_case_id")) ? case_id : request.getParameter("receive_case_id").toString();
        String r_report_no = request.getParameter("receive_report_no") == null || "".equals(request.getParameter("receive_report_no")) ? report_no : request.getParameter("receive_report_no").toString();
        healthScreeningForm.setRECEIVE_CASE_ID(r_case_id);
        healthScreeningForm.setRECEIVE_REPORT_NO(r_report_no);
        healthScreeningForm.setDEVICE_NAME("web");

        Map returnMap = healthScreeningModel.renewReport(healthScreeningForm, sqlAction, sys_use_username, report_no, "", "");
        return returnMap;
    }

    /***
     *
     * @param session
     * @param request
     * @return
     */
    @ResponseBody
    @RequestMapping(value = "/servlet/health/cvRisk", method = { RequestMethod.POST, RequestMethod.GET })
    public Map cvRisk(HttpSession session, HttpServletRequest request) {
        int cvRisk = 0;
        Map jsonMap = new HashMap();
        String cholesterol = request.getParameter("cholesterol") == null ? ""
                : request.getParameter("cholesterol").toString();
        double chol = "".equals(cholesterol) ? 0.0 : Double.parseDouble(cholesterol);
        double sbp = request.getParameter("sbp") == null ? 0.0
                : Double.parseDouble(request.getParameter("sbp").toString());
        double bmi = request.getParameter("bmi") == null || "".equals(request.getParameter("bmi")) ? 0.0
                : Double.parseDouble(request.getParameter("bmi").toString());
        String sex = request.getParameter("sex") == null ? "" : request.getParameter("sex").toString();
        int age = request.getParameter("age") == null ? 0
                : Integer.parseInt(request.getParameter("age").toString());
        String smoke = request.getParameter("smoke") == null ? "" : request.getParameter("smoke").toString();
        String with_diabetes = request.getParameter("with_diabetes") == null ? ""
                : request.getParameter("with_diabetes").toString();

        int cholSeq = 0;
        int sbpSeq = 0;
        int bmiSeq = 0;

        if (sbp >= 180) {
            sbpSeq = 0;
        } else if (sbp >= 160 && sbp <= 179) {
            sbpSeq = 1;
        } else if (sbp >= 140 && sbp <= 159) {
            sbpSeq = 2;
        } else if (sbp >= 120 && sbp <= 139) {
            sbpSeq = 3;
        } else if (sbp < 120) {
            sbpSeq = 4;
        }

        if (chol < 4) {
            cholSeq = 0;
        } else if (chol >= 4 && chol <= 4.9) {
            cholSeq = 1;
        } else if (chol >= 5 && chol <= 5.9) {
            cholSeq = 2;
        } else if (chol >= 6 && chol <= 6.9) {
            cholSeq = 3;
        } else if (chol >= 7) {
            cholSeq = 4;
        }

        if (bmi < 20.00) {
            bmiSeq = 0;
        } else if (bmi >= 20 && bmi < 25) {
            bmiSeq = 1;
        } else if (bmi >= 25 && bmi < 30) {
            bmiSeq = 2;
        } else if (bmi >= 30 && bmi < 35) {
            bmiSeq = 3;
        } else if (bmi >= 35) {
            bmiSeq = 4;
        }

        if ("".equals(cholesterol)) { // 沒有檢驗資料
            cvRisk = processNoLabRiskData(sex, age, smoke, sbpSeq, bmiSeq);
        } else { // 有檢驗資料

            if ("N".equals(with_diabetes)) { // 沒有糖尿病
                cvRisk = processNDLabRiskData(sex, age, smoke, sbpSeq, cholSeq);
            } else { // 有糖尿病
                cvRisk = processHDLabRiskData(sex, age, smoke, sbpSeq, cholSeq);
            }
        }

        jsonMap.put("cv_risk", Integer.toString(cvRisk));

        return jsonMap;
    }

    public int processNoLabRiskData(String sex, int age, String smoke, int sbpSeq, int bmiSeq) {
        int rtnData = 0;

        if ("M".equals(sex)) {
            if ("N".equals(smoke)) {
                if (age <= 44) {
                    int risk_array[][] = { { 5, 5, 6, 7, 9 }, { 3, 4, 4, 5, 6 }, { 2, 3, 3, 4, 4 },
                            { 2, 2, 2, 3, 3 },
                            { 1, 1, 1, 2, 2 } };
                    rtnData = risk_array[sbpSeq][bmiSeq];
                } else if (age >= 45 && age <= 49) {
                    int risk_array[][] = { { 6, 7, 8, 9, 11 }, { 4, 5, 6, 7, 8 }, { 3, 4, 4, 5, 6 },
                            { 2, 3, 3, 3, 4 },
                            { 2, 2, 2, 2, 3 } };
                    rtnData = risk_array[sbpSeq][bmiSeq];
                } else if (age >= 50 && age <= 54) {
                    int risk_array[][] = { { 8, 9, 10, 12, 14 }, { 6, 7, 8, 9, 10 },
                            { 4, 5, 6, 6, 7 },
                            { 3, 4, 4, 5, 5 }, { 2, 3, 3, 3, 4 } };
                    rtnData = risk_array[sbpSeq][bmiSeq];
                } else if (age >= 55 && age <= 59) {
                    int risk_array[][] = { { 10, 12, 13, 15, 17 }, { 8, 9, 10, 11, 13 },
                            { 6, 7, 7, 8, 10 },
                            { 4, 5, 6, 6, 7 }, { 3, 4, 4, 5, 5 } };
                    rtnData = risk_array[sbpSeq][bmiSeq];
                } else if (age >= 60 && age <= 64) {
                    int risk_array[][] = { { 14, 15, 17, 18, 21 }, { 11, 12, 13, 14, 16 },
                            { 8, 9, 10, 11, 12 },
                            { 6, 7, 8, 9, 10 }, { 5, 5, 6, 7, 7 } };
                    rtnData = risk_array[sbpSeq][bmiSeq];
                } else if (age >= 65 && age <= 69) {
                    int risk_array[][] = { { 18, 19, 21, 23, 25 }, { 14, 15, 17, 18, 20 },
                            { 11, 12, 13, 15, 16 },
                            { 9, 10, 11, 12, 13 }, { 7, 8, 8, 9, 10 } };
                    rtnData = risk_array[sbpSeq][bmiSeq];
                } else if (age >= 70) {
                    int risk_array[][] = { { 23, 25, 27, 29, 31 }, { 19, 20, 22, 23, 25 },
                            { 15, 17, 18, 19, 21 },
                            { 13, 13, 15, 16, 17 }, { 10, 11, 12, 13, 14 } };
                    rtnData = risk_array[sbpSeq][bmiSeq];
                }
            } else {
                if (age <= 44) {
                    int risk_array[][] = { { 9, 11, 13, 15, 19 }, { 6, 8, 9, 11, 13 },
                            { 5, 5, 6, 8, 9 },
                            { 3, 4, 5, 5, 7 }, { 2, 3, 3, 4, 5 } };
                    rtnData = risk_array[sbpSeq][bmiSeq];
                } else if (age >= 45 && age <= 49) {
                    int risk_array[][] = { { 11, 13, 15, 18, 21 }, { 8, 9, 11, 13, 16 },
                            { 6, 7, 8, 10, 11 },
                            { 4, 5, 6, 7, 8 }, { 3, 3, 4, 5, 6 } };
                    rtnData = risk_array[sbpSeq][bmiSeq];
                } else if (age >= 50 && age <= 54) {
                    int risk_array[][] = { { 14, 16, 18, 21, 24 }, { 10, 12, 13, 16, 18 },
                            { 7, 9, 10, 12, 14 },
                            { 6, 6, 7, 9, 10 }, { 4, 5, 5, 6, 7 } };
                    rtnData = risk_array[sbpSeq][bmiSeq];
                } else if (age >= 55 && age <= 59) {
                    int risk_array[][] = { { 17, 19, 21, 24, 27 }, { 13, 14, 16, 19, 21 },
                            { 10, 11, 12, 14, 16 },
                            { 7, 8, 9, 11, 12 }, { 5, 6, 7, 8, 9 } };
                    rtnData = risk_array[sbpSeq][bmiSeq];
                } else if (age >= 60 && age <= 64) {
                    int risk_array[][] = { { 20, 23, 25, 28, 31 }, { 16, 18, 20, 22, 24 },
                            { 12, 14, 15, 17, 19 },
                            { 10, 11, 12, 13, 15 }, { 7, 8, 9, 10, 12 } };
                    rtnData = risk_array[sbpSeq][bmiSeq];
                } else if (age >= 65 && age <= 69) {
                    int risk_array[][] = { { 25, 27, 29, 32, 35 }, { 20, 22, 24, 26, 28 },
                            { 16, 17, 19, 21, 23 },
                            { 13, 14, 15, 17, 18 }, { 10, 11, 12, 13, 14 } };
                    rtnData = risk_array[sbpSeq][bmiSeq];
                } else if (age >= 70) {
                    int risk_array[][] = { { 30, 32, 34, 37, 39 }, { 25, 26, 28, 30, 33 },
                            { 20, 22, 23, 25, 27 },
                            { 16, 18, 19, 20, 22 }, { 13, 14, 15, 17, 18 } };
                    rtnData = risk_array[sbpSeq][bmiSeq];
                }
            }
        } else {

            if ("N".equals(smoke)) {
                if (age <= 44) {
                    int risk_array[][] = { { 4, 5, 5, 5, 5 }, { 3, 3, 3, 4, 4 }, { 2, 2, 2, 3, 3 },
                            { 2, 2, 2, 2, 2 },
                            { 1, 1, 1, 1, 1 } };
                    rtnData = risk_array[sbpSeq][bmiSeq];
                } else if (age >= 45 && age <= 49) {
                    int risk_array[][] = { { 5, 6, 6, 6, 7 }, { 4, 4, 4, 5, 5 }, { 3, 3, 3, 4, 4 },
                            { 2, 2, 2, 3, 3 },
                            { 2, 2, 2, 2, 2 } };
                    rtnData = risk_array[sbpSeq][bmiSeq];
                } else if (age >= 50 && age <= 54) {
                    int risk_array[][] = { { 7, 7, 8, 8, 9 }, { 5, 6, 6, 6, 7 }, { 4, 4, 4, 5, 5 },
                            { 3, 3, 3, 4, 4 },
                            { 2, 2, 3, 3, 3 } };
                    rtnData = risk_array[sbpSeq][bmiSeq];
                } else if (age >= 55 && age <= 59) {
                    int risk_array[][] = { { 9, 9, 10, 10, 11 }, { 7, 7, 8, 8, 9 },
                            { 5, 6, 6, 6, 7 },
                            { 4, 4, 5, 5, 5 }, { 3, 3, 4, 4, 4 } };
                    rtnData = risk_array[sbpSeq][bmiSeq];
                } else if (age >= 60 && age <= 64) {
                    int risk_array[][] = { { 12, 12, 13, 13, 14 }, { 9, 10, 10, 11, 11 },
                            { 7, 8, 8, 8, 9 },
                            { 6, 6, 6, 7, 7 }, { 5, 5, 5, 5, 6 } };
                    rtnData = risk_array[sbpSeq][bmiSeq];
                } else if (age >= 65 && age <= 69) {
                    int risk_array[][] = { { 15, 16, 16, 17, 18 }, { 12, 13, 13, 14, 15 },
                            { 10, 10, 11, 11, 12 },
                            { 8, 8, 9, 9, 10 }, { 7, 7, 7, 8, 8 } };
                    rtnData = risk_array[sbpSeq][bmiSeq];
                } else if (age >= 70) {
                    int risk_array[][] = { { 19, 20, 21, 22, 22 }, { 16, 17, 17, 18, 19 },
                            { 14, 14, 15, 15, 16 },
                            { 11, 12, 12, 13, 13 }, { 9, 10, 10, 11, 11 } };
                    rtnData = risk_array[sbpSeq][bmiSeq];
                }
            } else {
                if (age <= 44) {
                    int risk_array[][] = { { 10, 11, 12, 12, 13 }, { 7, 8, 8, 9, 10 },
                            { 5, 6, 6, 7, 7 },
                            { 4, 4, 4, 5, 5 }, { 3, 3, 3, 4, 4 } };
                    rtnData = risk_array[sbpSeq][bmiSeq];
                } else if (age >= 45 && age <= 49) {

                    int risk_array[][] = { { 12, 13, 14, 14, 16 }, { 9, 9, 10, 11, 12 },
                            { 7, 7, 8, 8, 9 },
                            { 5, 5, 6, 6, 7 }, { 4, 4, 4, 5, 5 } };
                    rtnData = risk_array[sbpSeq][bmiSeq];
                } else if (age >= 50 && age <= 54) {
                    int risk_array[][] = { { 14, 15, 16, 17, 18 }, { 11, 11, 12, 13, 14 },
                            { 8, 9, 9, 10, 11 },
                            { 6, 7, 7, 8, 8 }, { 5, 5, 5, 6, 6 } };
                    rtnData = risk_array[sbpSeq][bmiSeq];
                } else if (age >= 55 && age <= 59) {
                    int risk_array[][] = { { 17, 18, 19, 20, 21 }, { 13, 14, 15, 16, 17 },
                            { 10, 11, 11, 12, 13 },
                            { 8, 8, 9, 10, 10 }, { 6, 7, 7, 7, 8 } };
                    rtnData = risk_array[sbpSeq][bmiSeq];
                } else if (age >= 60 && age <= 64) {
                    int risk_array[][] = { { 20, 21, 22, 23, 24 }, { 16, 17, 18, 19, 20 },
                            { 13, 13, 14, 15, 16 },
                            { 10, 11, 11, 12, 13 }, { 8, 9, 9, 9, 10 } };
                    rtnData = risk_array[sbpSeq][bmiSeq];
                } else if (age >= 65 && age <= 69) {
                    int risk_array[][] = { { 23, 24, 25, 27, 28 }, { 19, 20, 21, 22, 23 },
                            { 16, 17, 17, 18, 19 },
                            { 13, 14, 14, 15, 16 }, { 11, 11, 12, 12, 13 } };
                    rtnData = risk_array[sbpSeq][bmiSeq];
                } else if (age >= 70) {
                    int risk_array[][] = { { 28, 29, 30, 31, 32 }, { 23, 24, 25, 26, 27 },
                            { 20, 20, 21, 22, 23 },
                            { 16, 17, 18, 18, 19 }, { 14, 14, 15, 15, 16 } };
                    rtnData = risk_array[sbpSeq][bmiSeq];
                }
            }
        }
        return rtnData;
    }

    public int processNDLabRiskData(String sex, int age, String smoke, int sbpSeq, int cholSeq) {
        int rtnData = 0;

        if ("M".equals(sex)) {
            if ("N".equals(smoke)) {
                if (age <= 44) {
                    int risk_array[][] = { { 5, 5, 6, 7, 8 }, { 3, 4, 4, 5, 6 }, { 2, 3, 3, 4, 4 },
                            { 2, 2, 2, 3, 3 },
                            { 1, 1, 2, 2, 2 } };
                    rtnData = risk_array[sbpSeq][cholSeq];
                } else if (age >= 45 && age <= 49) {
                    int risk_array[][] = { { 6, 7, 8, 9, 10 }, { 4, 5, 6, 6, 8 }, { 3, 3, 4, 5, 6 },
                            { 2, 3, 3, 3, 4 },
                            { 2, 2, 2, 3, 3 } };
                    rtnData = risk_array[sbpSeq][cholSeq];
                } else if (age >= 50 && age <= 54) {
                    int risk_array[][] = { { 8, 9, 10, 11, 13 }, { 6, 6, 7, 8, 10 },
                            { 4, 5, 5, 6, 7 },
                            { 3, 4, 4, 5, 6 }, { 2, 3, 3, 4, 4 } };
                    rtnData = risk_array[sbpSeq][cholSeq];
                } else if (age >= 55 && age <= 59) {
                    int risk_array[][] = { { 10, 11, 13, 14, 16 }, { 8, 9, 10, 11, 13 },
                            { 6, 6, 7, 8, 10 },
                            { 4, 5, 6, 6, 7 }, { 3, 4, 4, 5, 6 } };
                    rtnData = risk_array[sbpSeq][cholSeq];
                } else if (age >= 60 && age <= 64) {
                    int risk_array[][] = { { 13, 14, 16, 18, 21 }, { 10, 11, 13, 14, 16 },
                            { 8, 9, 10, 11, 13 },
                            { 6, 7, 8, 9, 10 }, { 5, 5, 6, 7, 8 } };
                    rtnData = risk_array[sbpSeq][cholSeq];
                } else if (age >= 65 && age <= 69) {
                    int risk_array[][] = { { 17, 19, 21, 23, 26 }, { 13, 15, 17, 19, 21 },
                            { 11, 12, 13, 15, 17 },
                            { 9, 9, 11, 12, 13 }, { 7, 8, 8, 10, 11 } };
                    rtnData = risk_array[sbpSeq][cholSeq];
                } else if (age >= 70) {
                    int risk_array[][] = { { 22, 24, 26, 29, 32 }, { 18, 20, 22, 24, 26 },
                            { 15, 16, 18, 20, 22 },
                            { 12, 13, 14, 16, 18 }, { 10, 11, 12, 13, 15 } };
                    rtnData = risk_array[sbpSeq][cholSeq];
                }
            } else {
                if (age <= 44) {
                    int risk_array[][] = { { 9, 10, 11, 13, 16 }, { 6, 7, 8, 10, 12 },
                            { 4, 5, 6, 7, 9 },
                            { 3, 4, 4, 5, 6 }, { 2, 3, 3, 4, 5 } };
                    rtnData = risk_array[sbpSeq][cholSeq];
                } else if (age >= 45 && age <= 49) {
                    int risk_array[][] = { { 10, 12, 14, 16, 19 }, { 8, 9, 10, 12, 14 },
                            { 6, 6, 7, 9, 11 },
                            { 4, 5, 5, 7, 8 }, { 3, 3, 4, 5, 6 } };
                    rtnData = risk_array[sbpSeq][cholSeq];
                } else if (age >= 50 && age <= 54) {
                    int risk_array[][] = { { 13, 14, 16, 19, 22 }, { 9, 11, 12, 14, 17 },
                            { 7, 8, 9, 11, 13 },
                            { 5, 6, 7, 8, 10 }, { 4, 4, 5, 6, 7 } };
                    rtnData = risk_array[sbpSeq][cholSeq];
                } else if (age >= 55 && age <= 59) {
                    int risk_array[][] = { { 15, 17, 20, 22, 26 }, { 12, 13, 15, 17, 20 },
                            { 9, 10, 12, 14, 16 },
                            { 7, 8, 9, 10, 12 }, { 5, 6, 7, 8, 9 } };
                    rtnData = risk_array[sbpSeq][cholSeq];
                } else if (age >= 60 && age <= 64) {
                    int risk_array[][] = { { 19, 21, 23, 26, 30 }, { 15, 16, 19, 21, 24 },
                            { 12, 13, 15, 17, 19 },
                            { 9, 10, 12, 13, 15 }, { 7, 8, 9, 10, 12 } };
                    rtnData = risk_array[sbpSeq][cholSeq];
                } else if (age >= 65 && age <= 69) {
                    int risk_array[][] = { { 23, 25, 18, 31, 34 }, { 18, 20, 23, 25, 28 },
                            { 15, 16, 18, 21, 23 },
                            { 12, 13, 15, 17, 19 }, { 9, 10, 12, 13, 15 } };
                    rtnData = risk_array[sbpSeq][cholSeq];
                } else if (age >= 70) {
                    int risk_array[][] = { { 27, 30, 33, 36, 40 }, { 23, 25, 27, 30, 33 },
                            { 19, 20, 23, 25, 28 },
                            { 15, 17, 19, 21, 23 }, { 12, 14, 15, 17, 19 } };
                    rtnData = risk_array[sbpSeq][cholSeq];
                }
            }
        } else {

            if ("N".equals(smoke)) {
                if (age <= 44) {
                    int risk_array[][] = { { 3, 4, 4, 5, 5 }, { 3, 3, 3, 3, 4 }, { 2, 2, 2, 3, 3 },
                            { 1, 1, 2, 2, 2 },
                            { 1, 1, 1, 1, 2 } };
                    rtnData = risk_array[sbpSeq][cholSeq];
                } else if (age >= 45 && age <= 49) {
                    int risk_array[][] = { { 4, 5, 5, 6, 6 }, { 3, 4, 4, 4, 5 }, { 3, 3, 3, 3, 4 },
                            { 2, 2, 2, 3, 3 },
                            { 1, 2, 2, 2, 2 } };
                    rtnData = risk_array[sbpSeq][cholSeq];
                } else if (age >= 50 && age <= 54) {
                    int risk_array[][] = { { 6, 6, 7, 7, 8 }, { 4, 5, 5, 6, 6 }, { 3, 4, 4, 5, 5 },
                            { 3, 3, 3, 3, 4 },
                            { 2, 2, 2, 3, 3 } };
                    rtnData = risk_array[sbpSeq][cholSeq];
                } else if (age >= 55 && age <= 59) {
                    int risk_array[][] = { { 8, 8, 9, 10, 10 }, { 6, 6, 7, 8, 8 },
                            { 5, 5, 6, 6, 7 }, { 4, 4, 4, 5, 5 },
                            { 3, 3, 3, 4, 4 } };
                    rtnData = risk_array[sbpSeq][cholSeq];
                } else if (age >= 60 && age <= 64) {
                    int risk_array[][] = { { 10, 11, 11, 12, 13 }, { 8, 9, 9, 10, 11 },
                            { 7, 7, 7, 8, 9 },
                            { 5, 6, 6, 7, 7 }, { 4, 5, 5, 5, 6 } };
                    rtnData = risk_array[sbpSeq][cholSeq];
                } else if (age >= 65 && age <= 69) {
                    int risk_array[][] = { { 13, 14, 15, 16, 17 }, { 11, 12, 12, 13, 14 },
                            { 9, 10, 10, 11, 11 },
                            { 7, 8, 8, 9, 9 }, { 6, 6, 7, 7, 8 } };
                    rtnData = risk_array[sbpSeq][cholSeq];
                } else if (age >= 70) {
                    int risk_array[][] = { { 17, 18, 19, 20, 21 }, { 15, 15, 16, 17, 18 },
                            { 12, 13, 14, 14, 15 },
                            { 10, 11, 11, 12, 13 }, { 9, 9, 10, 10, 11 } };
                    rtnData = risk_array[sbpSeq][cholSeq];
                }
            } else {
                if (age <= 44) {
                    int risk_array[][] = { { 8, 8, 9, 11, 12 }, { 6, 6, 7, 8, 9 },
                            { 4, 5, 5, 6, 7 }, { 3, 4, 4, 5, 5 },
                            { 2, 3, 3, 3, 4 } };
                    rtnData = risk_array[sbpSeq][cholSeq];
                } else if (age >= 45 && age <= 49) {
                    int risk_array[][] = { { 9, 10, 11, 13, 14 }, { 7, 8, 9, 10, 11 },
                            { 5, 6, 7, 8, 8 },
                            { 4, 5, 5, 6, 7 }, { 3, 3, 4, 4, 5 } };
                    rtnData = risk_array[sbpSeq][cholSeq];
                } else if (age >= 50 && age <= 54) {
                    int risk_array[][] = { { 11, 12, 13, 15, 16 }, { 9, 10, 11, 12, 13 },
                            { 7, 7, 8, 9, 10 },
                            { 5, 6, 6, 7, 8 }, { 4, 5, 5, 6, 6 } };
                    rtnData = risk_array[sbpSeq][cholSeq];
                } else if (age >= 55 && age <= 59) {
                    int risk_array[][] = { { 14, 15, 16, 17, 19 }, { 11, 12, 13, 14, 15 },
                            { 9, 9, 10, 11, 12 },
                            { 7, 7, 8, 9, 10 }, { 5, 6, 6, 7, 8 } };
                    rtnData = risk_array[sbpSeq][cholSeq];
                } else if (age >= 60 && age <= 64) {
                    int risk_array[][] = { { 17, 18, 19, 20, 22 }, { 13, 14, 16, 17, 18 },
                            { 11, 12, 13, 14, 15 },
                            { 9, 10, 10, 11, 12 }, { 7, 8, 8, 9, 10 } };
                    rtnData = risk_array[sbpSeq][cholSeq];
                } else if (age >= 65 && age <= 69) {
                    int risk_array[][] = { { 20, 21, 23, 24, 26 }, { 17, 18, 19, 20, 21 },
                            { 14, 15, 16, 17, 18 },
                            { 11, 12, 13, 14, 15 }, { 9, 10, 11, 11, 12 } };
                    rtnData = risk_array[sbpSeq][cholSeq];
                } else if (age >= 70) {
                    int risk_array[][] = { { 24, 25, 27, 28, 29 }, { 20, 21, 23, 24, 25 },
                            { 17, 18, 19, 20, 21 },
                            { 15, 15, 16, 17, 18 }, { 12, 13, 14, 14, 15 } };
                    rtnData = risk_array[sbpSeq][cholSeq];
                }
            }
        }
        return rtnData;
    }

    public int processHDLabRiskData(String sex, int age, String smoke, int sbpSeq, int cholSeq) {
        int rtnData = 0;
        if ("M".equals(sex)) {
            if ("N".equals(smoke)) {
                if (age <= 44) {
                    int risk_array[][] = { { 10, 11, 12, 14, 17 }, { 7, 8, 9, 10, 12 },
                            { 5, 5, 6, 8, 9 },
                            { 3, 4, 5, 5, 7 }, { 2, 3, 3, 4, 5 } };
                    rtnData = risk_array[sbpSeq][cholSeq];
                } else if (age >= 45 && age <= 49) {
                    int risk_array[][] = { { 11, 13, 15, 17, 20 }, { 8, 9, 11, 13, 15 },
                            { 6, 7, 8, 9, 11 },
                            { 4, 5, 6, 7, 8 }, { 3, 4, 4, 5, 6 } };
                    rtnData = risk_array[sbpSeq][cholSeq];
                } else if (age >= 50 && age <= 54) {
                    int risk_array[][] = { { 14, 15, 18, 20, 23 }, { 10, 12, 13, 15, 18 },
                            { 8, 9, 10, 12, 14 },
                            { 6, 7, 8, 9, 10 }, { 4, 5, 6, 7, 8 } };
                    rtnData = risk_array[sbpSeq][cholSeq];
                } else if (age >= 55 && age <= 59) {
                    int risk_array[][] = { { 17, 19, 21, 24, 27 }, { 13, 14, 16, 19, 22 },
                            { 10, 11, 13, 15, 17 },
                            { 7, 8, 10, 11, 13 }, { 6, 6, 7, 9, 10 } };
                    rtnData = risk_array[sbpSeq][cholSeq];
                } else if (age >= 60 && age <= 64) {
                    int risk_array[][] = { { 20, 22, 25, 18, 32 }, { 16, 18, 20, 23, 26 },
                            { 12, 14, 16, 18, 21 },
                            { 10, 11, 12, 14, 16 }, { 8, 9, 10, 11, 13 } };
                    rtnData = risk_array[sbpSeq][cholSeq];
                } else if (age >= 65 && age <= 69) {
                    int risk_array[][] = { { 24, 27, 30, 33, 37 }, { 20, 22, 24, 27, 31 },
                            { 16, 18, 20, 22, 25 },
                            { 13, 14, 16, 18, 20 }, { 10, 11, 13, 14, 16 } };
                    rtnData = risk_array[sbpSeq][cholSeq];
                } else if (age >= 70) {
                    int risk_array[][] = { { 29, 32, 35, 39, 43 }, { 24, 27, 29, 33, 36 },
                            { 20, 22, 24, 27, 30 },
                            { 16, 18, 20, 22, 25 }, { 13, 15, 17, 19, 21 } };
                    rtnData = risk_array[sbpSeq][cholSeq];
                }
            } else {
                if (age <= 44) {
                    int risk_array[][] = { { 17, 20, 23, 27, 32 }, { 13, 14, 17, 20, 24 },
                            { 9, 11, 12, 15, 18 },
                            { 6, 8, 9, 11, 14 }, { 5, 5, 7, 8, 10 } };
                    rtnData = risk_array[sbpSeq][cholSeq];
                } else if (age >= 45 && age <= 49) {
                    int risk_array[][] = { { 20, 22, 26, 30, 35 }, { 15, 17, 19, 23, 27 },
                            { 11, 12, 15, 17, 21 },
                            { 8, 9, 11, 13, 16 }, { 6, 7, 8, 10, 12 } };
                    rtnData = risk_array[sbpSeq][cholSeq];
                } else if (age >= 50 && age <= 54) {
                    int risk_array[][] = { { 22, 26, 29, 33, 38 }, { 17, 19, 22, 26, 30 },
                            { 13, 15, 17, 20, 24 },
                            { 10, 11, 13, 15, 18 }, { 7, 8, 10, 12, 14 } };
                    rtnData = risk_array[sbpSeq][cholSeq];
                } else if (age >= 55 && age <= 59) {
                    int risk_array[][] = { { 25, 18, 32, 36, 41 }, { 20, 22, 25, 29, 33 },
                            { 15, 17, 20, 23, 27 },
                            { 12, 13, 15, 18, 21 }, { 9, 10, 12, 14, 16 } };
                    rtnData = risk_array[sbpSeq][cholSeq];
                } else if (age >= 60 && age <= 64) {
                    int risk_array[][] = { { 29, 32, 36, 40, 45 }, { 23, 26, 29, 33, 37 },
                            { 18, 20, 23, 26, 30 },
                            { 14, 16, 18, 21, 24 }, { 11, 13, 15, 17, 19 } };
                    rtnData = risk_array[sbpSeq][cholSeq];
                } else if (age >= 65 && age <= 69) {
                    int risk_array[][] = { { 32, 36, 40, 44, 49 }, { 26, 29, 33, 37, 41 },
                            { 22, 24, 27, 30, 34 },
                            { 17, 19, 22, 25, 28 }, { 14, 16, 18, 20, 23 } };
                    rtnData = risk_array[sbpSeq][cholSeq];
                } else if (age >= 70) {
                    int risk_array[][] = { { 37, 40, 44, 48, 52 }, { 31, 34, 37, 41, 45 },
                            { 25, 28, 31, 34, 38 },
                            { 21, 23, 26, 29, 32 }, { 17, 19, 21, 24, 27 } };
                    rtnData = risk_array[sbpSeq][cholSeq];
                }
            }
        } else {

            if ("N".equals(smoke)) {
                if (age <= 44) {
                    int risk_array[][] = { { 8, 8, 9, 10, 12 }, { 6, 6, 7, 8, 9 },
                            { 4, 5, 5, 6, 7 }, { 3, 3, 4, 4, 5 },
                            { 2, 3, 3, 3, 4 } };
                    rtnData = risk_array[sbpSeq][cholSeq];
                } else if (age >= 45 && age <= 49) {
                    int risk_array[][] = { { 9, 10, 11, 13, 14 }, { 7, 8, 9, 10, 11 },
                            { 5, 6, 7, 7, 8 },
                            { 4, 5, 5, 6, 6 }, { 3, 3, 4, 4, 5 } };
                    rtnData = risk_array[sbpSeq][cholSeq];
                } else if (age >= 50 && age <= 54) {
                    int risk_array[][] = { { 11, 12, 14, 15, 17 }, { 9, 10, 11, 12, 13 },
                            { 7, 8, 8, 9, 10 },
                            { 5, 6, 7, 7, 8 }, { 4, 5, 5, 6, 6 } };
                    rtnData = risk_array[sbpSeq][cholSeq];
                } else if (age >= 55 && age <= 59) {
                    int risk_array[][] = { { 14, 15, 16, 18, 20 }, { 11, 12, 13, 14, 16 },
                            { 9, 10, 11, 12, 13 },
                            { 7, 8, 8, 9, 10 }, { 6, 6, 7, 7, 8 } };
                    rtnData = risk_array[sbpSeq][cholSeq];
                } else if (age >= 60 && age <= 64) {
                    int risk_array[][] = { { 17, 18, 20, 21, 23 }, { 14, 15, 16, 17, 19 },
                            { 11, 12, 13, 14, 15 },
                            { 9, 10, 11, 12, 13 }, { 7, 8, 9, 9, 10 } };
                    rtnData = risk_array[sbpSeq][cholSeq];
                } else if (age >= 65 && age <= 69) {
                    int risk_array[][] = { { 21, 22, 24, 25, 27 }, { 18, 19, 20, 21, 23 },
                            { 15, 16, 17, 18, 19 },
                            { 12, 13, 14, 15, 16 }, { 10, 11, 11, 12, 13 } };
                    rtnData = risk_array[sbpSeq][cholSeq];
                } else if (age >= 70) {
                    int risk_array[][] = { { 26, 27, 28, 30, 32 }, { 22, 23, 24, 26, 27 },
                            { 19, 20, 21, 22, 23 },
                            { 16, 17, 17, 18, 19 }, { 13, 14, 15, 16, 16 } };
                    rtnData = risk_array[sbpSeq][cholSeq];
                }
            } else {
                if (age <= 44) {
                    int risk_array[][] = { { 17, 19, 22, 24, 28 }, { 13, 15, 17, 19, 22 },
                            { 10, 11, 13, 15, 17 },
                            { 7, 8, 10, 11, 13 }, { 6, 6, 7, 9, 10 } };
                    rtnData = risk_array[sbpSeq][cholSeq];
                } else if (age >= 45 && age <= 49) {
                    int risk_array[][] = { { 19, 21, 24, 27, 30 }, { 15, 17, 19, 21, 24 },
                            { 12, 13, 15, 17, 19 },
                            { 9, 10, 11, 13, 15 }, { 7, 8, 9, 10, 12 } };
                    rtnData = risk_array[sbpSeq][cholSeq];
                } else if (age >= 50 && age <= 54) {
                    int risk_array[][] = { { 22, 24, 26, 29, 32 }, { 17, 19, 22, 24, 26 },
                            { 14, 15, 17, 19, 21 },
                            { 11, 12, 13, 15, 17 }, { 8, 9, 11, 12, 13 } };
                    rtnData = risk_array[sbpSeq][cholSeq];
                } else if (age >= 55 && age <= 59) {
                    int risk_array[][] = { { 25, 27, 29, 32, 35 }, { 20, 22, 24, 26, 29 },
                            { 16, 18, 19, 21, 23 },
                            { 13, 14, 16, 17, 19 }, { 10, 11, 13, 14, 15 } };
                    rtnData = risk_array[sbpSeq][cholSeq];
                } else if (age >= 60 && age <= 64) {
                    int risk_array[][] = { { 28, 30, 32, 35, 37 }, { 23, 25, 27, 29, 31 },
                            { 19, 21, 22, 24, 26 },
                            { 16, 17, 18, 20, 22 }, { 13, 14, 15, 16, 18 } };
                    rtnData = risk_array[sbpSeq][cholSeq];
                } else if (age >= 65 && age <= 69) {
                    int risk_array[][] = { { 32, 33, 35, 38, 40 }, { 27, 28, 30, 32, 34 },
                            { 22, 24, 25, 27, 29 },
                            { 19, 20, 21, 23, 24 }, { 15, 16, 18, 19, 20 } };
                    rtnData = risk_array[sbpSeq][cholSeq];
                } else if (age >= 70) {
                    int risk_array[][] = { { 35, 37, 39, 41, 43 }, { 30, 32, 34, 35, 37 },
                            { 26, 27, 29, 30, 32 },
                            { 22, 23, 25, 26, 27 }, { 19, 20, 21, 22, 23 } };
                    rtnData = risk_array[sbpSeq][cholSeq];
                }
            }
        }
        return rtnData;
    }

    /*
     * @ResponseBody
     *
     * @RequestMapping(value = "/servlet/health/getLastData", method =
     * RequestMethod.GET)
     * public Map getLastData(HttpServletRequest request) {
     * // Map 會被spring boot 映射成json object回傳
     * String case_id = request.getParameter("case_id") == null ? "" :
     * request.getParameter("case_id").toString();
     * Map jsonMap = healthScreening.getLastData(case_id);
     *
     * return jsonMap;// Map 會被spring boot 映射成json object回傳
     * }
     *
     */
}
