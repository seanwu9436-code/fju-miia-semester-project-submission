package com.slc.incd.controller.api;

import java.io.File;
import java.io.InputStream;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpResponse.BodyHandlers;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.multipart.MultipartFile;

import com.slc.incd.common.Argon2Utility;
import com.slc.incd.common.TimeUtility;
import com.slc.incd.common.Toolkit;
import com.slc.incd.entity.health.HealthScreeningForm;
import com.slc.incd.entity.homeVisit.HomeVisitForm;
import com.slc.incd.entity.homeVisit.HomeVisitWound;
import com.slc.incd.entity.patientBasic.PatientBasicForm;
import com.slc.incd.entity.sys.CreateUserForm;
import com.slc.incd.model.api.ApiModel;
import com.slc.incd.model.common.CommonModel;
import com.slc.incd.model.health.HealthScreeningModel;
import com.slc.incd.model.homeVisit.HomeVisitModel;
import com.slc.incd.model.login.LoginModel;
import com.slc.incd.model.patientBasic.PatientBasicModel;
import com.slc.incd.model.report.ReportModel;
import com.slc.incd.model.sys.CreateUserModel;
import com.slc.incd.security.JwtTokenProvider;

import jakarta.servlet.http.HttpServletRequest;

@Controller
// ApiController是專門處理api控制器的類別(API控制中心)
public class ApiController {
    // 建立一個固定的紀錄工具，不用建立物件，整個ApiController都可以使用這個工具來紀錄
    private static final Logger log = LoggerFactory.getLogger("apilog");

    // 請Spring準備這個工具
    // Spring會自動建立物件，並將物件傳入，所以後面不需要new
    // 工具種類(登入)以及工具名稱
    @Autowired
    LoginModel loginModel;

    @Autowired
    // 處裡病人的相關資料(基本資料)
    PatientBasicModel patientBasicModel;

    @Autowired
    // 處裡病人的健康檢查資料
    HealthScreeningModel healthScreeningModel;

    @Autowired
    // 處裡病人的居家護理資料
    HomeVisitModel homeVisitModel;

    @Autowired
    // 把API傳來的資料轉換成Java物件，或是把Java物件傳回API
    ApiModel apiModel;

    @Autowired
    // 處理下拉選單的資料(共用資料)
    CommonModel commonModel;

    @Autowired
    // 處理報表相關的資料
    ReportModel reportModel;

    @Autowired
    JwtTokenProvider jwtTokenProvider;

    @Autowired
    CreateUserModel createUserModel;

    /*
     * jsonobject
     *
     * @ResponseBody
     *
     * @RequestMapping(value = "/servlet/incd/getPatientDataTEST", method =
     * RequestMethod.POST)
     * public Map<String,Object> getPatientData(@RequestBody Map<String,Object>
     * dataTest) {
     * Map dataMap = new HashMap();
     * System.out.println("@@@@@@@@@dataTest:"+dataTest.get("name"));
     * return dataMap;
     * }
     */
    /*
     * jsonarray
     *
     * @ResponseBody
     *
     * @RequestMapping(value = "/servlet/incd/getPatientDataTESTList", method =
     * RequestMethod.POST)
     * public Map getPatientDataTESTList(@RequestBody List<Map> list) throws
     * Exception{
     * Map dataMap = new HashMap();
     * try{
     * for(Map user:list){
     * System.out.println("username:"+user.get("name"));
     * }
     * System.out.println("XXXXdataTest:"+list.size());
     * }catch(Exception e){
     * System.out.println("@@@@@@e:"+e.toString());
     * }
     * return dataMap;
     * }
     */

    // 當使用 POST 方法且網址為 /servlet/api/login 時，執行這個方法
    @ResponseBody
    @RequestMapping(value = "/servlet/api/login", method = RequestMethod.POST)
    public Map login(@RequestBody Map userdata, HttpServletRequest request) throws Exception {
        Map dataMap = new HashMap();

        String username = null == userdata.get("username") ? "" : userdata.get("username").toString().trim();
        String password = null == userdata.get("password") ? "" : userdata.get("password").toString().trim();

        try {
            log.info("Api-login: username:" + username);

            // 🔒 密碼直接傳遞，由 LoginDaoImpl 內部調用 Argon2Utility 進行驗證
            Map dbUser = loginModel.getUserData(username, password);

            if (null != dbUser && null != dbUser.get("username")) {
                dataMap.putAll(dbUser);
                dataMap.put("status", "success");

                String token = jwtTokenProvider.issue(username, Map.of(
                        "role", String.valueOf(dbUser.getOrDefault("role_id", ""))));
                dataMap.put("token", token);

                String ipAddress = request.getRemoteAddr();
                loginModel.saveLoginLog(username, ipAddress);
            } else {
                dataMap.put("status", "fail");
                dataMap.put("message", "Invalid username or password");
            }
        } catch (Exception e) {
            log.info("Api-login error: username:" + username + " ; e:" + e.toString());
            dataMap.put("status", "error");
            dataMap.put("message", "Server internal error");
        }
        return dataMap;
    }

