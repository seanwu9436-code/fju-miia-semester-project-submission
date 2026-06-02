package com.slc.incd.controller.patientBasic;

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
import com.slc.incd.entity.patientBasic.PatientBasicForm;
import com.slc.incd.model.common.CommonModel;
import com.slc.incd.model.patientBasic.PatientBasicModel;
import com.slc.incd.model.api.ApiModel;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

@Controller
public class PatientBasicController {

    private static final Logger log = LoggerFactory.getLogger("ptlog");

    @Autowired
    CommonModel commonModel;

    @Autowired
    PatientBasicModel patientBasicModel;

    @Autowired
    ApiModel apiModel;

    @RequestMapping(value = "/servlet/patientBasic/PtList", method = { RequestMethod.POST, RequestMethod.GET })
    public String patientList(Map<String, Object> model, HttpSession session, HttpServletRequest request) {

        return "patientBasic/PatientList";
    }

    @RequestMapping(value = "/servlet/patientBasic/getPatientListData", method = { RequestMethod.POST,
            RequestMethod.GET })
    public String getPatientListData(Map<String, Object> model, HttpSession session, HttpServletRequest request) {

        String s_registered_date = request.getParameter("s_registered_date") == null ? ""
                : request.getParameter("s_registered_date").toString();
        String s_case_id = request.getParameter("s_case_id") == null ? ""
                : request.getParameter("s_case_id").toString();
        String s_nic = request.getParameter("s_nic") == null ? "" : request.getParameter("s_nic").toString();
        String s_pid = request.getParameter("s_pid") == null ? "" : request.getParameter("s_pid").toString();
        String s_first_name = request.getParameter("s_first_name") == null ? ""
                : request.getParameter("s_first_name").toString().trim();
        String s_last_name = request.getParameter("s_last_name") == null ? ""
                : request.getParameter("s_last_name").toString().trim();
        String s_birth = request.getParameter("s_birth") == null ? ""
                : request.getParameter("s_birth").toString();

        List patientListData = patientBasicModel.getPatientListData(s_registered_date.replaceAll("-", ""), s_case_id,
                s_nic, s_pid, s_first_name.toUpperCase(),
                s_last_name.toUpperCase(), s_birth.replaceAll("-", ""));
        if (patientListData.size() == 0) {
            model.put("no_patient_data", "Y");
        }

        model.put("s_registered_date", s_registered_date);
        model.put("s_case_id", s_case_id);
        model.put("s_nic", s_nic);
        model.put("s_pid", s_pid);
        model.put("s_first_name", s_first_name);
        model.put("s_last_name", s_last_name);
        model.put("s_birth", s_birth);
        model.put("patientListData", patientListData);
        return "patientBasic/PatientList";
    }

    @RequestMapping(value = "/servlet/patientBasic/PtBasic", method = { RequestMethod.POST, RequestMethod.GET })
    public String patientBasicData(Map<String, Object> model, HttpSession session, HttpServletRequest request) {
        String case_id = request.getParameter("case_id") == null ? "" : request.getParameter("case_id").toString();

        String s_nic = request.getParameter("s_nic") == null ? "" : request.getParameter("s_nic").toString();
        String s_pid = request.getParameter("s_pid") == null ? "" : request.getParameter("s_pid").toString();
        String s_first_name = request.getParameter("s_first_name") == null ? "" : request.getParameter("s_first_name").toString();
        String s_last_name = request.getParameter("s_last_name") == null ? "" : request.getParameter("s_last_name").toString();
        String s_birth = request.getParameter("s_birth") == null ? "" : request.getParameter("s_birth").toString();

        if (!"".equals(case_id)) {
            Map patientData = patientBasicModel.getPatientData(case_id);
            model.put("patientData", patientData);
        }
        List nationalityDataList = commonModel.getCountryData();
        //List ethnicityDataList = commonModel.getEthnicityData();

        List districList = commonModel.getDistricData();
        List communityList = commonModel.getCommunityData("");

        model.put("nationalityDataList", nationalityDataList);
        //model.put("ethnicityDataList", ethnicityDataList);

        model.put("districList", districList);
        model.put("communityList", communityList);

        model.put("s_nic", s_nic);
        model.put("s_pid", s_pid);
        model.put("s_first_name", s_first_name);
        model.put("s_last_name", s_last_name);
        model.put("s_birth", s_birth);
        return "patientBasic/PatientBasic";
    }

    @ResponseBody
    @RequestMapping(value = "/servlet/patientBasic/renewData", method = { RequestMethod.POST, RequestMethod.GET })
    public Map renewData(HttpSession session, HttpServletRequest request) {

        String sys_use_username = session.getAttribute("USERNAME") == null ? ""
                : session.getAttribute("USERNAME").toString();
        String nowDate = TimeUtility.createDate();
        String nowTime = TimeUtility.createTime6();
        String case_id = request.getParameter("case_id") == null ? "" : request.getParameter("case_id").toString();
        String sqlAction = null;
        if ("".equals(case_id)) {
            case_id = patientBasicModel.getCaseSerial();
            sqlAction = "I";
        } else {
            sqlAction = "U";
        }

        Map<String, Object> reqMap = new java.util.HashMap<>();
        request.getParameterMap().forEach((k, v) -> {
            if (v != null && v.length > 0) reqMap.put(k, v[0]);
        });
        reqMap.put("case_id", case_id);

        PatientBasicForm patientBasicForm = apiModel.transFormPatientBasicData(reqMap, sqlAction);

        if ("I".equals(sqlAction)) {
            patientBasicForm.setCREATE_DATE(java.time.LocalDate.parse(nowDate, java.time.format.DateTimeFormatter.ofPattern("yyyyMMdd")));
            patientBasicForm.setCREATE_TIME(java.time.LocalTime.parse(nowTime, java.time.format.DateTimeFormatter.ofPattern("HHmmss")));
            patientBasicForm.setCREATE_USERNAME(sys_use_username);
        }
        patientBasicForm.setMODIFY_DATE(java.time.LocalDate.parse(nowDate, java.time.format.DateTimeFormatter.ofPattern("yyyyMMdd")));
        patientBasicForm.setMODIFY_TIME(java.time.LocalTime.parse(nowTime, java.time.format.DateTimeFormatter.ofPattern("HHmmss")));
        patientBasicForm.setMODIFY_USERNAME(sys_use_username);
        patientBasicForm.setISDC(false);

        Map returnMap = patientBasicModel.renewReport(patientBasicForm, sqlAction, sys_use_username, case_id,"");

        return returnMap;
    }

    /**
     * @param session
     * @param request
     * @json 回應，新增修改報告
     */
    @ResponseBody
    @RequestMapping(value = "/servlet/patientBasic/deleteData", method = { RequestMethod.GET })
    public Map deleteData(HttpSession session,@RequestParam String case_id) {
        Map returnMap = new HashMap<>();
        if(!"".equals(case_id)){
           String username = session.getAttribute("USERNAME") == null ? "" : session.getAttribute("USERNAME").toString();
           returnMap = patientBasicModel.deleteData(username,case_id);
        }
        return returnMap;
    }

}
