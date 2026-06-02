package com.slc.incd.controller.api;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.stereotype.Controller;

import java.util.Map;

import com.slc.incd.common.Argon2Utility;
import com.slc.incd.common.TimeUtility;
import com.slc.incd.entity.sys.CreateUserForm;
import com.slc.incd.model.sys.CreateUserModel;
import com.slc.incd.service.UserRegisterService;

/**
 * Controller handling ordinary user registration.
 * This endpoint does not require authentication token and is intended for general users.
 * Medical staff accounts must be created by system administrators via other mechanisms.
 */
@Controller
public class RegisterController {

    @Autowired
    private UserRegisterService userRegisterService;

    @Autowired
    private CreateUserModel createUserModel;

    /**
     * Register a new ordinary user.
     * The backend generates a unique caseId and stores user data in the primary and secondary databases.
     * The created user can then log in using the generated caseId as the username.
     *
     * @param userMap JSON payload containing user fields such as first_name, last_name, sex, birth, password, etc.
     * @return Map containing registration result and generated case_id.
     */
    @ResponseBody
    @RequestMapping(value = "/servlet/api/registerUser", method = RequestMethod.POST)
    public Map registerUser(@RequestBody Map userMap) throws Exception {
        // 產生 caseId 並寫入主/次資料庫
        String caseId = userRegisterService.registerUser(userMap);

        // 建立登入帳號資料 (username 使用 caseId)
        CreateUserForm createUserForm = new CreateUserForm();
        createUserForm.setUSERNAME(caseId);
        // 密碼加密 (使用 Argon2)
        String rawPwd = (String) userMap.getOrDefault("password", "");
        createUserForm.setPASSWORD(Argon2Utility.hash(rawPwd));
        createUserForm.setFIRST_NAME((String) userMap.getOrDefault("first_name", ""));
        createUserForm.setMIDDLE_NAME((String) userMap.getOrDefault("middle_name", ""));
        createUserForm.setSURNAME((String) userMap.getOrDefault("last_name", ""));
        // 角色設定為一般使用者
        createUserForm.setROLE("ROLE_USER");
        // 其他必要欄位預設空值
        createUserForm.setJOB_ID("");
        createUserForm.setFACILITY_ID("");
        // 建立時間與使用者
        String nowDate = TimeUtility.createDate();
        String nowTime = TimeUtility.createTime6();
        createUserForm.setCREATE_DATE(nowDate);
        createUserForm.setCREATE_TIME(nowTime);
        createUserForm.setCREATE_USERNAME("system");
        createUserForm.setMODIFY_DATE(nowDate);
        createUserForm.setMODIFY_TIME(nowTime);
        createUserForm.setMODIFY_USERNAME(caseId);
        createUserForm.setINACTIVATE("N");

        // Insert into user table (I 表示 Insert)
        Map result = createUserModel.renewReport(createUserForm, "I", "");
        result.put("case_id", caseId);
        return result;
    }
}
