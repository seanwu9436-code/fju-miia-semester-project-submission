package com.slc.incd.controller.report;

import java.io.OutputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import org.apache.poi.hssf.usermodel.HSSFRichTextString;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.xssf.streaming.SXSSFWorkbook;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;

import com.slc.incd.common.TimeUtility;
import com.slc.incd.common.Toolkit;
import com.slc.incd.model.report.ReportModel;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@Controller
public class ReportController {
    private static final Logger log = LoggerFactory.getLogger("reportlog");

    @Autowired
    ReportModel reportModel;

    @RequestMapping(value = "/servlet/report/report", method = { RequestMethod.POST, RequestMethod.GET })
    public String reportPage(Map<String, Object> model, HttpSession session, HttpServletRequest request) {
        List reportList = reportModel.doQueryReportBasicList();
        model.put("reportList", reportList);
        return "report/Report";
    }

    @RequestMapping(value = "/servlet/report/dashboard", method = { RequestMethod.POST, RequestMethod.GET })
    public String dashboardPage(Map<String, Object> model, HttpSession session, HttpServletRequest request) {
        List dashboardtList = reportModel.doQueryDashboardBasicList();
        model.put("dashboardtList", dashboardtList);
        return "report/Dashboard";
    }

    @RequestMapping(value = "/servlet/report/queryReportData", method = { RequestMethod.POST, RequestMethod.GET })
    public String queryReportData(Map<String, Object> model, HttpSession session, HttpServletRequest request) {

        String sys_use_username = session.getAttribute("USERNAME") == null ? ""
                : session.getAttribute("USERNAME").toString();
        String ip = Toolkit.getIpAddr(request);
        String report_class = request.getParameter("report_class") == null ? ""
                : request.getParameter("report_class").toString();
        String health_region = request.getParameter("health_region") == null ? ""
                : request.getParameter("health_region").toString();
        String wellness_center = request.getParameter("wellness_center") == null ? ""
                : request.getParameter("wellness_center").toString();
        String start_date = request.getParameter("start_date") == null ? ""
                : request.getParameter("start_date").toString().replaceAll("-", "");
        String end_date = request.getParameter("end_date") == null ? ""
                : request.getParameter("end_date").toString().replaceAll("-", "");
        String date_type = request.getParameter("date_type") == null ? ""
                : request.getParameter("date_type").toString();

        HashMap parameterMap = new HashMap();
        parameterMap.put("health_region", health_region);
        parameterMap.put("wellness_center", wellness_center);
        parameterMap.put("start_date", start_date);
        parameterMap.put("end_date", end_date);
        parameterMap.put("date_type", date_type);

        Map dataTilte = reportModel.doQueryTitle(report_class);
        List dataList = reportModel.doQuerReportList(report_class, parameterMap);
        reportModel.saveUseLog("RQ", report_class, sys_use_username, ip);

        List reportList = reportModel.doQueryReportBasicList();

        model.put("report_class", report_class);
        model.put("health_region", health_region);
        model.put("wellness_center", wellness_center);
        model.put("start_date", start_date);
        model.put("end_date", end_date);
        model.put("dataTilte", dataTilte);
        model.put("dataList", dataList);
        model.put("reportList", reportList);
        model.put("date_type", date_type);

        return "report/Report";
    }

