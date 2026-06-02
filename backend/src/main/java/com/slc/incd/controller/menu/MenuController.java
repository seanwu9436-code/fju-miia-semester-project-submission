package com.slc.incd.controller.menu;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;

import com.slc.incd.model.common.CommonModel;
import com.slc.incd.model.patientBasic.PatientPidModel;

import jakarta.servlet.http.HttpSession;

@Controller
public class MenuController {

    @Autowired
    CommonModel commonModel;

    @Autowired
    PatientPidModel patientPidModel;

    @RequestMapping(value = "/servlet/menu/backMenu")
    public String backMenu(Map<String, Object> model, HttpSession session) {
        String username = session.getAttribute("USERNAME") == null ? "" : session.getAttribute("USERNAME").toString();
        List functionList = commonModel.getUserUseFunction(username);
        List noPidData = patientPidModel.getPatientNoPidData(username);
        model.put("functionList", functionList);
        model.put("noPidNumber", Integer.toString(noPidData.size()));
        return "menu/FunctionMenu";
    }

}