    /**
     * 🪪 以 Case ID（個案號碼）登入系統
     * POST /servlet/api/loginByCaseId
     * 請求格式：{ "case_id": "C2026043001", "birth": "19900101" }
     * - case_id：病人個案號碼（必填）
     * - birth：病人生日（格式 YYYYMMDD，作為身份驗證密碼）
     * 登入成功後回傳個案基本資訊與 token，前端以 caseId 角色進入系統
     */
    @ResponseBody
    @RequestMapping(value = "/servlet/api/loginByCaseId", method = RequestMethod.POST)
    public Map loginByCaseId(@RequestBody Map userdata, HttpServletRequest request) throws Exception {
        Map dataMap = new HashMap();

        String username = null == userdata.get("username") ? "" : userdata.get("username").toString().trim();
        String password = null == userdata.get("password") ? "" : userdata.get("password").toString().trim();

        try {
            log.info("Api-loginByCaseId: username:" + username);

            if (username.isEmpty() || password.isEmpty()) {
                dataMap.put("status", "fail");
                dataMap.put("message", "請輸入帳號與密碼");
                return dataMap;
            }

            // 🔒 密碼直接傳遞，由 PatientBasicDaoImpl 內部調用 Argon2Utility 進行驗證
            Map patientData = patientBasicModel.getPatientByCredentials(username, password);

            if (patientData == null || patientData.isEmpty()) {
                dataMap.put("status", "fail");
                dataMap.put("message", "帳號或密碼錯誤，請確認後重試");
                return dataMap;
            }

            // ✅ 驗證成功 — 組合回傳資訊
            String caseId = null == patientData.get("case_id") ? "" : patientData.get("case_id").toString();
            String firstName = null == patientData.get("first_name") ? "" : patientData.get("first_name").toString();
            String lastName = null == patientData.get("last_name") ? "" : patientData.get("last_name").toString();

            String token = jwtTokenProvider.issue(caseId, Map.of("role", "patient", "case_id", caseId));
            dataMap.put("status", "success");
            dataMap.put("token", token);
            dataMap.put("case_id", caseId);
            dataMap.put("username", caseId); // keep username as caseId for compatibility
            dataMap.put("first_name", firstName);
            dataMap.put("last_name", lastName);
            dataMap.put("role_id", "patient");

            log.info("Api-loginByCaseId 成功: username=" + username + ", case_id=" + caseId);

        } catch (Exception e) {
            log.info("Api-loginByCaseId error: username:" + username + " ; e:" + e.toString());
            dataMap.put("status", "error");
            dataMap.put("message", "系統內部錯誤，請稍後再試");
        }
        return dataMap;
    }

    // 註冊基本資料 (免 Token)
    @ResponseBody
    @RequestMapping(value = "/servlet/api/registerPatient", method = RequestMethod.POST)
    public List registerPatient(@RequestBody List<Map> list,
            @RequestHeader(value = "Device-Name", required = false) String deviceName) throws Exception {
        log.info("Api mod registerPatient start");
        if (list != null) {
            for (Map map : list) {
                map.put("sqlAction", "I");
            }
        }
        return savePatientData(list, deviceName);
    }

    // 存檔基本資料
    @ResponseBody
    @RequestMapping(value = "/servlet/api/savePatientData", method = RequestMethod.POST)
    public List savePatientData(@RequestBody List<Map> list,
            @RequestHeader(value = "Device-Name", required = false) String deviceName) throws Exception {
        log.info("Api mod savePatientData start - time :" + TimeUtility.createDate() + " " + TimeUtility.createTime6());
        // log.info("headers device_name:"+deviceName);
        List dataList = null;
        try {
            log.info("Api-savePatientData");
            if (list.size() > 0) {
                dataList = new ArrayList();
                Map returnMap = null;
                String sqlAction = null;
                String tablet_case_id = null;
                int index = 0;
                for (Map listMap : list) {
                    sqlAction = null == listMap.get("sqlAction") ? "" : listMap.get("sqlAction").toString();
                    tablet_case_id = null == listMap.get("receive_case_id") ? ""
                            : listMap.get("receive_case_id").toString();

                    log.info("PatientData row :" + index + " start ; tablet_case_id:" + tablet_case_id);

                    if ("I".equals(sqlAction)) {
                        String rec_first_name = null == listMap.get("first_name") ? ""
                                : listMap.get("first_name").toString();
                        String rec_last_name = null == listMap.get("last_name") ? ""
                                : listMap.get("last_name").toString();
                        String rec_sex = null == listMap.get("sex") ? "" : listMap.get("sex").toString();
                        String rec_birth = null == listMap.get("birth") ? "" : listMap.get("birth").toString();
                        String query_case_id = patientBasicModel.queryCaseId(rec_first_name, rec_last_name, rec_sex,
                                rec_birth);
                        if (!"".equals(query_case_id)) {
                            sqlAction = "U";
                            listMap.put("case_id", query_case_id);
                        }
                    }

                    PatientBasicForm patientBasicForm = apiModel.transFormPatientBasicData(listMap, sqlAction);

                    returnMap = patientBasicModel.renewReport(patientBasicForm, sqlAction,
                            patientBasicForm.getMODIFY_USERNAME(), patientBasicForm.getCASE_ID(), tablet_case_id);
                    dataList.add(returnMap);
                    index++;
                    log.info("PatientData row :" + index + " end *****************************************");
                }
            }

        } catch (Exception e) {
            dataList = new ArrayList();
            Map returnMap = new HashMap();
            returnMap.put("EXCEPTION", e.toString());
            dataList.add(returnMap);

            log.info("Api-savePatientData:" + e.toString());
        }
        log.info("Api mod savePatientData end - time :" + TimeUtility.createDate() + " " + TimeUtility.createTime6());
        return dataList;
    }

