package com.slc.incd.common;

import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.Locale;
import java.util.StringTokenizer;

public class TimeUtility {


    /**
     * 計算年齡的常數選項
     */
    public static final int AGE_YEAR = 1;
    /**
     * 計算月齡的常數選項
     */
    public static final int AGE_MONTH = 2;
    /**
     * 計算日齡的常數選項
     */
    public static final int AGE_DAY = 3;

    /**
     * RUL 6 檢查兩日期之天數
     *
     * 將傳入字串型態變數sInput1,sInput2
     * 將字串型態變數轉換為日期型態變數,算出自1970-JAN-01到目前秒數L1,L2
     * 比較兩個日期相差天數,回傳值以int型態傳出
     *
     * @since V1.07
     */
    public static int compare2Date(String sInput1, String sInput2) {
        int iCount = 0;
        Calendar pcDate = changeStringToDate(sInput1);
        int nYear1 = pcDate.get(Calendar.YEAR);
        int nDay1 = pcDate.get(Calendar.DAY_OF_YEAR);
        pcDate = changeStringToDate(sInput2);
        int nYear2 = pcDate.get(Calendar.YEAR);
        int nDay2 = pcDate.get(Calendar.DAY_OF_YEAR);

        if (sInput1.compareTo(sInput2) > 0) {
            for (int i = (nYear1 - 1); nYear2 <= i; i--) {
                pcDate.set(i, 11, 31);
                iCount = iCount + pcDate.get(Calendar.DAY_OF_YEAR);
            }
            iCount = iCount + nDay1 - nDay2;
        } else if (sInput1.compareTo(sInput2) < 0) {
            for (int i = (nYear2 - 1); nYear1 <= i; i--) {
                pcDate.set(i, 11, 31);
                iCount = iCount + pcDate.get(Calendar.DAY_OF_YEAR);
            }
            iCount = iCount + nDay2 - nDay1;
        }
        return iCount;
    }

    /**
     * 年齡= 年 - 年
     * 月齡= 年月 - 年月
     * 日齡= 相差天數
     * @param birthday
     * @param indate
     * @param agetype=AGE_YEAR,年齡 / AGE_MONTH,月齡 / AGE_DAY,日齡
     * @return indate - birthday
     */
    public static int computeAgeYMD(String birthday, String indate, int ageType){
        int age = -1;
        try{
            switch (ageType) {
                case AGE_YEAR :
                    age = Integer.parseInt(indate.substring(0,4))-Integer.parseInt(birthday.substring(0,4));
                    break;
                case AGE_MONTH :
                    age = Integer.parseInt(indate.substring(0,4))  *12 + Integer.parseInt(indate.substring(4,6))
                         -Integer.parseInt(birthday.substring(0,4))*12 - Integer.parseInt(birthday.substring(4,6));
                    break;
                case AGE_DAY :
                    age = diffTwoDays(birthday, "000000", indate, "000000", "D");
                    break;
            }
        }catch(Exception e){
            age = -1;
        }
        return age;
    }

    /**
     * RUL52:計算兩個日期的時間差
     * @param YYYYMMDD1 YYYYMMDD of first day
     * @param hhmmss1   HHMMSS of first day
     * @param YYYYMMDD2 YYYYMMDD of second day
     * @param hhmmss2  HHMMSS of second day
     * @return (unit is hour)
     *     -1 --> the second date/time is earlier than the first day/time
     */
    public static int diffTwoDays(String YYYYMMDD1, String hhmmss1, String YYYYMMDD2, String hhmmss2, String unit) {
        int Y1 = Integer.parseInt(YYYYMMDD1.substring(0, 4));
        int M1 = Integer.parseInt(YYYYMMDD1.substring(4, 6)) - 1;
        int D1 = Integer.parseInt(YYYYMMDD1.substring(6));
        int h1 = Integer.parseInt(hhmmss1.substring(0, 2));
        int m1 = Integer.parseInt(hhmmss1.substring(2, 4));
        int s1 = Integer.parseInt(hhmmss1.substring(4, 6));

        int Y2 = Integer.parseInt(YYYYMMDD2.substring(0, 4));
        int M2 = Integer.parseInt(YYYYMMDD2.substring(4, 6)) - 1;
        int D2 = Integer.parseInt(YYYYMMDD2.substring(6));
        int h2 = Integer.parseInt(hhmmss2.substring(0, 2));
        int m2 = Integer.parseInt(hhmmss2.substring(2, 4));
        int s2 = Integer.parseInt(hhmmss2.substring(4, 6));

        GregorianCalendar c1 = new GregorianCalendar(Y1, M1, D1, h1, m1, s1);
        GregorianCalendar c2 = new GregorianCalendar(Y2, M2, D2, h2, m2, s2);
        //
        if (c1.getTime().getTime() > c2.getTime().getTime())
            return -1;
        // the unit of diff is 1/1000 second
        long diff = c2.getTime().getTime() - c1.getTime().getTime();

        int iUnit = 3600000;	//default unit: Hour
        if(unit.equalsIgnoreCase("S")){		//unit: Second
            iUnit = 1000;
        }else if(unit.equalsIgnoreCase("M")){	//unit: Minute
            iUnit = 60000;		//1000 * 60
        }else if(unit.equalsIgnoreCase("H")){	//unit: Hour
            iUnit = 3600000;	//1000 * 3600
        }else if(unit.equalsIgnoreCase("D")){	//unit: Day
            iUnit = 86400000;	//1000 * 86400
        }

        return (int) (diff / iUnit);

    }

