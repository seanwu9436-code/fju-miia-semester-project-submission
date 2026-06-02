package com.slc.incd.service;

import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.slc.incd.entity.patientBasic.PatientBasicForm;
import com.slc.incd.model.patientBasic.PatientBasicModel;

/**
 * 服務負責註冊普通使用者，將資料寫入主資料庫與次要資料庫。
 */
@Service
public class UserRegisterService {

    @Autowired
    private PatientBasicModel patientBasicModel; // 主資料庫操作

    /**
     * 註冊使用者。
     *
     * @param userMap 前端傳來的使用者資料
     * @return 產生的 case_id
     */
    @Transactional
    public String registerUser(Map<String, Object> userMap) {
        // 產生 case_id，使用現有的序列取得方式
        String caseId = patientBasicModel.getCaseSerial();

        java.time.LocalDate nowDate = java.time.LocalDate.now();
        java.time.LocalTime nowTime = java.time.LocalTime.now();

        // 建構 PatientBasicForm，寫入主資料庫
        PatientBasicForm form = new PatientBasicForm();
        form.setCASE_ID(caseId);
        form.setFIRST_NAME((String) userMap.getOrDefault("first_name", ""));
        form.setLAST_NAME((String) userMap.getOrDefault("last_name", ""));
        form.setSEX((String) userMap.getOrDefault("sex", ""));
        form.setBIRTH((String) userMap.getOrDefault("birth", ""));
        // 病患登入帳號(單表整合)：Google 使用者以 email 作為 username
        form.setUSERNAME((String) userMap.getOrDefault("username", null));

        // 補齊必填之 Metadata 欄位
        form.setCREATE_DATE(nowDate);
        form.setCREATE_TIME(nowTime);
        form.setCREATE_USERNAME("system");
        form.setMODIFY_DATE(nowDate);
        form.setMODIFY_TIME(nowTime);
        form.setMODIFY_USERNAME("system");
        form.setISDC(false);
        form.setRECEIVE_DATE(nowDate);
        form.setRECEIVE_TIME(nowTime);
        form.setRECEIVE_MODIFY_DATE(nowDate);
        form.setRECEIVE_MODIFY_TIME(nowTime);
        form.setRECEIVE_CASE_ID(caseId);

        // 寫入主資料庫
        // sqlAction 為 I（Insert），使用者建立者暫設為 system，modifyUsername 同 caseId
        // fail-fast：病患 insert 失敗即拋例外，讓 @Transactional 乾淨 rollback，不留孤兒帳號或靜默漂移
        Map<String, Object> renewResult = patientBasicModel.renewReport(form, "I", "system", caseId, null);
        if (!Boolean.TRUE.equals(renewResult.get("ISOK"))) {
            throw new IllegalStateException("Patient record creation failed for case_id=" + caseId
                    + ", reason=" + renewResult.get("EXCEPTION"));
        }

        return caseId;
    }
}