    // 存檔健康篩檢資料
    @ResponseBody
    @RequestMapping(value = "/servlet/api/saveHealthScreeningData", method = RequestMethod.POST)
    public List saveHealthScreeningData(@RequestBody List<Map> list,
            @RequestHeader(value = "Device-Name", required = false) String deviceName) throws Exception {
        log.info("Api mod saveHealthScreeningData deviceName:" + deviceName + " start - time :"
                + TimeUtility.createDate() + " " + TimeUtility.createTime6());
        List dataList = null;
        try {
            if (list.size() > 0) {
                dataList = new ArrayList();
                Map returnMap = null;
                String sqlAction = null;
                String case_id = null;
                String report_no = null;
                String tablet_case_id = null;
                String tablet_report_no = null;

                int index = 0;
                for (Map listMap : list) {

                    sqlAction = null == listMap.get("sqlAction") ? "" : listMap.get("sqlAction").toString();
                    case_id = null == listMap.get("case_id") ? "" : listMap.get("case_id").toString();
                    report_no = null == listMap.get("report_no") ? "" : listMap.get("report_no").toString();
                    tablet_case_id = null == listMap.get("receive_case_id") ? ""
                            : listMap.get("receive_case_id").toString();
                    tablet_report_no = null == listMap.get("receive_report_no") ? ""
                            : listMap.get("receive_report_no").toString();

                    log.info("HealthScreeningData row :" + index + " start ; tablet_case_id:" + tablet_case_id
                            + " ,tablet_report_no:" + tablet_report_no);

                    if ("U".equals(sqlAction) && report_no.length() == 0) {
                        log.info("HealthScreeningData deviceName:" + deviceName + "; Web set reportno: " + report_no
                                + " , sqlAction=" + sqlAction);
                        Map resultMap = new HashMap();
                        resultMap.put("ISOK", false);
                        resultMap.put("CASE_ID", case_id);
                        resultMap.put("REPORT_NO", report_no);
                        if (null != tablet_case_id && !"".equals(tablet_case_id)) {
                            resultMap.put("RECEIVE_CASE_ID", tablet_case_id);
                            resultMap.put("RECEIVE_REPORT_NO", tablet_report_no);
                        }
                        dataList.add(resultMap);

                    } else {

                        HealthScreeningForm healthScreeningForm = apiModel.transFormHealthScreeningData(listMap,
                                deviceName, sqlAction);
                        returnMap = healthScreeningModel.renewReport(healthScreeningForm, sqlAction,
                                healthScreeningForm.getMODIFY_USERNAME(), healthScreeningForm.getREPORT_NO(),
                                tablet_case_id, tablet_report_no);
                        dataList.add(returnMap);
                    }

                    log.info("HealthScreeningData row :" + index + " end *****************************************");
                }
            }

        } catch (Exception e) {
            dataList = new ArrayList();
            Map returnMap = new HashMap();
            returnMap.put("EXCEPTION", e.toString());
            dataList.add(returnMap);

            log.info("Api-saveHealthScreeningData deviceName:" + deviceName + ":" + e.toString());
        }
        log.info("Api mod saveHealthScreeningData deviceName:" + deviceName + " end - time :" + TimeUtility.createDate()
                + " " + TimeUtility.createTime6());
        return dataList;
    }

    // 取得多人基本資料
    @ResponseBody
    @RequestMapping(value = "/servlet/api/getAllPatientData", method = RequestMethod.POST)
    public List getAllPatientData(@RequestBody List<Map> list) throws Exception {
        List dataList = null;
        try {
            // System.out.println("@@@@dataList:"+list.size());
            if (list.size() > 0) {
                dataList = new ArrayList();
                // String patient_id = null;
                String case_id = null;
                for (Map listMap : list) {
                    // patient_id = null == listMap.get("patient_id") ? "" :
                    // listMap.get("patient_id").toString();
                    case_id = null == listMap.get("case_id") ? "" : listMap.get("case_id").toString();
                    // Map ptMap = patientBasicModel.pidGetPatientData(patient_id);
                    Map ptMap = patientBasicModel.getPatientData(case_id);
                    if (ptMap != null && !ptMap.isEmpty()) {
                        dataList.add(ptMap);
                    }
                }
            }

        } catch (Exception e) {
            log.info("Api-getAllPatientData:" + e.toString());
        }
        return dataList;
    }

