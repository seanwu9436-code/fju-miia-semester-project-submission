package com.slc.incd.common;

import java.net.InetAddress;
import java.net.UnknownHostException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import jakarta.servlet.http.HttpServletRequest;

public class Toolkit {

    private static final Logger log = LoggerFactory.getLogger("apilog");

    /**
    * To append zeros to the end of the String str.
    * @param str The string that will be extended to the "new length" by filling "0" (zero).
    * @param length the "new length"
    * @return The string with the "new length" filled by "0" (zero).
    * @since V1.02
    */
    public static String appendZero(String str, int length) {
        int n = length - str.length();
        String ans = "";
        if (n > 0)
            for (int i = 0; i < n; i++)
                ans += "0";
        return (ans + str);
    }

    public static String getIpAddr(HttpServletRequest request) {
        String ipAddress = null;
        try {
            ipAddress = request.getHeader("x-forwarded-for");
            if (ipAddress == null || ipAddress.length() == 0 || "unknown".equalsIgnoreCase(ipAddress)) {
                ipAddress = request.getHeader("Proxy-Client-IP");
            }
            if (ipAddress == null || ipAddress.length() == 0 || "unknown".equalsIgnoreCase(ipAddress)) {
                ipAddress = request.getHeader("WL-Proxy-Client-IP");
            }
            if (ipAddress == null || ipAddress.length() == 0 || "unknown".equalsIgnoreCase(ipAddress)) {
                ipAddress = request.getRemoteAddr();
                if (ipAddress.equals("127.0.0.1")) {
                    // 根據網路卡取本機配置的IP
                    InetAddress inet = null;
                    try {
                        inet = InetAddress.getLocalHost();
                    } catch (UnknownHostException e) {
                        e.printStackTrace();
                    }
                    ipAddress = inet.getHostAddress();
                }
            }
            //System.out.println("@@ipAddress:"+ipAddress);
            // 對於通過多個代理的情況，第一個IP為客戶端真實IP,多個IP按照','分割
            if (ipAddress != null && ipAddress.length() > 15) { // "***.***.***.***".length()
                // = 15
                if (ipAddress.indexOf(",") > 0) {
                    ipAddress = ipAddress.substring(0, ipAddress.indexOf(","));
                }
            }
        } catch (Exception e) {
            ipAddress = "";
            log.info("Toolkit-getIpAddr:"+e.toString());
        }

        return ipAddress;
    }

    public static String getServerStatus(String server_Address,int set_timeout){
        String server_status = null;
        try {
            InetAddress inet = InetAddress.getByName(server_Address);
            if (inet.isReachable(set_timeout)) {
                server_status = "Y";
            } else {
                server_status = "N";
                log.info("Toolkit-getServerStatus: Cannot connect to the server. server_Address:"+server_Address+" ; set_timeout:"+set_timeout+ " ; ");
            }
        } catch (Exception e) {
            server_status = "N";
            log.info("Toolkit-getServerStatus:"+e.toString());
        }
        return server_status;
    }
    /**
     * 身分證字號驗證邏輯
     * @param id 身分證字號
     * @return 格式與邏輯是否正確
     */
    public static boolean isValidTaiwanId(String id) {
        if (id == null || id.length() != 10) {
            return false;
        }

        // 將輸入轉為大寫，方便比對
        id = id.toUpperCase();

        // 格式驗證：第一碼為英文字母，第二碼為 1, 2, 8, 9，後八碼為數字
        if (!id.matches("^[A-Z][1289]\\d{8}$")) {
            return false;
        }

        // 建立字母轉換對照表 (A~Z 對應 10~35)
        // 注意特例：I=34, O=35, W=32, X=30, Y=31, Z=33
        int[] letterMapping = {
            10, 11, 12, 13, 14, 15, 16, 17, 34, 18, 19, 20, 21,
            22, 35, 23, 24, 25, 26, 27, 28, 29, 32, 30, 31, 33
        };

        // 取得第一碼對應的數值
        char firstChar = id.charAt(0);
        int firstCharNum = letterMapping[firstChar - 'A'];

        // 取得第一碼的十位數與個位數
        int x1 = firstCharNum / 10;
        int x2 = firstCharNum % 10;

        // 計算加權總和
        int sum = x1 * 1 + x2 * 9;

        // 權重陣列 (對應第 2 碼到第 9 碼)
        int[] weights = {8, 7, 6, 5, 4, 3, 2, 1};
        for (int i = 1; i <= 8; i++) {
            sum += (id.charAt(i) - '0') * weights[i - 1];
        }

        // 加上最後一碼檢查碼
        sum += (id.charAt(9) - '0') * 1;

        // 若總和能被 10 整除，則為有效身分證
        return (sum % 10 == 0);
    }

}