    /**
     * 回傳現在西元年 sReturn=yyyy
     * @param inputData
     * @return
     */
    public static String getYear(){
        String sReturn = "";
        sReturn = new SimpleDateFormat("yyyy").format(new Date());
        return sReturn;
    }

    /**
    * 回傳現在日期,8位元的字串 sReturn=yyyymmdd (西元年)
    * @since V1.03
    */
    public static String createDate() {
        String sReturn = "";
        sReturn = new SimpleDateFormat("yyyyMMdd").format(new Date());
        return sReturn;
    }
    /**
    * 回傳現在時間,6位元的字串,時分秒 sReturn=HHmmss
    * @since V1.03
    */
    public static String createTime4() {
        String sReturn = "";
        sReturn = new SimpleDateFormat("HHmm").format(new Date());
        return sReturn;
    }
    /**
    * 回傳現在時間,6位元的字串,時分秒 sReturn=HHmmss
    * @since V1.03
    */
    public static String createTime6() {
        String sReturn = "";
        sReturn = new SimpleDateFormat("HHmmss").format(new Date());
        return sReturn;
    }

    /**
    * 回傳現在時間,9位元的字串,時分秒毫秒 sReturn=HHmmssSSS
    * @since V1.03
    */
    public static String createTime9() {
        String sReturn = "";
        sReturn = new SimpleDateFormat("HHmmssSSS").format(new Date());
        return sReturn;
    }

    /**
    * 回傳現在時間,14位元的字串,時分秒 sReturn=yyyymmdd HHmmss
    * @since V1.03
    */
    public static String createTime14() {
        String sReturn = "";
        sReturn = new SimpleDateFormat("yyyymmdd HHmmss").format(new Date());
        return sReturn;
    }

     /* @param sInput 輸入的日期，例 2004-01-01. 2004/01/01, 20040101
     * @param i 要加減的日數
     * @return yyyyMMdd，例 20040101
     *
     * @since V1.0
     */
    public static String addDay(String sInput, int i) {
        String sReturn = "";
        try {
            Calendar pcDate = changeStringToDate(sInput);
            pcDate.add(Calendar.DATE, i);
            Date dDate = pcDate.getTime();
            SimpleDateFormat df = new SimpleDateFormat("yyyyMMdd");
            sReturn = df.format(dDate);
        } catch (Exception ex) {
            ex.printStackTrace();
        }
        return sReturn;
    }



    /**
    * 回傳日期格式,依傳入4位元或7位元或8位元的字串 回傳sReturn=MM/DD 或 sReturn=YYY/MM/DD 或 sReturn=YYYY/MM/DD
    * 若傳入參數 format 為 null 或 "" 則預設為 "-"
    */
    public static String changeDateFormat(String value, String format) {
        if (format == null || format.equals("")) {
            format = "/";
        }
        String sReturn = "";
        if (value.length() == 4) {
            sReturn = value.substring(0, 2) + format + value.substring(2, 4);
        } else if (value.length() == 7) {
                sReturn = value.substring(0, 3) + format + value.substring(3, 5) + format + value.substring(5, 7);
        } else if (value.length() == 8) {
            sReturn = value.substring(0, 4) + format + value.substring(4, 6) + format + value.substring(6, 8);
        } else {
            sReturn = value;
        }
        return sReturn;
    }

    /**
    * 將字串型態變數轉換為日期型態變數,產生yyyy/mm/dd
    *
    * @since V1.0
    */
    private static Calendar changeStringToDate(String sDate) {
        Calendar pcDate = new GregorianCalendar();
        try {
            int iLength = sDate.length();
            sDate = sDate.replace('-', '/');
            if (iLength == 8) {
                sDate = sDate.substring(0, 4) + "/" + sDate.substring(4, 6) + "/" + sDate.substring(6, 8);
            }
            /*else
            {
                StringBuffer buf=new StringBuffer();
                if (sDate.indexOf("/")==0)
                {
                    buf = buf.append(sDate.substring(0,iLength-4));
                    for (int i=0;i<2;i++)
                    {
                        buf=buf.append.("/").append(sDate.substring(iLength-2,iLength));
                        iLength-=2;
                    }
                    sDate = buf.toString();
                }
                String sYear = sDate.substring(0,sDate.indexOf("/"));
                sYear>=1000? = ""+(Integer.parseInt(sYear)+1911);
                //sReturn = sReturn +sInput.substring(3,7);
            }*/
            //Date dDate = DateFormat.getDateInstance(DateFormat.DEFAULT, Locale.TAIWAN).parse(sDate);
            Date dDate = DateFormat.getDateInstance(DateFormat.SHORT, Locale.TAIWAN).parse(sDate);
            pcDate.setTime(dDate);
        } catch (ParseException ex) {
            ex.printStackTrace();
        }
        return pcDate;
    }


