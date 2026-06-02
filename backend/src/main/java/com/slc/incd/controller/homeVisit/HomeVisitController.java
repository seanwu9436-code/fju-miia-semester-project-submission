package com.slc.incd.controller.homeVisit;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import com.slc.incd.common.TimeUtility;
import com.slc.incd.entity.homeVisit.HomeVisitForm;
import com.slc.incd.entity.homeVisit.HomeVisitWound;
import com.slc.incd.model.common.CommonModel;
import com.slc.incd.model.homeVisit.HomeVisitModel;
import com.slc.incd.model.api.ApiModel;
import com.slc.incd.model.patientBasic.PatientBasicModel;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import jakarta.servlet.http.Part;

@Controller
public class HomeVisitController {

    private static final Logger log = LoggerFactory.getLogger("hvlog");
    @Autowired
    CommonModel commonModel;
    @Autowired
    HomeVisitModel homeVisitModel;

    @Autowired
    ApiModel apiModel;

    @Autowired
    PatientBasicModel patientBasicModel;

    /**
     * 基本資料 & 暫存的data
     *
     * @param map
     * @param session
     * @param request
     * @return String
     */
    @RequestMapping(value = "/servlet/homeVisit/homeVisitForm", method = { RequestMethod.POST, RequestMethod.GET })
    public String homeVisitForm(Map<String, Object> map, HttpSession session, HttpServletRequest request) {
        String case_id = Optional.ofNullable(request.getParameter("case_id")).orElse("");
        String report_no = Optional.ofNullable(request.getParameter("report_no")).orElse("");
        Map<String, Object> patientData = patientBasicModel.getPatientData(case_id);

        map.put("case_id", case_id);
        map.put("report_no", report_no);
        map.put("patientData", patientData);
        return "homeVisit/HomeVisit";
    }

    /**
     * 家訪單筆資料
     *
     * @param report_no
     * @param session
     * @param request
     * @return Map
     */
    @ResponseBody
    @GetMapping("/servlet/homeVisit/homeVisitRecordData")
    public Map<String, Object> homeVisitRecordData(String report_no, HttpSession session, HttpServletRequest request) {
        return homeVisitModel.getReportData(report_no);
    }