    // 🚀 取得病患列表（提供給 SPA 前端，支援多條件查詢）
    @ResponseBody
    @RequestMapping(value = "/servlet/api/doQueryPatient", method = RequestMethod.POST)
    public List doQueryPatient(@RequestBody Map<String, String> searchParams) throws Exception {
        List dataList = null;
        try {
            log.info("Api-doQueryPatient 收到查詢請求: {}", searchParams);
            String s_registered_date = null == searchParams.get("S_REGISTERED_DATE") ? ""
                    : searchParams.get("S_REGISTERED_DATE").toString().replaceAll("-", "");
            String s_case_id = null == searchParams.get("S_CASE_ID") ? ""
                    : searchParams.get("S_CASE_ID").toString().trim();
            String s_nic = null == searchParams.get("S_NIC") ? "" : searchParams.get("S_NIC").toString().trim();
            String s_pid = null == searchParams.get("S_PID") ? "" : searchParams.get("S_PID").toString().trim();
            String s_first_name = null == searchParams.get("S_FIRST_NAME") ? ""
                    : searchParams.get("S_FIRST_NAME").toString().trim();
            String s_last_name = null == searchParams.get("S_LAST_NAME") ? ""
                    : searchParams.get("S_LAST_NAME").toString().trim();
            String s_birth = null == searchParams.get("S_BIRTH") ? "" : searchParams.get("S_BIRTH").toString().trim();
            String s_city = null == searchParams.get("S_CITY") ? "" : searchParams.get("S_CITY").toString().trim();
            String s_district = null == searchParams.get("S_DISTRICT") ? ""
                    : searchParams.get("S_DISTRICT").toString().trim();

            if (s_case_id.toUpperCase().startsWith("P")) {
                s_pid = s_case_id;
                s_case_id = "";
            }

            dataList = patientBasicModel.getPatientListData(s_registered_date, s_case_id, s_nic, s_pid, s_first_name,
                    s_last_name, s_birth, s_city, s_district);
            log.info("Api-doQueryPatient 查詢成功，回傳筆數: {}", dataList != null ? dataList.size() : 0);
        } catch (Exception e) {
            log.error("Api-doQueryPatient 發生錯誤: {}", e.toString());
            dataList = new ArrayList();
        }
        return dataList;
    }

    // 取得多人健康篩檢資料
    @ResponseBody
    @RequestMapping(value = "/servlet/api/getAllPatientHSData", method = RequestMethod.POST)
    public List getAllPatientHSData(@RequestBody List<Map> list) throws Exception {
        List dataList = null;

        try {
            if (list.size() > 0) {
                dataList = new ArrayList();
                // String patient_id = null;
                String case_id = null;
                for (Map listMap : list) {
                    case_id = null == listMap.get("case_id") ? "" : listMap.get("case_id").toString();

                    List ptList = healthScreeningModel.getAllData(case_id, "2");
                    if (ptList.size() > 0) {
                        dataList.add(ptList);
                    }
                }
            }

        } catch (Exception e) {
            log.info("Api-getAllPatientHSData:" + e.toString());
        }
        return dataList;
    }

    // 聖露西亞系統透由pid取得個人篩檢資料
    @ResponseBody
    @RequestMapping(value = "/servlet/api/getPidHealthScreenData", method = RequestMethod.GET)
    public Map getPidHealthScreenData(@RequestParam String patient_id) throws Exception {
        Map dataMap = new HashMap<>();
        try {
            if (!"".equals(patient_id)) {
                List dataList = healthScreeningModel.pidGetAllData(patient_id);
                dataMap = healthScreeningModel.formatSLCHISHSData(dataList);
            }

        } catch (Exception e) {
            log.info("Api-getPidHealthScreenData:" + e.toString());
        }
        return dataMap;
    }

    @ResponseBody
    @RequestMapping(value = "/servlet/api/getAccountData", method = RequestMethod.POST)
    public List getAccountData() throws Exception {
        List dataList = null;
        try {
            dataList = commonModel.getAccountData();

        } catch (Exception e) {
            log.info("Api-getAccountData:" + e.toString());
        }
        return dataList;
    }

    @ResponseBody
    @RequestMapping(value = "/servlet/api/doQueryCommunity", method = RequestMethod.POST)
    public List doQueryCommunity(String district_id) throws Exception {
        List dataList = null;
        try {
            dataList = commonModel.getCommunityData(district_id);
        } catch (Exception e) {

            log.info("Api-doQueryCommunity:" + e.toString());
        }
        return dataList;
    }

    @ResponseBody
    @RequestMapping(value = "/servlet/api/doQueryFacility", method = RequestMethod.POST)
    public List doQueryFacility(String health_region) throws Exception {
        List dataList = null;
        try {
            dataList = commonModel.getFacilityData(health_region);
        } catch (Exception e) {
            log.info("Api-doQueryFacility:" + e.toString());
        }
        return dataList;
    }

