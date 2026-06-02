package com.slc.incd.controller.login;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;

import com.slc.incd.model.common.CommonModel;
// import com.slc.incd.model.login.LoginModel;
import com.slc.incd.model.patientBasic.PatientPidModel;


@Controller
public class LoginController {

    @Autowired
    CommonModel commonModel;

    @Autowired
    PatientPidModel patientPidModel;

    @RequestMapping("/")

    public String index(Map<String, Object> model) {
        List functionList = commonModel.getUserUseFunction("cgh");
        model.put("functionList", functionList);
        return "menu/FunctionMenu";

    }
    //登入的專用入口(例如:直接輸入網址login後，會先跳轉到這個indexLogin方法)
    @RequestMapping("/login")
    public String indexLogin() {
        return "redirect:/";
    }
}

// private static final Logger log = LoggerFactory.getLogger("loginlog");

    // @Autowired
    // LoginModel loginModel;
    // public String index(Map<String, Object> model) {
    //     List districList = commonModel.getDistricData();
    //     List communityList = commonModel.getCommunityData("");

    //     model.put("districList", districList);
    //     model.put("communityList", communityList);
    //     return "login/Login";
    // }

    // @RequestMapping("/login")
    // public String indexLogin(Map<String, Object> model) {
    //     List districList = commonModel.getDistricData();
    //     List communityList = commonModel.getCommunityData("");

    //     model.put("districList", districList);
    //     model.put("communityList", communityList);
    //     return "login/Login";
    // }

    // // Sign in
    // @RequestMapping(value = "/servlet/Login/login", method = RequestMethod.POST)
    // public String login(String username, String password, String district_id, String community_id, HttpSession session,
    //         Map<String, Object> model, HttpServletRequest request) {
    //     String loginType = null;

    //     Map dataMap = loginModel.getUserData(username.trim(), AES.myEncryptSHA1(password.trim()));

    //     if (null != dataMap.get("USERNAME")) {
    //         log.info("登入成功:acc-" + username);
    //         // 存放session資料
    //         session.setAttribute(WebSecurityConfig.SESSION_KEY,
    //                 TimeUtility.createDate() + TimeUtility.createTime6() + dataMap.get("USERNAME"));
    //         session.setAttribute("USERNAME", username.trim());// 使用者帳號
    //         session.setAttribute("FIRST_NAME", dataMap.get("FIRST_NAME"));// 使用者中文名稱

    //         session.setAttribute("DISTRICT_ID", district_id);//
    //         session.setAttribute("COMMUNITY_ID", community_id);
    //         session.setAttribute("JOB_ID", dataMap.get("job_id"));
    //         session.setAttribute("ROLE_ID", dataMap.get("role_id"));

    //         loginModel.saveLoginLog(username.trim(), getIpAddr(request));
    //         List functionList = commonModel.getUserUseFunction(username.trim());
    //         List noPidData = patientPidModel.getPatientNoPidData(username);

    //         model.put("functionList", functionList);
    //         model.put("noPidNumber", Integer.toString(noPidData.size()));
    //         loginType = "menu/FunctionMenu";

    //     } else {
    //         List districList = commonModel.getDistricData();
    //         List communityList = commonModel.getCommunityData("");
    //         model.put("districList", districList);
    //         model.put("communityList", communityList);
    //         model.put("Message", "Unauthorized use");
    //         loginType = "login/Login";


    //     }

    //     return loginType;
    // }

    // public static String getIpAddr(HttpServletRequest request) {
    //     String ipAddress = null;
    //     try {
    //         ipAddress = request.getHeader("x-forwarded-for");
    //         if (ipAddress == null || ipAddress.length() == 0 || "unknown".equalsIgnoreCase(ipAddress)) {
    //             ipAddress = request.getHeader("Proxy-Client-IP");
    //         }
    //         if (ipAddress == null || ipAddress.length() == 0 || "unknown".equalsIgnoreCase(ipAddress)) {
    //             ipAddress = request.getHeader("WL-Proxy-Client-IP");
    //         }
    //         if (ipAddress == null || ipAddress.length() == 0 || "unknown".equalsIgnoreCase(ipAddress)) {
    //             ipAddress = request.getRemoteAddr();
    //             if (ipAddress.equals("127.0.0.1")) {
    //                 // 根據網路卡取本機配置的IP
    //                 InetAddress inet = null;
    //                 try {
    //                     inet = InetAddress.getLocalHost();
    //                 } catch (UnknownHostException e) {
    //                     e.printStackTrace();
    //                 }
    //                 ipAddress = inet.getHostAddress();
    //             }
    //         }

    //         // 對於通過多個代理的情況，第一個IP為客戶端真實IP,多個IP按照','分割
    //         if (ipAddress != null && ipAddress.length() > 15) { // "***.***.***.***".length()
    //             // = 15
    //             if (ipAddress.indexOf(",") > 0) {
    //                 ipAddress = ipAddress.substring(0, ipAddress.indexOf(","));
    //             }
    //         }
    //     } catch (Exception e) {
    //         ipAddress = "";
    //     }

    //     return ipAddress;
    // }

    // // Sign out
    // @RequestMapping(value = "/servlet/Login/logout", method = { RequestMethod.POST, RequestMethod.GET })
    // public String logout(Map<String, Object> model, HttpSession session) {
    //     // 移除session
    //     session.removeAttribute(WebSecurityConfig.SESSION_KEY);
    //     session.removeAttribute("USERNO");
    //     session.removeAttribute("USERCNAME");

    //     List districList = commonModel.getDistricData();
    //     List communityList = commonModel.getCommunityData("");
    //     model.put("districList", districList);
    //     model.put("communityList", communityList);

    //     return "login/Login";
    // }