    /**
    * 將日期型態變數轉換為yyyy/mm/dd字串型態變數
    * @since V1.11
    */
    public static String changeDateToString(String sDate) {
        //		String sReturn = sDate.substring(0,4) +"/"+ sDate.substring(4,6) +"/"+ sDate.substring(6,8);
        String sReturn = "";
        if (sDate.length() == 6)
            sReturn = sDate.substring(0, 2) + "/" + sDate.substring(2, 4) + "/" + sDate.substring(4);
        else if (sDate.length() == 7)
            sReturn = sDate.substring(0, 3) + "/" + sDate.substring(3, 5) + "/" + sDate.substring(5);
        else if (sDate.length() == 8)
            sReturn = sDate.substring(0, 4) + "/" + sDate.substring(4, 6) + "/" + sDate.substring(6);
        return sReturn;
    }

    /**
    * 回傳時間格式,依傳入6位元或4位元的字串 回傳sReturn=HH:mm:ss 或 sReturn=HH:mm
    * 若傳入參數 format 為 null 或 "" 則預設為 ":"
    * @since V1.03
    */
    public static String changeTimeFormat(String value, String format) {
        if (format == null || format.equals("")) {
            format = ":";
        }
        String sReturn = "";
        if (value.length() == 4) {
            sReturn = value.substring(0, 2) + format + value.substring(2, 4);
        } else if (value.length() == 6) {
            sReturn = value.substring(0, 2) + format + value.substring(2, 4) + format + value.substring(4, 6);
        } else {
            sReturn = value;
        }
        return sReturn;
    }


    /**
      * 補足指定長度0
      *
     */
    public static String appendZero(String str, int length) {
        int n = length - str.length();
        String ans = "";
        if (n > 0)
            for (int i = 0; i < n; i++)
                ans += "0";
        return (ans + str);
    }

    /**
     * RUL42: 將傳入9位元或10位元的字串型態變數transDate=yyy/mm/dd,
     * 回傳一個7位元或8位元的字串 transDate=yyymmdd
     *
     * @param String, 2004/01/01 ; 2004-01-01
     * @return String, 20040101
     * 或
     * @param String, 093/01/01 ; 093-01-01
     * @return String, 0930101
     */
    public static String transformDate(String transDate) {
        String resultDate = "";
        try {
            StringTokenizer stringtokenizer1 = new StringTokenizer(transDate, "/");
            StringTokenizer stringtokenizer2 = new StringTokenizer(transDate, "-");
            if (stringtokenizer1.countTokens() == 3) {
                resultDate = (transDate.substring(0, transDate.indexOf("/"))) + transDate.substring(transDate.indexOf("/") + 1, transDate.lastIndexOf("/")) + transDate.substring(transDate.lastIndexOf("/") + 1);
            } else if (stringtokenizer2.countTokens() == 3) {
                resultDate = (transDate.substring(0, transDate.indexOf("-"))) + transDate.substring(transDate.indexOf("-") + 1, transDate.lastIndexOf("-")) + transDate.substring(transDate.lastIndexOf("-") + 1);
            } else {
                resultDate = transDate;
            }
        } catch (Exception e) {
            e.printStackTrace();
            return "-1";
        }
        return resultDate;
    }


    /**
     * RUL 7-1 計算出生到某一天的年距 例如 sBirthday=19700101,EndDate=20050101 則age=35
     * @param String : sBirthday. yyyymmdd
     * @param String : EndDate.  yyyymmdd
     * @return int age
     */
    //	private static int getAge(String sBirthday, String EndDate) {
    //		int nAge = 0;
    //		nAge = Integer.parseInt(EndDate.substring(0, 4)) - Integer.parseInt(sBirthday.substring(0, 4));
    //		return nAge;
    //	}

    public static int computeAge(String sBirthday, String EndDate) {
        int nAge = 0;
        nAge = 12 * (Integer.parseInt(EndDate.substring(0,4)) - Integer.parseInt(sBirthday.substring(0,4)))
                  + (Integer.parseInt(EndDate.substring(4,6)) - Integer.parseInt(sBirthday.substring(4,6)));
        nAge /= 12;
        if (EndDate.substring(4,6).equals(sBirthday.substring(4,6)) && Integer.parseInt(EndDate.substring(6,8)) < Integer.parseInt(sBirthday.substring(6,8))){
            nAge--;
        }
        return nAge;
    }





}