    public Row dataExplanation(Sheet sheet0) {
        Row row0 = sheet0.createRow(0);
        Cell cell0;

        row0 = sheet0.createRow(0);
        cell0 = row0.createCell(0);
        cell0.setCellValue("Field");
        cell0 = row0.createCell(1);
        cell0.setCellValue("Question explanation");
        cell0 = row0.createCell(2);
        cell0.setCellValue("Answer explanation");

        row0 = sheet0.createRow(1);
        cell0 = row0.createCell(0);
        cell0.setCellValue("health_region_id");
        cell0 = row0.createCell(1);
        cell0.setCellValue("");
        cell0 = row0.createCell(2);
        cell0.setCellValue("");

        row0 = sheet0.createRow(2);
        cell0 = row0.createCell(0);
        cell0.setCellValue("health_region");
        cell0 = row0.createCell(1);
        cell0.setCellValue("");
        cell0 = row0.createCell(2);
        cell0.setCellValue("");

        row0 = sheet0.createRow(3);
        cell0 = row0.createCell(0);
        cell0.setCellValue("facility_id");
        cell0 = row0.createCell(1);
        cell0.setCellValue("");
        cell0 = row0.createCell(2);
        cell0.setCellValue("");

        row0 = sheet0.createRow(4);
        cell0 = row0.createCell(0);
        cell0.setCellValue("wc_name");
        cell0 = row0.createCell(1);
        cell0.setCellValue("");
        cell0 = row0.createCell(2);
        cell0.setCellValue("Wellness Center Name");

        row0 = sheet0.createRow(5);
        cell0 = row0.createCell(0);
        cell0.setCellValue("wc_code");
        cell0 = row0.createCell(1);
        cell0.setCellValue("");
        cell0 = row0.createCell(2);
        cell0.setCellValue("Wellness Center Code");

        row0 = sheet0.createRow(6);
        cell0 = row0.createCell(0);
        cell0.setCellValue("case_id");
        cell0 = row0.createCell(1);
        cell0.setCellValue("");
        cell0 = row0.createCell(2);
        cell0.setCellValue("Case Number");

        row0 = sheet0.createRow(7);
        cell0 = row0.createCell(0);
        cell0.setCellValue("report_no");
        cell0 = row0.createCell(1);
        cell0.setCellValue("");
        cell0 = row0.createCell(2);
        cell0.setCellValue("Report Number");

        row0 = sheet0.createRow(8);
        cell0 = row0.createCell(0);
        cell0.setCellValue("create_date");
        cell0 = row0.createCell(1);
        cell0.setCellValue("");
        cell0 = row0.createCell(2);
        cell0.setCellValue("Date of first data save.");

        row0 = sheet0.createRow(9);
        cell0 = row0.createCell(0);
        cell0.setCellValue("create_time");
        cell0 = row0.createCell(1);
        cell0.setCellValue("");
        cell0 = row0.createCell(2);
        cell0.setCellValue("Time of first data save.");

        row0 = sheet0.createRow(10);
        cell0 = row0.createCell(0);
        cell0.setCellValue("create_username");
        cell0 = row0.createCell(1);
        cell0.setCellValue("");
        cell0 = row0.createCell(2);
        cell0.setCellValue("User of first data save.");

        row0 = sheet0.createRow(11);
        cell0 = row0.createCell(0);
        cell0.setCellValue("modify_date");
        cell0 = row0.createCell(1);
        cell0.setCellValue("");
        cell0 = row0.createCell(2);
        cell0.setCellValue("Date of data modification (changes with each modification)");

        row0 = sheet0.createRow(12);
        cell0 = row0.createCell(0);
        cell0.setCellValue("modify_time");
        cell0 = row0.createCell(1);
        cell0.setCellValue("");
        cell0 = row0.createCell(2);
        cell0.setCellValue("Time of data modification (changes with each modification)");

        row0 = sheet0.createRow(13);
        cell0 = row0.createCell(0);
        cell0.setCellValue("modify_username");
        cell0 = row0.createCell(1);
        cell0.setCellValue("");
        cell0 = row0.createCell(2);
        cell0.setCellValue("User of data modification (changes with each modification)");

        row0 = sheet0.createRow(14);
        cell0 = row0.createCell(0);
        cell0.setCellValue("record_date");
        cell0 = row0.createCell(1);
        cell0.setCellValue("Record Date");
        cell0 = row0.createCell(2);
        cell0.setCellValue("YYYYMMDD(Year Month Day)");

        row0 = sheet0.createRow(15);
        cell0 = row0.createCell(0);
        cell0.setCellValue("record_time");
        cell0 = row0.createCell(1);
        cell0.setCellValue("Record Time");
        cell0 = row0.createCell(2);
        cell0.setCellValue("HHMM(Hour Minute)");

        row0 = sheet0.createRow(16);
        cell0 = row0.createCell(0);
        cell0.setCellValue("age");
        cell0 = row0.createCell(1);
        cell0.setCellValue("");
        cell0 = row0.createCell(2);
        cell0.setCellValue("Age at the time of health screening data save.");

        row0 = sheet0.createRow(17);
        cell0 = row0.createCell(0);
        cell0.setCellValue("pa_vi");
        cell0 = row0.createCell(1);
        cell0.setCellValue(
                "1.	How many times a week do you usually do 20 minutes or more of vigorous-intensity physical activity that makes you sweat or puff and pant? (e.g., heavy lifting, digging, jogging, aerobics, or fast bicycling)?");
        cell0 = row0.createCell(2);
        cell0.setCellValue("1:＞＝times/week;\r\n2:1-2 times/week;\r'\n3:None;");

        row0 = sheet0.createRow(18);
        cell0 = row0.createCell(0);
        cell0.setCellValue("pa_walk");
        cell0 = row0.createCell(1);
        cell0.setCellValue(
                "2.	How many times a week do you usually do 30 minutes or more walking? (e.g., walking from place to place for exercise, leisure or recreation)");
        cell0 = row0.createCell(2);
        cell0.setCellValue("1:＞＝times/week;\r\n2:1-2 times/week;\r\n3:None;");

        row0 = sheet0.createRow(19);
        cell0 = row0.createCell(0);
        cell0.setCellValue("pa_mi");
        cell0 = row0.createCell(1);
        cell0.setCellValue(
                "3.	How many times a week do you usually do 30 minutes or more of moderate-intensity physical activity that increases your heart rate or makes you breathe harder than normal? (e.g., carrying light loads, bicycling at a regular pace, or doubles tennis)");
        cell0 = row0.createCell(2);
        cell0.setCellValue("1:＞＝times/week;\r\n2:1-2 times/week;\r\n3:None;");

        row0 = sheet0.createRow(20);
        cell0 = row0.createCell(0);
        cell0.setCellValue("rda_food_fv");
        cell0 = row0.createCell(1);
        cell0.setCellValue("1.	How often per week do you eat more than 5 servings of fruit or vegetables per day?");
        cell0 = row0.createCell(2);
        cell0.setCellValue(
                "1:Every day;\r\n2:Usually(5-6 days);\r\n3:Sometimes(3-4 days);\r\n4:Seldom(1-2 days);\r\n5:Never;");

        row0 = sheet0.createRow(21);
        cell0 = row0.createCell(0);
        cell0.setCellValue("rda_food_sd");
        cell0 = row0.createCell(1);
        cell0.setCellValue("2.	How often do you consume sugary foods/drinks per week?");
        cell0 = row0.createCell(2);
        cell0.setCellValue("1:Usually(5-6 days);\r\n2:Sometimes(3-4 days);\r\n3:Seldom(1-2 days);\r\n4:Never(0);");

        row0 = sheet0.createRow(22);
        cell0 = row0.createCell(0);
        cell0.setCellValue("drink");
        cell0 = row0.createCell(1);
        cell0.setCellValue("3.	Do you consume alcohol?");
        cell0 = row0.createCell(2);
        cell0.setCellValue("0:No;\r\n1:Yes");

        row0 = sheet0.createRow(23);
        cell0 = row0.createCell(0);
        cell0.setCellValue("quit_drink");
        cell0 = row0.createCell(1);
        cell0.setCellValue("quit drinking");
        cell0 = row0.createCell(2);
        cell0.setCellValue("1:YES");

        row0 = sheet0.createRow(24);
        cell0 = row0.createCell(0);
        cell0.setCellValue("so_show_drink");
        cell0 = row0.createCell(1);
        cell0.setCellValue("Social drinking");
        cell0 = row0.createCell(2);
        cell0.setCellValue("1:YES");

        row0 = sheet0.createRow(25);
        cell0 = row0.createCell(0);
        cell0.setCellValue("frequency_drink");
        cell0 = row0.createCell(1);
        cell0.setCellValue("alcohol frequency");
        cell0 = row0.createCell(2);
        cell0.setCellValue(
                "1:Always(daily);\r\n2:Usually(at least 4 times per week);\r\n3:Sometimes(1-3 times per week);\r\n4:Rare(1-2 times per month);\r\n5:social events only;");

        row0 = sheet0.createRow(26);
        cell0 = row0.createCell(0);
        cell0.setCellValue("help_quit_drink");
        cell0 = row0.createCell(1);
        cell0.setCellValue("1.Would you like to have help to quit drinking?");
        cell0 = row0.createCell(2);
        cell0.setCellValue("0:No;\r\n1:Yes");

        row0 = sheet0.createRow(27);
        cell0 = row0.createCell(0);
        cell0.setCellValue("cage_drink");
        cell0 = row0.createCell(1);
        cell0.setCellValue("1.	Have you ever felt you Need to Cut down on your drinking?");
        cell0 = row0.createCell(2);
        cell0.setCellValue("0:No;\r\n1:Yes");

        row0 = sheet0.createRow(28);
        cell0 = row0.createCell(0);
        cell0.setCellValue("cage_annoyed_drink");
        cell0 = row0.createCell(1);
        cell0.setCellValue("2.	Have people Annoyed you by criticizing your drinking?");
        cell0 = row0.createCell(2);
        cell0.setCellValue("0:No;\r\n1:Yes");

        row0 = sheet0.createRow(29);
        cell0 = row0.createCell(0);
        cell0.setCellValue("cage_guilty_drink");
        cell0 = row0.createCell(1);
        cell0.setCellValue("3.	Have you ever felt bad or Guilty about your drinking?");
        cell0 = row0.createCell(2);
        cell0.setCellValue("0:No;\r\n1:Yes");

        row0 = sheet0.createRow(30);
        cell0 = row0.createCell(0);
        cell0.setCellValue("cage_morning_drink");
        cell0 = row0.createCell(1);
        cell0.setCellValue(
                "4.	Have you ever had a drink in the morning to steady your nerves or get rid of a hangover (Eye opener)?");
        cell0 = row0.createCell(2);
        cell0.setCellValue("0:No;\r\n1:Yes");

        row0 = sheet0.createRow(31);
        cell0 = row0.createCell(0);
        cell0.setCellValue("cage_suggest");
        cell0 = row0.createCell(1);
        cell0.setCellValue(
                "Recommendations when two items on the CAGE Questionnaire are answered YES (Referral to Mental Health Team.)");
        cell0 = row0.createCell(2);
        cell0.setCellValue("N:NO;\r\nY:Referral to Mental Health Team");

        row0 = sheet0.createRow(32);
        cell0 = row0.createCell(0);
        cell0.setCellValue("smoke");
        cell0 = row0.createCell(1);
        cell0.setCellValue("Are you a smoker?");
        cell0 = row0.createCell(2);
        cell0.setCellValue("0:No;\r\n1:Yes");

        row0 = sheet0.createRow(33);
        cell0 = row0.createCell(0);
        cell0.setCellValue("quit_smoke");
        cell0 = row0.createCell(1);
        cell0.setCellValue("quit smoking");
        cell0 = row0.createCell(2);
        cell0.setCellValue("1:YES");

        row0 = sheet0.createRow(34);
        cell0 = row0.createCell(0);
        cell0.setCellValue("cigar");
        cell0 = row0.createCell(1);
        cell0.setCellValue("What do you somke?-Cigar");
        cell0 = row0.createCell(2);
        cell0.setCellValue("1:YES");

        row0 = sheet0.createRow(35);
        cell0 = row0.createCell(0);
        cell0.setCellValue("frequency_cigar");
        cell0 = row0.createCell(1);
        cell0.setCellValue("Cigar frequency");
        cell0 = row0.createCell(2);
        cell0.setCellValue(
                "1:Always(daily);\r\n2:Usually(at least 4 times per week);\r\n3:Sometimes(1-3 times per week);\r\n4:Rare(1-2 times per month);\r\n5:social events only;");

        row0 = sheet0.createRow(38);
        cell0 = row0.createCell(0);
        cell0.setCellValue("cigarette");
        cell0 = row0.createCell(1);
        cell0.setCellValue("What do you somke?-Cigarette");
        cell0 = row0.createCell(2);
        cell0.setCellValue("1:YES");

        row0 = sheet0.createRow(39);
        cell0 = row0.createCell(0);
        cell0.setCellValue("frequency_cigarette");
        cell0 = row0.createCell(1);
        cell0.setCellValue("Cigarette frequency");
        cell0 = row0.createCell(2);
        cell0.setCellValue(
                "1:Always(daily);\r\n2:Usually(at least 4 times per week);\r\n3:Sometimes(1-3 times per week);\r\n4:Rare(1-2 times per month);\r\n5:social events only;");

        row0 = sheet0.createRow(40);
        cell0 = row0.createCell(0);
        cell0.setCellValue("mixed");
        cell0 = row0.createCell(1);
        cell0.setCellValue("What do you somke?-Mixed (Tobacco & Marijuana)");
        cell0 = row0.createCell(2);
        cell0.setCellValue("1:YES");

        row0 = sheet0.createRow(41);
        cell0 = row0.createCell(0);
        cell0.setCellValue("frequency_mixed");
        cell0 = row0.createCell(1);
        cell0.setCellValue("Mixed (Tobacco & Marijuana) frequency");
        cell0 = row0.createCell(2);
        cell0.setCellValue(
                "1:Always(daily);\r\n2:Usually(at least 4 times per week);\r\n3:Sometimes(1-3 times per week);\r\n4:Rare(1-2 times per month);\r\n5:social events only;");

        row0 = sheet0.createRow(42);
        cell0 = row0.createCell(0);
        cell0.setCellValue("vapes");
        cell0 = row0.createCell(1);
        cell0.setCellValue("What do you somke?-Vapes");
        cell0 = row0.createCell(2);
        cell0.setCellValue("1:YES");

        row0 = sheet0.createRow(43);
        cell0 = row0.createCell(0);
        cell0.setCellValue("frequency_vapes");
        cell0 = row0.createCell(1);
        cell0.setCellValue("Vapes frequency");
        cell0 = row0.createCell(2);
        cell0.setCellValue(
                "1:Always(daily);\r\n2:Usually(at least 4 times per week);\r\n3:Sometimes(1-3 times per week);\r\n4:Rare(1-2 times per month);\r\n5:social events only;");

        row0 = sheet0.createRow(44);
        cell0 = row0.createCell(0);
        cell0.setCellValue("tried_quit_smoke");
        cell0 = row0.createCell(1);
        cell0.setCellValue("1.Have you ever tried to quit smoking?");
        cell0 = row0.createCell(2);
        cell0.setCellValue("0:No;\r\n1:Yes");

        row0 = sheet0.createRow(45);
        cell0 = row0.createCell(0);
        cell0.setCellValue("help_quit_smoke");
        cell0 = row0.createCell(1);
        cell0.setCellValue("2.Would You like to have help to quit smoking?");
        cell0 = row0.createCell(2);
        cell0.setCellValue("0:No;\r\n1:Yes");

        row0 = sheet0.createRow(46);
        cell0 = row0.createCell(0);
        cell0.setCellValue("ip_do_things");
        cell0 = row0.createCell(1);
        cell0.setCellValue("1. Little interest or pressure in doing things");
        cell0 = row0.createCell(2);
        cell0.setCellValue("0:Not at all;\r\n1:Several days;\r\n2:More than half the days;\r\n3:Nearly every day;");

        row0 = sheet0.createRow(47);
        cell0 = row0.createCell(0);
        cell0.setCellValue("feeling");
        cell0 = row0.createCell(1);
        cell0.setCellValue("2. Feeling down, depressed or hopeless");
        cell0 = row0.createCell(2);
        cell0.setCellValue("0:Not at all;\r\n1:Several days;\r\n2:More than half the days;\r\n3:Nearly every day;");

        row0 = sheet0.createRow(48);
        cell0 = row0.createCell(0);
        cell0.setCellValue("phq_score");
        cell0 = row0.createCell(1);
        cell0.setCellValue("Patient Health Questionnaire- Total Score");
        cell0 = row0.createCell(2);
        cell0.setCellValue("");

        row0 = sheet0.createRow(49);
        cell0 = row0.createCell(0);
        cell0.setCellValue("height");
        cell0 = row0.createCell(1);
        cell0.setCellValue("height SI units - cm");
        cell0 = row0.createCell(2);
        cell0.setCellValue("");

        row0 = sheet0.createRow(52);
        cell0 = row0.createCell(0);
        cell0.setCellValue("weight");
        cell0 = row0.createCell(1);
        cell0.setCellValue("weight SI units - kg");
        cell0 = row0.createCell(2);
        cell0.setCellValue("");

        row0 = sheet0.createRow(54);
        cell0 = row0.createCell(0);
        cell0.setCellValue("bmi");
        cell0 = row0.createCell(1);
        cell0.setCellValue("BMI");
        cell0 = row0.createCell(2);
        cell0.setCellValue("");

        row0 = sheet0.createRow(55);
        cell0 = row0.createCell(0);
        cell0.setCellValue("waist_circum");
        cell0 = row0.createCell(1);
        cell0.setCellValue("waist circum SI units - cm");
        cell0 = row0.createCell(2);
        cell0.setCellValue("");

        row0 = sheet0.createRow(57);
        cell0 = row0.createCell(0);
        cell0.setCellValue("sbp");
        cell0 = row0.createCell(1);
        cell0.setCellValue("blood pressure - SBP mmHg");
        cell0 = row0.createCell(2);
        cell0.setCellValue("");

        row0 = sheet0.createRow(58);
        cell0 = row0.createCell(0);
        cell0.setCellValue("dbp");
        cell0 = row0.createCell(1);
        cell0.setCellValue("blood pressure - DBP mmHg");
        cell0 = row0.createCell(2);
        cell0.setCellValue("");

        row0 = sheet0.createRow(59);
        cell0 = row0.createCell(0);
        cell0.setCellValue("pulse");
        cell0 = row0.createCell(1);
        cell0.setCellValue("pulse - beats/min");
        cell0 = row0.createCell(2);
        cell0.setCellValue("");

        row0 = sheet0.createRow(60);
        cell0 = row0.createCell(0);
        cell0.setCellValue("visceral_fat");
        cell0 = row0.createCell(1);
        cell0.setCellValue("Visceral Fat -%");
        cell0 = row0.createCell(2);
        cell0.setCellValue("");

        row0 = sheet0.createRow(61);
        cell0 = row0.createCell(0);
        cell0.setCellValue("body_fat");
        cell0 = row0.createCell(1);
        cell0.setCellValue("Body Fat -%");
        cell0 = row0.createCell(2);
        cell0.setCellValue("");

        row0 = sheet0.createRow(62);
        cell0 = row0.createCell(0);
        cell0.setCellValue("rbs");
        cell0 = row0.createCell(1);
        cell0.setCellValue("RBS - mg/dL");
        cell0 = row0.createCell(2);
        cell0.setCellValue("");

        row0 = sheet0.createRow(64);
        cell0 = row0.createCell(0);
        cell0.setCellValue("fbs");
        cell0 = row0.createCell(1);
        cell0.setCellValue("FBS  - mg/dL");
        cell0 = row0.createCell(2);
        cell0.setCellValue("");

        row0 = sheet0.createRow(66);
        cell0 = row0.createCell(0);
        cell0.setCellValue("cholesterol");
        cell0 = row0.createCell(1);
        cell0.setCellValue("Cholesterol - mg/dL");
        cell0 = row0.createCell(2);
        cell0.setCellValue("");

        row0 = sheet0.createRow(68);
        cell0 = row0.createCell(0);
        cell0.setCellValue("hba1c");
        cell0 = row0.createCell(1);
        cell0.setCellValue("HbA1c - %");
        cell0 = row0.createCell(2);
        cell0.setCellValue("");

        row0 = sheet0.createRow(69);
        cell0 = row0.createCell(0);
        cell0.setCellValue("protein");
        cell0 = row0.createCell(1);
        cell0.setCellValue("Dipstick urine protein");
        cell0 = row0.createCell(2);
        cell0.setCellValue("1:Negative;\r\n2:Trace;\r\n3:1+;\r\n4:2+;\r\n5:3+;\r\n6:4+;");

        row0 = sheet0.createRow(70);
        cell0 = row0.createCell(0);
        cell0.setCellValue("memo");
        cell0 = row0.createCell(1);
        cell0.setCellValue("Remark");
        cell0 = row0.createCell(2);
        cell0.setCellValue("");

        row0 = sheet0.createRow(71);
        cell0 = row0.createCell(0);
        cell0.setCellValue("cv");
        cell0 = row0.createCell(1);
        cell0.setCellValue("Does the client have the diseases below? - CV disease");
        cell0 = row0.createCell(2);
        cell0.setCellValue("1:YES");

        row0 = sheet0.createRow(72);
        cell0 = row0.createCell(0);
        cell0.setCellValue("kidney");
        cell0 = row0.createCell(1);
        cell0.setCellValue("Does the client have the diseases below? - Kidney disease");
        cell0 = row0.createCell(2);
        cell0.setCellValue("1:YES");

        row0 = sheet0.createRow(73);
        cell0 = row0.createCell(0);
        cell0.setCellValue("diabetes");
        cell0 = row0.createCell(1);
        cell0.setCellValue("Does the client have the diseases below? - Diabetes");
        cell0 = row0.createCell(2);
        cell0.setCellValue("1:YES");

        row0 = sheet0.createRow(74);
        cell0 = row0.createCell(0);
        cell0.setCellValue("no_diseases");
        cell0 = row0.createCell(1);
        cell0.setCellValue("Does the client have the diseases below? - No");
        cell0 = row0.createCell(2);
        cell0.setCellValue("1:YES");

        row0 = sheet0.createRow(75);
        cell0 = row0.createCell(0);
        cell0.setCellValue("cv_risk_score");
        cell0 = row0.createCell(1);
        cell0.setCellValue("CVD risk - score");
        cell0 = row0.createCell(2);
        cell0.setCellValue("");

        row0 = sheet0.createRow(76);
        cell0 = row0.createCell(0);
        cell0.setCellValue("dm_risk_age");
        cell0 = row0.createCell(1);
        cell0.setCellValue("1.	What is Your age?");
        cell0 = row0.createCell(2);
        cell0.setCellValue("1:Under 45 years;\r\n2:45 to 54 years;\r\n3:55 to 64 years;\r\n4:Over 64 years;");

        row0 = sheet0.createRow(77);
        cell0 = row0.createCell(0);
        cell0.setCellValue("dm_risk_family");
        cell0 = row0.createCell(1);
        cell0.setCellValue(
                "2.	Have any of the members of your immediate family or other relatives been diagnosed with diabetes(type1 or type2)?");
        cell0 = row0.createCell(2);
        cell0.setCellValue(
                "1:No;\r\n2:Yes(grandparent,aunt,uncle or first cousin);\r\n3:Yes(parent,brother,sister or own child);");

        row0 = sheet0.createRow(78);
        cell0 = row0.createCell(0);
        cell0.setCellValue("dm_risk_waist");
        cell0 = row0.createCell(1);
        cell0.setCellValue("3.	Waist circumference measured below the ribs(usually at the level of the navel)");
        cell0 = row0.createCell(2);
        cell0.setCellValue(
                "1:Men : less than 94 cm ; Women : less than 80 cm ;\r\n2:Men : 94 to 102 cm ; Women : 80 to 88 cm ;\r\n3:Men : more than 102 cm ; Women : more than 88 cm;");

        row0 = sheet0.createRow(79);
        cell0 = row0.createCell(0);
        cell0.setCellValue("dm_risk_pa");
        cell0 = row0.createCell(1);
        cell0.setCellValue("4.	Do you usually have daily at least 30 minutes of physical activity?");
        cell0 = row0.createCell(2);
        cell0.setCellValue("0:No;\r\n1:Yes");

        row0 = sheet0.createRow(80);
        cell0 = row0.createCell(0);
        cell0.setCellValue("dm_risk_food");
        cell0 = row0.createCell(1);
        cell0.setCellValue("5.	How often do you eat fruit,vegetables and brown bread(rye-or whole-grain bread)?");
        cell0 = row0.createCell(2);
        cell0.setCellValue("1:every day;\r\n2:not every day;");

        row0 = sheet0.createRow(81);
        cell0 = row0.createCell(0);
        cell0.setCellValue("dm_risk_med");
        cell0 = row0.createCell(1);
        cell0.setCellValue("6.	Have you ever taken medication for high blood pressure on a regular basis?");
        cell0 = row0.createCell(2);
        cell0.setCellValue("0:No;\r\n1:Yes");

        row0 = sheet0.createRow(82);
        cell0 = row0.createCell(0);
        cell0.setCellValue("dm_risk_bg");
        cell0 = row0.createCell(1);
        cell0.setCellValue("7.	Have you ever been found to have high blood glucose?");
        cell0 = row0.createCell(2);
        cell0.setCellValue("0:No;\r\n1:Yes");

        row0 = sheet0.createRow(83);
        cell0 = row0.createCell(0);
        cell0.setCellValue("dm_risk_bmi");
        cell0 = row0.createCell(1);
        cell0.setCellValue(
                "8.	What is your body-mass index? (see formula or diagram; kg divided by height in square meter)");
        cell0 = row0.createCell(2);
        cell0.setCellValue("1:less than 25;\r\n2:25 ot 30;\r\n3:more than 30;");

        row0 = sheet0.createRow(84);
        cell0 = row0.createCell(0);
        cell0.setCellValue("dm_risk_score");
        cell0 = row0.createCell(1);
        cell0.setCellValue("Diabetes risk - score");
        cell0 = row0.createCell(2);
        cell0.setCellValue("");

        row0 = sheet0.createRow(85);
        cell0 = row0.createCell(0);
        cell0.setCellValue("ref_polyclinic");
        cell0 = row0.createCell(1);
        cell0.setCellValue("Referrals - Polyclinic");
        cell0 = row0.createCell(2);
        cell0.setCellValue("1:YES");

        row0 = sheet0.createRow(86);
        cell0 = row0.createCell(0);
        cell0.setCellValue("ref_nurse");
        cell0 = row0.createCell(1);
        cell0.setCellValue("Referrals - Nurse");
        cell0 = row0.createCell(2);
        cell0.setCellValue("1:YES");

        row0 = sheet0.createRow(87);
        cell0 = row0.createCell(0);
        cell0.setCellValue("ref_fnp");
        cell0 = row0.createCell(1);
        cell0.setCellValue("Referrals - FNP-Family Nurse Practitioner");
        cell0 = row0.createCell(2);
        cell0.setCellValue("1:YES");

        row0 = sheet0.createRow(88);
        cell0 = row0.createCell(0);
        cell0.setCellValue("ref_pnp");
        cell0 = row0.createCell(1);
        cell0.setCellValue("Referrals - PNP - Psychiatric Nurse Practitioner");
        cell0 = row0.createCell(2);
        cell0.setCellValue("1:YES");

        row0 = sheet0.createRow(89);
        cell0 = row0.createCell(0);
        cell0.setCellValue("ref_doctor");
        cell0 = row0.createCell(1);
        cell0.setCellValue("Referrals - Doctor");
        cell0 = row0.createCell(2);
        cell0.setCellValue("1:YES");

        row0 = sheet0.createRow(90);
        cell0 = row0.createCell(0);
        cell0.setCellValue("ref_nutritionist");
        cell0 = row0.createCell(1);
        cell0.setCellValue("Referrals - Nutritionist");
        cell0 = row0.createCell(2);
        cell0.setCellValue("1:YES");

        row0 = sheet0.createRow(91);
        cell0 = row0.createCell(0);
        cell0.setCellValue("ref_physical_activity");
        cell0 = row0.createCell(1);
        cell0.setCellValue("Referrals - Physical Activity");
        cell0 = row0.createCell(2);
        cell0.setCellValue("1:YES");

        row0 = sheet0.createRow(92);
        cell0 = row0.createCell(0);
        cell0.setCellValue("ref_cdsmp");
        cell0 = row0.createCell(1);
        cell0.setCellValue("Referrals - Chronic Disease Self Management Program");
        cell0 = row0.createCell(2);
        cell0.setCellValue("1:YES");

        row0 = sheet0.createRow(93);
        cell0 = row0.createCell(0);
        cell0.setCellValue("ref_pharec");
        cell0 = row0.createCell(1);
        cell0.setCellValue("Referrals - pharmacist educational consultation");
        cell0 = row0.createCell(2);
        cell0.setCellValue("1:YES");

        row0 = sheet0.createRow(94);
        cell0 = row0.createCell(0);
        cell0.setCellValue("ref_specialist");
        cell0 = row0.createCell(1);
        cell0.setCellValue("Referrals - Specialist");
        cell0 = row0.createCell(2);
        cell0.setCellValue("1:YES");

        row0 = sheet0.createRow(95);
        cell0 = row0.createCell(0);
        cell0.setCellValue("ref_internist");
        cell0 = row0.createCell(1);
        cell0.setCellValue("Referrals - Internist");
        cell0 = row0.createCell(2);
        cell0.setCellValue("1:YES");

        row0 = sheet0.createRow(96);
        cell0 = row0.createCell(0);
        cell0.setCellValue("ref_nephrologist");
        cell0 = row0.createCell(1);
        cell0.setCellValue("Referrals - Nephrologist");
        cell0 = row0.createCell(2);
        cell0.setCellValue("1:YES");

        row0 = sheet0.createRow(97);
        cell0 = row0.createCell(0);
        cell0.setCellValue("ref_ophthalmologist");
        cell0 = row0.createCell(1);
        cell0.setCellValue("Referrals - Ophthalmologist");
        cell0 = row0.createCell(2);
        cell0.setCellValue("1:YES");

        row0 = sheet0.createRow(98);
        cell0 = row0.createCell(0);
        cell0.setCellValue("ref_podiatry");
        cell0 = row0.createCell(1);
        cell0.setCellValue("Referrals - Podiatry");
        cell0 = row0.createCell(2);
        cell0.setCellValue("1:YES");

        row0 = sheet0.createRow(99);
        cell0 = row0.createCell(0);
        cell0.setCellValue("follow_up_month");
        cell0 = row0.createCell(1);
        cell0.setCellValue("follow up month");
        cell0 = row0.createCell(2);
        cell0.setCellValue("1-12");

        row0 = sheet0.createRow(100);
        cell0 = row0.createCell(0);
        cell0.setCellValue("status");
        cell0 = row0.createCell(1);
        cell0.setCellValue("Status of report save");
        cell0 = row0.createCell(2);
        cell0.setCellValue("1 or 2: Incomplete;/r/n10 or 11:Save");

        row0 = sheet0.createRow(101);
        cell0 = row0.createCell(0);
        cell0.setCellValue("user_district_id");
        cell0 = row0.createCell(1);
        cell0.setCellValue("District selected at login");
        cell0 = row0.createCell(2);
        cell0.setCellValue("");

        row0 = sheet0.createRow(102);
        cell0 = row0.createCell(0);
        cell0.setCellValue("user_community_id");
        cell0 = row0.createCell(1);
        cell0.setCellValue("Community selected at login");
        cell0 = row0.createCell(2);
        cell0.setCellValue("");
        return row0;
    }