    @ResponseBody
    @RequestMapping(value = "/servlet/api/doQuerySLUHISPtData", method = RequestMethod.GET)
    public String doQuerySLUHISPtData(String first_name, String middle_name, String last_name, String maiden_name,
            String gender_id, String birth_date, String driver_license_number, String passport_number)
            throws Exception {
        String getResponseBody = null;
        try {
            String slu_his_api_server_status = Toolkit.getServerStatus("10.104.20.240", 10000);

            if ("Y".equals(slu_his_api_server_status)) {
                String url = "http://10.104.20.240:8222/api/v1/patients/search?";
                /*
                 * log.info("@@@@"+first_name);
                 * log.info("@@@@"+middle_name);
                 * log.info("@@@@"+last_name);
                 * log.info("@@@@"+maiden_name);
                 * log.info("@@@@"+gender_id);
                 * log.info("@@@@"+birth_date);
                 * log.info("@@@@"+driver_license_number);
                 * log.info("@@@@"+passport_number);
                 */
                String option_data = "";
                if (!"".equals(first_name)) {
                    option_data = "first_name=" + URLEncoder.encode(first_name, StandardCharsets.UTF_8.toString());
                }

                if (!"".equals(middle_name)) {
                    option_data = (option_data.length() != 0 ? option_data + "&" : "") + "middle_name="
                            + URLEncoder.encode(middle_name, StandardCharsets.UTF_8.toString());
                }
                if (!"".equals(last_name)) {
                    option_data = (option_data.length() != 0 ? option_data + "&" : "") + "last_name="
                            + URLEncoder.encode(last_name, StandardCharsets.UTF_8.toString());
                }
                if (!"".equals(maiden_name)) {
                    option_data = (option_data.length() != 0 ? option_data + "&" : "") + "maiden_name="
                            + URLEncoder.encode(maiden_name, StandardCharsets.UTF_8.toString());
                }
                if (!"".equals(gender_id)) {
                    option_data = (option_data.length() != 0 ? option_data + "&" : "") + "gender_id="
                            + URLEncoder.encode(gender_id, StandardCharsets.UTF_8.toString());
                }
                if (!"".equals(birth_date)) {
                    option_data = (option_data.length() != 0 ? option_data + "&" : "") + "birth_date="
                            + URLEncoder.encode(birth_date, StandardCharsets.UTF_8.toString());
                }
                if (!"".equals(driver_license_number)) {
                    option_data = (option_data.length() != 0 ? option_data + "&" : "") + "driver_license_number="
                            + URLEncoder.encode(driver_license_number, StandardCharsets.UTF_8.toString());
                }
                if (!"".equals(passport_number)) {
                    option_data = (option_data.length() != 0 ? option_data + "&" : "") + "passport_number="
                            + URLEncoder.encode(passport_number, StandardCharsets.UTF_8.toString());
                }

                option_data = (option_data.length() != 0 ? option_data + "&" : "") + "limit=100&offset=0";

                url = url + option_data;
                // System.out.println("@@@@url:"+url);
                HttpClient client = HttpClient.newHttpClient();
                HttpRequest request = HttpRequest.newBuilder()
                        .uri(URI.create(url))
                        .header("Content-Type", "application/json")
                        .GET()
                        .build();

                // 發送GET請求
                HttpResponse<String> getResponse = client.send(request, BodyHandlers.ofString());

                // 解析和處理回應
                getResponseBody = getResponse.body();
                /*
                 * log.info("@@@@responseObject:"+getStatusCode);
                 * log.info("@@@@responseObject:"+getHeaders);
                 * log.info("@@@@responseObject:"+getResponseBody.toString());
                 */
                // System.out.println("@@@@getstatus:"+getStatusCode);
                // System.out.println("@@@getResponseBody:"+getResponseBody);
            } else {
                getResponseBody = "{\"detail\":\"Cannot connect to the SLUHIS API Server.\"}";
            }

        } catch (Exception e) {
            log.info("Api-doQuerySLUHISPtData:" + e.toString());
        }
        return getResponseBody;
    }

    @ResponseBody
    @RequestMapping(value = "/servlet/api/doQueryDashboardData", method = RequestMethod.POST)
    public List doQueryDashboardData(@RequestParam Map dashboard_condition, HttpServletRequest request)
            throws Exception {

        String ip = Toolkit.getIpAddr(request);
        List dataList = new ArrayList();

        String[] category = request.getParameterValues("category");

        String health_region = null == dashboard_condition.get("health_region") ? ""
                : dashboard_condition.get("health_region").toString();

        String wellness_center = null == dashboard_condition.get("wellness_center") ? ""
                : dashboard_condition.get("wellness_center").toString();

        String start_date = null == dashboard_condition.get("start_date") ? ""
                : dashboard_condition.get("start_date").toString().replaceAll("-", "");
        String end_date = null == dashboard_condition.get("end_date") ? ""
                : dashboard_condition.get("end_date").toString().replaceAll("-", "");

        String user_name = null == dashboard_condition.get("user_name") ? ""
                : dashboard_condition.get("user_name").toString();

        try {
            List criteria_dataList = reportModel.doQueryDashboardData(category, (HashMap) dashboard_condition);
            List screen_dataList = reportModel.doQueryDashboardData(null, (HashMap) dashboard_condition);

            for (int i = 0; i < criteria_dataList.size(); i++) {
                Object item = criteria_dataList.get(i);
                System.out.println("Row " + i + ": " + item);
            }
            for (int i = 0; i < screen_dataList.size(); i++) {
                Object item = screen_dataList.get(i);
                System.out.println("Row " + i + ": " + item);
            }

            if ("ALL".equals(health_region)) {
                // dataList =
                // reportModel.processAllDashboardData(start_month,end_month,criteria_dataList,screen_dataList);
                dataList = reportModel.processDashboardDataH(start_date, end_date, criteria_dataList,
                        screen_dataList);

            } else if ("ALL".equals(wellness_center)) {
                // dataList =
                // reportModel.processAllWDashboardData(start_month,end_month,criteria_dataList,screen_dataList);
                dataList = reportModel.processDashboardDataW(start_date, end_date, criteria_dataList,
                        screen_dataList);
            } else {
                // dataList = reportModel.processDashboardData(start_date, end_date,
                // criteria_dataList, screen_dataList);
                dataList = reportModel.processDashboardData(start_date, end_date, criteria_dataList,
                        screen_dataList);
            }
            String category_result = String.join(",", category);
            reportModel.saveUseLog("D", category_result, user_name, ip);
        } catch (Exception e) {
            log.info("Api-doQueryDashboardData:" + e.toString());
        }
        return dataList;
    }