    @GetMapping("/images/{filename}")
    public ResponseEntity<Resource> getImage(@PathVariable String filename) throws MalformedURLException {
        if (filename.length() < 7) {
            return ResponseEntity.badRequest().build();
        }

        Path basePath = Paths.get(System.getProperty("user.dir"), "uploads", filename.substring(1, 7))
                .toAbsolutePath().normalize();
        Path filePath = basePath.resolve(filename).normalize();

        if (!filePath.startsWith(basePath)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        log.info("Full path: {}", filePath.toAbsolutePath());

        Resource resource = new UrlResource(filePath.toUri());
        if (resource.exists() && resource.isReadable()) {
            String contentType;
            try {
                contentType = Files.probeContentType(filePath);
            } catch (IOException ex) {
                contentType = MediaType.APPLICATION_OCTET_STREAM_VALUE;
            }

            if (contentType == null) {
                contentType = MediaType.APPLICATION_OCTET_STREAM_VALUE;
            }

            return ResponseEntity.ok()
                    .contentType(MediaType.parseMediaType(contentType))
                    .body(resource);
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * 家訪歷史資料
     *
     * @param case_id
     * @param session
     * @param request
     * @return List
     */
    @ResponseBody
    @GetMapping("/servlet/homeVisit/homeVisitListData")
    public List<Map<String, Object>> homeVisitListData(String case_id, HttpSession session,
            HttpServletRequest request) {
        return homeVisitModel.getAllData(case_id);
    }

    /**
     * 家訪傷口歷史資料
     *
     * @param case_id
     * @param session
     * @param request
     * @return List
     */
    @ResponseBody
    @GetMapping("/servlet/homeVisit/homeVisitWoundList")
    public Map<String, Object> homeVisitWoundList(String case_id, int fetch, HttpSession session,
            HttpServletRequest request) {
        List<Map<String, Object>> woundList = homeVisitModel.getWoundListByCaseID(case_id, true, fetch);
        int woundCount = homeVisitModel.getWoundCountByCaseID(case_id);
        // 按 REPORT_NO 分組成 Map，保持順序
        // 取出 Map 的 value，轉成 List<List<HomeVisitWound>>
        List<List<Map<String, Object>>> dataList = woundList.stream()
                .collect(Collectors.groupingBy(
                        m -> m.get("REPORT_NO").toString(),
                        LinkedHashMap::new,
                        Collectors.toList()))
                .values()
                .stream()
                .collect(Collectors.toList());
        Map<String, Object> resultMap = new HashMap<>();
        resultMap.put("list", dataList);
        resultMap.put("count", woundCount);
        return resultMap;
    }

    /**
     * 新增修改報告
     *
     * @param session
     * @param request
     * @return Map
     */
    @ResponseBody
    @PostMapping("/servlet/homeVisit/renewData")
    public Map<String, Object> renewData(HttpSession session, HttpServletRequest request) {
        String sys_use_username = session.getAttribute("USERNAME").toString();
        String case_id = request.getParameter("case_id");
        String report_no = request.getParameter("report_no");

        String nowDate = TimeUtility.createDate();
        String nowTime = TimeUtility.createTime6();

        String sqlAction;
        if (report_no == null || report_no.isEmpty()) {
            sqlAction = "I";
            report_no = homeVisitModel.getReportNoSerial();
        } else {
            sqlAction = "U";
        }

        Map<String, Object> reqMap = new java.util.HashMap<>();
        request.getParameterMap().forEach((k, v) -> {
            if (v != null && v.length > 0) reqMap.put(k, v[0]);
        });
        reqMap.put("case_id", case_id);
        reqMap.put("report_no", report_no);

        String record_hour = java.util.Optional.ofNullable(request.getParameter("record_hour")).orElse("00");
        String record_min = java.util.Optional.ofNullable(request.getParameter("record_min")).orElse("00");
        reqMap.put("record_time", record_hour + record_min);

        HomeVisitForm homeVisitForm = apiModel.transFormHomeVisitData(reqMap, sqlAction);

        if ("I".equals(sqlAction)) {
            homeVisitForm.setCREATE_DATE(java.time.LocalDate.parse(nowDate, java.time.format.DateTimeFormatter.ofPattern("yyyyMMdd")));
            homeVisitForm.setCREATE_TIME(java.time.LocalTime.parse(nowTime, java.time.format.DateTimeFormatter.ofPattern("HHmmss")));
            homeVisitForm.setCREATE_USERNAME(sys_use_username);
            homeVisitForm.setRECEIVE_DATE(java.time.LocalDate.parse(nowDate, java.time.format.DateTimeFormatter.ofPattern("yyyyMMdd")));
            homeVisitForm.setRECEIVE_TIME(java.time.LocalTime.parse(nowTime, java.time.format.DateTimeFormatter.ofPattern("HHmmss")));
        }
        homeVisitForm.setRECEIVE_MODIFY_DATE(java.time.LocalDate.parse(nowDate, java.time.format.DateTimeFormatter.ofPattern("yyyyMMdd")));
        homeVisitForm.setRECEIVE_MODIFY_TIME(java.time.LocalTime.parse(nowTime, java.time.format.DateTimeFormatter.ofPattern("HHmmss")));
        homeVisitForm.setMODIFY_DATE(java.time.LocalDate.parse(nowDate, java.time.format.DateTimeFormatter.ofPattern("yyyyMMdd")));
        homeVisitForm.setMODIFY_TIME(java.time.LocalTime.parse(nowTime, java.time.format.DateTimeFormatter.ofPattern("HHmmss")));
        homeVisitForm.setMODIFY_USERNAME(sys_use_username);
        homeVisitForm.setISDC(false);
        homeVisitForm.setDEVICE_NAME("web");

        Map<String, Object> returnMap = homeVisitModel.renewReport(homeVisitForm, sqlAction, sys_use_username, report_no, "", "");

        try {
            String userDir = System.getProperty("user.dir");
            List<HomeVisitWound> woundList = new ArrayList<>();
            for (int i = 1; i <= 5; i++) {
                Map<String, Object> woundMap = new java.util.HashMap<>();
                woundMap.put("SQL_ACTION", sqlAction);
                woundMap.put("WOUND_SORT", String.valueOf(i));

                String l = request.getParameter("wound" + i + "_l");
                woundMap.put("WOUND_LENGTH", l);
                String w = request.getParameter("wound" + i + "_w");
                woundMap.put("WOUND_WIDTH", w);
                String d = request.getParameter("wound" + i + "_d");
                woundMap.put("WOUND_DEPTH", d);

                Part part = request.getPart("img" + i);
                String image = request.getParameter("wound" + i + "_name");

                if (part != null && part.getSubmittedFileName() != null && !part.getSubmittedFileName().isEmpty()) {
                    String fileName = part.getSubmittedFileName();
                    String fileType = "";
                    String mimeType = part.getContentType();
                    if (fileName != null && fileName.contains(".")) {
                        if (!mimeType.startsWith("image/")) {
                            log.error("incorrect file type.");
                            continue;
                        }
                        fileType = fileName.substring(fileName.lastIndexOf('.') + 1).toLowerCase();
                    }

                    String writeName = String.format("%s_%s.%s", report_no, i, fileType);
                    String subFolder = writeName.substring(1, 7);
                    String uploadDir = userDir + File.separator + "uploads" + File.separator + subFolder;
                    Files.createDirectories(Paths.get(uploadDir));
                    try (InputStream fileContent = part.getInputStream()) {
                        Files.copy(fileContent, Paths.get(uploadDir, writeName), StandardCopyOption.REPLACE_EXISTING);
                    }
                    woundMap.put("UPLOAD", "Y");
                    woundMap.put("IMAGE_NAME", writeName);
                } else {
                    if ((l == null || l.isEmpty()) && (w == null || w.isEmpty()) && (d == null || d.isEmpty()) && (image == null || image.isEmpty())) {
                        continue;
                    } else {
                        woundMap.put("UPLOAD", "N");
                        woundMap.put("IMAGE_NAME", image);
                    }
                }

                HomeVisitWound homeVisitWound = apiModel.transFormHomeVisitWound(woundMap, returnMap);
                woundList.add(homeVisitWound);
            }

            List<String> newWoundNameList = woundList.stream().map(i -> i.getIMAGE_NAME()).collect(Collectors.toList());
            List<String> oldWoundNameList = homeVisitModel.getWoundListByReportNo(report_no).stream()
                    .map(i -> i.getIMAGE_NAME())
                    .collect(Collectors.toList());
            List<String> removeNameList = oldWoundNameList.stream()
                    .filter(item -> !newWoundNameList.contains(item))
                    .collect(Collectors.toList());

            for (String filename : removeNameList) {
                if (filename != null && filename.length() >= 7) {
                    Path imagePath = Paths.get(System.getProperty("user.dir"), "uploads", filename.substring(1, 7), filename);
                    try {
                        Files.deleteIfExists(imagePath);
                    } catch (IOException e) {
                        log.error("file delete failed: " + filename);
                        log.error("renewData e: ", e);
                    }
                }
            }
            homeVisitModel.renewWound(report_no, woundList);
        } catch (Exception e) {
            log.error("HomeVisitController-renewData error ", e);
        }
        return returnMap;
    }

    /**
     * 刪除報告
     *
     * @param session
     * @param request
     * @json boolean
     */
    @ResponseBody
    @GetMapping("/servlet/homeVisit/deleteData")
    public boolean deleteData(HttpSession session, @RequestParam String report_no) {
        boolean status = false;
        if (!"".equals(report_no)) {
            String username = session.getAttribute("USERNAME") == null ? ""
                    : session.getAttribute("USERNAME").toString();
            status = homeVisitModel.deleteData(username, report_no);
        }
        return status;
    }

}