    @RequestMapping(value = "/servlet/report/downLoadData", method = { RequestMethod.POST, RequestMethod.GET })
    public void downLoadData(Map<String, Object> model, HttpSession session, HttpServletRequest request,
            HttpServletResponse response) {

        String sys_use_username = session.getAttribute("USERNAME") == null ? ""
                : session.getAttribute("USERNAME").toString();
        String ip = Toolkit.getIpAddr(request);
        String report_class = request.getParameter("report_class") == null ? ""
                : request.getParameter("report_class").toString();
        String start_date = request.getParameter("start_date") == null ? ""
                : request.getParameter("start_date").toString().replaceAll("-", "");
        String end_date = request.getParameter("end_date") == null ? ""
                : request.getParameter("end_date").toString().replaceAll("-", "");
        String date_type = request.getParameter("date_type") == null ? ""
                : request.getParameter("date_type").toString();

        HashMap parameterMap = new HashMap();
        parameterMap.put("health_region",
                request.getParameter("health_region") == null ? "" : request.getParameter("health_region").toString());
        parameterMap.put("wellness_center", request.getParameter("wellness_center") == null ? ""
                : request.getParameter("wellness_center").toString());
        parameterMap.put("start_date", start_date);
        parameterMap.put("end_date", end_date);
        parameterMap.put("date_type", date_type);

        String now_Date = TimeUtility.createDate();
        String now_Time = TimeUtility.createTime6();
        try {
            String reportTitle = reportModel.doQueryReportTitle(report_class);
            Map dataTilte = reportModel.doQueryTitle(report_class);
            List dataList = reportModel.doQuerReportList(report_class, parameterMap);
            reportModel.saveUseLog("RD", report_class, sys_use_username, ip);

            ArrayList column = new ArrayList();

            // bulid excel
            Workbook workbook = new SXSSFWorkbook();

            if ("1".equals(report_class)) {
                Sheet sheet0 = workbook.createSheet("Field explanation");
                dataExplanation(sheet0);
            }

            String fileName = ("1".equals(report_class) ? "Health Screening Data" : "") + now_Date;

            Sheet sheet = workbook.createSheet(fileName);
            Row row = sheet.createRow(0);
            Cell cell;

            row = sheet.createRow(0);
            cell = row.createCell(0);
            cell.setCellValue(reportTitle);
            // 合併儲存格：從 row 0, cell 0 到 row 0, cell 2
            sheet.addMergedRegion(new CellRangeAddress(0, 0, 0, 10));
            // 建立樣式
            CellStyle style = workbook.createCellStyle();
            style.setFillForegroundColor(IndexedColors.LIGHT_YELLOW.getIndex());
            style.setFillPattern(FillPatternType.SOLID_FOREGROUND);

            // 套用樣式到合併儲存格的第一格
            cell.setCellStyle(style);

            int rowNum = 1; // 行數
            int colNum = 0; // 欄位
            String colName = null;

            // 置放[標題列]
            row = sheet.createRow(rowNum);

            // CellStyle titleStyle = workbook.createCellStyle();
            // titleStyle.setFillBackgroundColor(IndexedColors.BLUE_GREY.getIndex());
            // titleStyle.setFillForegroundColor(IndexedColors.RED.getIndex()); // 前景色

            if (dataList.size() > 0) {
                // set title
                Map recordTitle = (Map) dataList.get(0);
                Iterator itr = recordTitle.entrySet().iterator();
                while (itr.hasNext()) {
                    Map.Entry entry = (Map.Entry) itr.next();
                    String key = entry.getKey().toString();

                    column.add(key);

                    colName = null == dataTilte.get(key) ? key : dataTilte.get(key).toString();

                    cell = row.createCell((short) colNum);
                    // cell.setCellStyle(titleStyle);
                    cell.setCellValue(new HSSFRichTextString(colName == null ? key : colName)); // 欄位title
                    colNum++;
                }

                // 置放[資料列]
                for (int i = 0; i < dataList.size(); i++) {
                    // 欄位起始規0
                    colNum = 0;
                    Map record = (Map) dataList.get(i);
                    // 設定資料列行數
                    row = sheet.createRow((short) ++rowNum);

                    for (int j = 0; j < column.size(); j++) {
                        String field = null == record.get(column.get(j)) ? "" : record.get(column.get(j)).toString();

                        cell = row.createCell((short) colNum);
                        cell.setCellValue(new HSSFRichTextString(field));

                        colNum++;
                    }
                }
            } else {
                row = sheet.createRow(0);
                cell = row.createCell(0);
                cell.setCellValue("--No Data--");

            }

            response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            response.setHeader("Content-Disposition", "attachment; filename=Health" + now_Date + now_Time + ".xlsx");

            OutputStream outputStream = response.getOutputStream();
            workbook.write(outputStream);
            outputStream.flush();

            ((SXSSFWorkbook) workbook).dispose();
            outputStream.close();

        } catch (Exception e) {
            log.info("ReportController-downLoadData:" + e.toString());
        }
    }
    /*
     * public ResponseEntity<byte[]> zipFiles(File[] srcfile,String zipFileName){
     * byte[] buf = new byte[1024];
     * ByteArrayOutputStream bos = new ByteArrayOutputStream();
     * try{
     * ZipOutputStream out = new ZipOutputStream(bos);
     * for(int i=0;i<srcfile;i++){
     * FileInputStream in = new FileInputStream(srcfile[i]);
     * out.putNextEntry(new ZipEntry(srcfile[i].getName()));
     * int len;
     * while((len = in.read(buf))>0 ){
     * out.write(buf, 0, len);
     * }
     * out.closeEntry();
     * in.close();
     * }
     * out.close();
     * bos.close();
     *
     *
     * } catch(Exception e){
     *
     * }
     * HttpHeaders header = new HttpHeaders();
     * header.add("Content-Disposition", "attachment;filename="+zipFileName+".zip");
     * return new ResponseEntity<byte[]>(bos.toString(),header,HttpStatus.CREATED);
     * }
     */
}
