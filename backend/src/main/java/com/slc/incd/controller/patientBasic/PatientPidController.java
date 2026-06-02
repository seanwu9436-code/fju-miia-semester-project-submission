package com.slc.incd.controller.patientBasic;

import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;

import com.slc.incd.model.patientBasic.PatientPidModel;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

@Controller
public class PatientPidController {

    private static final Logger log = LoggerFactory.getLogger("ptlog");

    @Autowired
    PatientPidModel patientPidModel;

    @RequestMapping(value = "/servlet/patientPid/pidReg", method = { RequestMethod.POST, RequestMethod.GET })
    public String patientNoPidList(Map<String, Object> model, HttpSession session, HttpServletRequest request) {
        String sys_use_username = session.getAttribute("USERNAME") == null ? "" : session.getAttribute("USERNAME").toString();

        List patientListData = patientPidModel.getPatientNoPidData(sys_use_username);

        model.put("patientListData", patientListData);
        return "patientBasic/PatientPid";
    }

    @RequestMapping(value = "/servlet/patientPid/editPidReg", method = { RequestMethod.POST, RequestMethod.GET })
    public String patientEditPidList(Map<String, Object> model, HttpSession session, HttpServletRequest request) {
        String s_pid = request.getParameter("s_pid") == null ? "": request.getParameter("s_pid").toString();
        List patientListData = patientPidModel.getPatientPidData(s_pid);

        model.put("patientListData", patientListData);
        return "patientBasic/PatientPid";
    }

    @ResponseBody
    @RequestMapping(value = "/servlet/patientPid/renewData", method = { RequestMethod.POST, RequestMethod.GET })
    public Map renewData(HttpSession session, HttpServletRequest request) {

        String sys_use_username = session.getAttribute("USERNAME") == null ? "": session.getAttribute("USERNAME").toString();
        String case_id = request.getParameter("case_id") == null ? "": request.getParameter("case_id").toString();
        String patient_id = request.getParameter("patient_id") == null ? "": request.getParameter("patient_id").toString();

        Map returnMap = patientPidModel.renewPid(case_id, patient_id, sys_use_username);
        return returnMap;
    }
}