    @ResponseBody
    @RequestMapping(value = "/servlet/api/doQueryAppVersion", method = RequestMethod.GET)
    public Map doQueryAppVersion() throws Exception {
        Map appVersion = new HashMap<>();
        try {
            appVersion = commonModel.getAppVersion();
        } catch (Exception e) {

            log.info("Api-doQueryAppVersion:" + e.toString());
        }
        return appVersion;
    }

    @ResponseBody
    @RequestMapping(value = "/servlet/api/saveHomeVisitData", method = RequestMethod.POST)
    public ResponseEntity<?> saveHomeVisitData(@RequestBody List<Map<String, Object>> requestBody,
            @RequestHeader(value = "Device-Name", required = false) String deviceName) throws Exception {
        log.info("Api mod saveHomeVisitData start - time : {} {}", TimeUtility.createDate(), TimeUtility.createTime6());
        List<Map<String, Object>> responseList = new ArrayList<>();

        try {

            int index = 0;
            for (Map<String, Object> reportMap : requestBody) {
                Map<String, Object> dataMap = (Map<String, Object>) reportMap.get("HOME_VISIT");
                String sqlAction = (String) dataMap.get("sqlAction");
                String report_no = (String) dataMap.getOrDefault("report_no", "");
                String receive_case_id = (String) dataMap.getOrDefault("receive_case_id", "");
                String receive_report_no = (String) dataMap.getOrDefault("receive_report_no", "");
                log.info("HomeVisitData row : {} start ; receive_case_id:{} , receive_report_no:{}", index,
                        receive_case_id, receive_report_no);

                if ("U".equals(sqlAction) && report_no.isEmpty()) {
                    sqlAction = "I";
                    String[] fields = { "sqlAction", "case_id", "report_no", "create_date", "create_time",
                            "create_username", "modify_date", "modify_time", "modify_username", "isdc", "dc_date",
                            "dc_time", "dc_username", "record_date", "record_time", "age", "feeling", "sbp", "dbp",
                            "rbs", "rbs_mmol", "fbs", "fbs_mmol", "spo2", "temperature", "pulse", "respiration",
                            "medical_condition", "medical_other_mental", "medical_other_kidney",
                            "medical_other_heart", "medical_other_copd", "medication", "medication_yes",
                            "medication_yes_freq", "exercise", "exercise_freq", "rda_food_fv", "rda_food_sd",
                            "drink", "drink_quit", "drink_social", "drink_freq", "drink_help_quit", "wound",
                            "dressing", "footcare_assessment", "footcare_education", "footcare_refer",
                            "education_medication", "education_exercise", "education_nutrition",
                            "education_demonstration", "referral", "referral_date", "remark", "receive_date",
                            "receive_time", "receive_case_id", "receive_report_no", "status", "user_district_id",
                            "user_community_id", "device_name", "receive_date", "receive_time", "receive_case_id",
                            "receive_report_no" };
                    for (String field : fields) {
                        logField("homeVisitData", dataMap, field);
                    }
                }

                HomeVisitForm homeVisitForm = apiModel.transFormHomeVisitData(dataMap, sqlAction);
                Map<String, Object> returnMap = homeVisitModel.renewReport(homeVisitForm, sqlAction,
                        homeVisitForm.getMODIFY_USERNAME(),
                        homeVisitForm.getREPORT_NO(), receive_case_id, receive_report_no);
                responseList.add(returnMap);
                if ("U".equals(sqlAction) && report_no.isEmpty()) {
                    log.info("HomeVisitData Web set reportno: {}", returnMap.get("REPORT_NO"));
                }
                log.info("HomeVisitData row : {} end", index);
                index++;

                List<Map<String, Object>> woundsList = (List<Map<String, Object>>) reportMap.get("WOUNDS");
                if (woundsList == null || woundsList.isEmpty() || woundsList.size() == 0) {
                    continue;
                }
                List<HomeVisitWound> woundList = new ArrayList<>();
                for (Map<String, Object> woundMap : woundsList) {
                    HomeVisitWound homeVisitWound = apiModel.transFormHomeVisitWound(woundMap, returnMap);
                    woundList.add(homeVisitWound);
                }
                homeVisitModel.renewWound(report_no, woundList);
            }
        } catch (Exception e) {
            log.error("Api-getAllPatientHomeVisitData: ", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Api-saveHomeVisitData failed: " + e.getMessage());
        }
        log.info("Api mod saveHomeVisitData end - time : {} {}", TimeUtility.createDate(), TimeUtility.createTime6());
        return ResponseEntity.ok(responseList);
    }

    @PostMapping(value = "/servlet/api/uploadImages", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> uploadImages(@RequestParam("images") List<MultipartFile> images) {
        String userDir = System.getProperty("user.dir");
        // List<String> allowedExt = Arrays.asList("jpg", "jpeg", "png", "gif");
        int count = 0;
        try {
            for (MultipartFile image : images) {
                if (image.isEmpty())
                    continue;

                String fileName = Objects.toString(image.getOriginalFilename(), "");
                if (fileName.isBlank())
                    continue;

                String subFolder = fileName.substring(1, 7);
                String uploadDir = userDir + File.separator + "uploads" + File.separator + subFolder;
                Files.createDirectories(Paths.get(uploadDir));

                // int i = fileName.lastIndexOf('.');
                // String ext = fileName.substring(i + 1).toLowerCase();

                // if (!allowedExt.contains(ext)) {
                // return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                // .body("File " + fileName + " has invalid format. Allowed: jpg, jpeg, png,
                // gif");
                // }
                try (InputStream fileContent = image.getInputStream()) {
                    Files.copy(fileContent, Paths.get(uploadDir, fileName), StandardCopyOption.REPLACE_EXISTING);
                    count++;
                }
            }
        } catch (Exception e) {
            log.error("Api-uploadImages:" + e.toString());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Upload failed: " + e.getMessage());
        }
        return ResponseEntity.ok("Upload Files: " + count);
    }

    @ResponseBody
    @RequestMapping(value = "/servlet/api/getAllPatientHomeVisitData", method = RequestMethod.POST)
    public ResponseEntity<?> getAllPatientHomeVisitData(@RequestBody List<Map<String, Object>> list) throws Exception {
        List<Map<String, Object>> dataList = new ArrayList<>();
        List<Map<String, Object>> woundList = new ArrayList<>();
        try {
            if (list.size() > 0) {
                for (Map<String, Object> listMap : list) {
                    String case_id = listMap.getOrDefault("case_id", "").toString();
                    List<Map<String, Object>> data = homeVisitModel.getAllData(case_id);
                    List<Map<String, Object>> wound = homeVisitModel.getWoundListByCaseID(case_id, false, 0);
                    if (data != null)
                        dataList.addAll(data);
                    if (wound != null)
                        woundList.addAll(wound);
                }
            }
        } catch (Exception e) {
            log.error("Api-getAllPatientHomeVisitData: ", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("getAllPatientHomeVisitData failed: " + e.getMessage());
        }
        return ResponseEntity.ok(Map.of("data", dataList, "wound", woundList));
    }

    @ResponseBody
    @RequestMapping(value = "/servlet/api/getCurrentUser", method = RequestMethod.POST)
    public Map getCurrentUser(@RequestBody Map params) throws Exception {
        Map result = new HashMap();
        try {
            String username = params.getOrDefault("username", "").toString();
            String role = params.getOrDefault("role", "").toString();
            if ("patient".equals(role)) {
                String caseId = username.startsWith("C") ? username.substring(1) : username;
                Map ptData = patientBasicModel.getPatientData(caseId);
                if (ptData.isEmpty()) {
                    ptData = patientBasicModel.getPatientDataByUsername(username);
                }
                result.put("first_name", ptData.getOrDefault("first_name", ""));
                result.put("last_name", ptData.getOrDefault("last_name", ""));
                result.put("sex", ptData.getOrDefault("sex", ""));
                result.put("city", ptData.getOrDefault("city", ""));
                result.put("district", ptData.getOrDefault("district", ""));
                result.put("case_id", ptData.getOrDefault("case_id", caseId));
            } else {
                Map userData = createUserModel.getUserData(username);
                result.put("first_name", userData.getOrDefault("first_name", ""));
                result.put("surname", userData.getOrDefault("surname", ""));
                result.put("role_id", userData.getOrDefault("role_id", ""));
            }
            result.put("status", "ok");
        } catch (Exception e) {
            log.info("Api-getCurrentUser:" + e.toString());
            result.put("status", "error");
            result.put("message", e.getMessage());
        }
        return result;
    }

    @ResponseBody
    @RequestMapping(value = "/servlet/api/updateProfile", method = RequestMethod.POST)
    public Map updateProfile(@RequestBody Map params,
            @RequestHeader(value = "Authorization", required = false) String authHeader) throws Exception {
        Map result = new HashMap();
        try {
            String username = params.getOrDefault("username", "").toString();
            String role = params.getOrDefault("role", "").toString();
            String password = params.getOrDefault("password", "").toString().trim();
            String nowDate = TimeUtility.createDate();
            String nowTime = TimeUtility.createTime6();

            // 驗證請求者身分需與待修改帳號相符，避免越權存取他人資料 (BOLA/IDOR)
            // 病患登入後前端儲存的 username 帶 "C" 前綴，但 JWT subject 為不含前綴的 case_id，比對前需正規化
            String tokenSubject = resolveTokenSubject(authHeader);
            String expectedSubject = "patient".equals(role) && username.startsWith("C")
                    ? username.substring(1)
                    : username;
            if (tokenSubject == null || !tokenSubject.equals(expectedSubject)) {
                result.put("ISOK", false);
                result.put("message", "Unauthorized");
                return result;
            }

            // 密碼強度驗證，規則需與前端一致
            if (!password.isEmpty() && !isStrongPassword(password)) {
                result.put("ISOK", false);
                result.put("message",
                        "Password must be at least 8 characters and contain both letters and numbers");
                return result;
            }

            if ("patient".equals(role)) {
                // 病患身分集中於 incdbpatientbasictbl 單表，以 username(Google 為 email)解析；
                // 相容舊「C+case_id」慣例帳號則以去前綴的 case_id 後援查詢。
                Map existing = patientBasicModel.getPatientDataByUsername(username);
                if (existing == null || existing.isEmpty()) {
                    String stripped = username.startsWith("C") ? username.substring(1) : username;
                    existing = patientBasicModel.getPatientData(stripped);
                }
                if (existing == null || existing.isEmpty()) {
                    result.put("ISOK", false);
                    result.put("message", "Patient record not found");
                    return result;
                }
                String caseId = existing.get("case_id").toString();
                Map dataMap = new HashMap(existing);
                for (String k : new String[] { "create_date", "modify_date", "dc_date", "receive_date",
                        "last_record_date", "receive_modify_date", "birth" }) {
                    Object v = dataMap.get(k);
                    if (v != null)
                        dataMap.put(k, v.toString().replace("-", ""));
                }
                for (String k : new String[] { "create_time", "modify_time", "dc_time",
                        "receive_time", "receive_modify_time" }) {
                    Object v = dataMap.get(k);
                    if (v != null) {
                        String s = v.toString().replace(":", "");
                        dataMap.put(k, s.length() >= 6 ? s.substring(0, 6) : s);
                    }
                }
                String newFirstName = params.getOrDefault("first_name", "").toString();
                String newLastName = params.getOrDefault("last_name", "").toString();
                if (!newFirstName.isEmpty())
                    dataMap.put("first_name", newFirstName);
                if (!newLastName.isEmpty())
                    dataMap.put("last_name", newLastName);
                dataMap.put("city", params.getOrDefault("city", ""));
                dataMap.put("district", params.getOrDefault("district", ""));
                dataMap.put("case_id", caseId);
                dataMap.put("modify_username", caseId.substring(0, Math.min(caseId.length(), 10)));
                dataMap.put("modify_date", nowDate);
                dataMap.put("modify_time", nowTime);
                PatientBasicForm form = apiModel.transFormPatientBasicData(dataMap, "U");
                if (!newFirstName.isEmpty())
                    form.setFIRST_NAME(newFirstName);
                if (!newLastName.isEmpty())
                    form.setLAST_NAME(newLastName);
                // 單表：username/password 都在病患表。顯式保留現有 username，僅在有提供時更新密碼，
                // 避免單表 UPDATE 因 form 欄位為空而把登入帳號/密碼清空。
                form.setUSERNAME(existing.get("username") == null ? null : existing.get("username").toString());
                if (!password.isEmpty()) {
                    form.setPASSWORD(Argon2Utility.hash(password));
                } else {
                    form.setPASSWORD(existing.get("password") == null ? null : existing.get("password").toString());
                }
                result = patientBasicModel.renewReport(form, "U", caseId, caseId, caseId);
            } else {
                Map userData = createUserModel.getUserData(username);
                if (userData.isEmpty()) {
                    result.put("ISOK", false);
                    result.put("message", "User not found");
                    return result;
                }
                String newFirstName = params.getOrDefault("first_name", "").toString();
                String newSurname = params.getOrDefault("surname", "").toString();
                CreateUserForm form = new CreateUserForm();
                form.setUSERNAME(username);
                form.setFIRST_NAME(
                        !newFirstName.isEmpty() ? newFirstName : userData.getOrDefault("first_name", "").toString());
                form.setMIDDLE_NAME(userData.getOrDefault("middle_name", "").toString());
                form.setSURNAME(!newSurname.isEmpty() ? newSurname : userData.getOrDefault("surname", "").toString());
                form.setJOB_ID(userData.getOrDefault("job_id", "").toString());
                form.setFACILITY_ID(userData.getOrDefault("facility_id", "").toString());
                form.setINACTIVATE(userData.getOrDefault("inactivate", "N").toString());
                form.setROLE(userData.getOrDefault("role_id", "").toString());
                form.setMODIFY_DATE(nowDate);
                form.setMODIFY_TIME(nowTime);
                form.setMODIFY_USERNAME(username.substring(0, Math.min(username.length(), 10)));
                String changePwd = "";
                if (!password.isEmpty()) {
                    form.setPASSWORD(Argon2Utility.hash(password));
                    changePwd = "1";
                }
                result = createUserModel.renewReport(form, "U", changePwd);
            }
        } catch (Exception e) {
            log.info("Api-updateProfile:" + e.toString());
            result.put("ISOK", false);
            result.put("message", e.getMessage());
        }
        return result;
    }

    // 從 Authorization header 解析 JWT 並取出 subject，無效或缺失回傳 null
    private String resolveTokenSubject(String authHeader) {
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return null;
        }
        try {
            return jwtTokenProvider.validate(authHeader.substring(7)).getSubject();
        } catch (Exception e) {
            return null;
        }
    }

    // 密碼強度規則：至少 8 碼，且須同時包含英文字母與數字
    private boolean isStrongPassword(String password) {
        return password.length() >= 8
                && password.matches(".*[A-Za-z].*")
                && password.matches(".*\\d.*");
    }

    private void logField(String tag, Map<String, Object> map, String field) {
        Object value = map.get(field);
        String str = value == null ? "" : value.toString();
        log.info(tag + "-" + field + " : " + str + "(" + str.length() + ")");
    }

}
