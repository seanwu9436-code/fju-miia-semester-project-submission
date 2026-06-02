--
-- PostgreSQL database dump
--
-- Dumped from database version 18.3 (Debian 18.3-1.pgdg13+1)
-- Dumped by pg_dump version 18.2

-- Started on 2026-05-10 09:51:49

SET statement_timeout = 0;
SET lock_timeout = 0;
SET idle_in_transaction_session_timeout = 0;
SET transaction_timeout = 0;
SET client_encoding = 'UTF8';
SET standard_conforming_strings = on;
SELECT pg_catalog.set_config('search_path', '', false);
SET check_function_bodies = false;
SET xmloption = content;
SET client_min_messages = warning;
SET row_security = off;

--
-- TOC entry 6 (class 2615 OID 16389)
-- Name: incd; Type: SCHEMA; Schema: -; Owner: pg_database_owner
--

DROP SCHEMA IF EXISTS incd CASCADE;
CREATE SCHEMA incd;


ALTER SCHEMA incd OWNER TO pg_database_owner;

--
-- TOC entry 220 (class 1259 OID 16390)
-- Name: case_serial; Type: SEQUENCE; Schema: incd; Owner: postgres
--

CREATE SEQUENCE incd.case_serial
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    MAXVALUE 999999
    CACHE 1
    CYCLE;


ALTER SEQUENCE incd.case_serial OWNER TO postgres;

SET default_tablespace = '';

SET default_table_access_method = heap;

--
-- TOC entry 221 (class 1259 OID 16391)
-- Name: incdbappversiontbl; Type: TABLE; Schema: incd; Owner: postgres
--

CREATE TABLE incd.incdbappversiontbl (
    app_name character varying(10) NOT NULL,
    app_version character varying(10) NOT NULL,
    app_download_url character varying(100),
    create_date character varying(8),
    create_time character varying(6),
    create_username character varying(10),
    modify_date character varying(8),
    modify_time character varying(6),
    modify_username character varying(10)
);


ALTER TABLE incd.incdbappversiontbl OWNER TO postgres;

--
-- TOC entry 222 (class 1259 OID 16396)
-- Name: incdbcommunitytbl; Type: TABLE; Schema: incd; Owner: postgres
--

CREATE TABLE incd.incdbcommunitytbl (
    community_id integer NOT NULL,
    community_name character varying(60),
    district_id integer NOT NULL,
    seq integer,
    create_date character varying(8),
    create_time character varying(6),
    create_username character varying(10),
    modify_date character varying(8),
    modify_time character varying(6),
    modify_username character varying(10),
    isdc character varying(1),
    dc_date character varying(8),
    dc_time character varying(6),
    dc_username character varying(10)
);


ALTER TABLE incd.incdbcommunitytbl OWNER TO postgres;

--
-- TOC entry 223 (class 1259 OID 16401)
-- Name: incdbcountriestbl; Type: TABLE; Schema: incd; Owner: postgres
--

CREATE TABLE incd.incdbcountriestbl (
    country_id character varying(3) NOT NULL,
    country_name character varying(50),
    seq integer,
    create_date character varying(8),
    create_time character varying(6),
    create_username character varying(10),
    modify_date character varying(8),
    modify_time character varying(6),
    modify_username character varying(10),
    isdc character varying(1),
    dc_date character varying(8),
    dc_time character varying(6),
    dc_username character varying(10)
);


ALTER TABLE incd.incdbcountriestbl OWNER TO postgres;

--
-- TOC entry 224 (class 1259 OID 16405)
-- Name: incdbdashboardbasictbl; Type: TABLE; Schema: incd; Owner: postgres
--

CREATE TABLE incd.incdbdashboardbasictbl (
    dashboard_no character varying(10) NOT NULL,
    dashboard_name character varying(100) NOT NULL,
    dashboard_level character varying(2) NOT NULL,
    dashboard_parent character varying(2) NOT NULL,
    seq integer,
    group_seq integer,
    create_date character varying(8),
    create_time character varying(6),
    create_username character varying(10),
    modify_date character varying(8),
    modify_time character varying(6),
    modify_username character varying(10),
    isdc character varying(1),
    dc_date character varying(8),
    dc_time character varying(6),
    dc_username character varying(10)
);


ALTER TABLE incd.incdbdashboardbasictbl OWNER TO postgres;

--
-- TOC entry 225 (class 1259 OID 16412)
-- Name: incdbdistricttbl; Type: TABLE; Schema: incd; Owner: postgres
--

CREATE TABLE incd.incdbdistricttbl (
    district_id integer NOT NULL,
    district_name character varying(60),
    seq integer,
    create_date character varying(8),
    create_time character varying(6),
    create_username character varying(10),
    modify_date character varying(8),
    modify_time character varying(6),
    modify_username character varying(10),
    isdc character varying(1),
    dc_date character varying(8),
    dc_time character varying(6),
    dc_username character varying(10)
);


ALTER TABLE incd.incdbdistricttbl OWNER TO postgres;

--
-- TOC entry 226 (class 1259 OID 16420)
-- Name: incdbfacilitiestbl; Type: TABLE; Schema: incd; Owner: postgres
--

CREATE TABLE incd.incdbfacilitiestbl (
    facility_id character varying(10) NOT NULL,
    facility_name character varying(60),
    facility_code character varying(10),
    health_region_id character varying(2),
    health_region character varying(2),
    seq integer,
    create_date character varying(8),
    create_time character varying(6),
    create_userno character varying(10),
    modify_date character varying(8),
    modify_time character varying(6),
    modify_username character varying(10),
    isdc character varying(1),
    dc_date character varying(8),
    dc_time character varying(6),
    dc_userno character varying(10)
);


ALTER TABLE incd.incdbfacilitiestbl OWNER TO postgres;

--
-- TOC entry 227 (class 1259 OID 16424)
-- Name: incdbjobstbl; Type: TABLE; Schema: incd; Owner: postgres
--

CREATE TABLE incd.incdbjobstbl (
    job_id character varying(10) NOT NULL,
    job_name character varying(60),
    seq integer,
    create_date character varying(8),
    create_time character varying(6),
    create_username character varying(10),
    modify_date character varying(8),
    modify_time character varying(6),
    modify_username character varying(10),
    isdc character varying(1),
    dc_date character varying(8),
    dc_time character varying(6),
    dc_username character varying(10)
);


ALTER TABLE incd.incdbjobstbl OWNER TO postgres;

--
-- TOC entry 228 (class 1259 OID 16428)
-- Name: incdbmunicipalitiestbl; Type: TABLE; Schema: incd; Owner: postgres
--

CREATE TABLE incd.incdbmunicipalitiestbl (
    municipality_id character varying(10) NOT NULL,
    m_c_name character varying(60),
    t_d_id character varying(3),
    t_d_name character varying(20),
    facility_id character varying(3),
    health_region_id character varying(2),
    health_region character varying(2),
    wc_name character varying(60),
    wc_code character varying(3),
    sequence integer,
    create_date character varying(8),
    create_time character varying(6),
    create_username character varying(10),
    modify_date character varying(8),
    modify_time character varying(6),
    modify_username character varying(10),
    isdc character varying(1),
    dc_date character varying(8),
    dc_time character varying(6),
    dc_username character varying(10)
);


ALTER TABLE incd.incdbmunicipalitiestbl OWNER TO postgres;

--
-- TOC entry 229 (class 1259 OID 16432)
-- Name: incdbpatientbasiclogtbl; Type: TABLE; Schema: incd; Owner: postgres
--

CREATE TABLE incd.incdbpatientbasiclogtbl (
    "timestamp" timestamp without time zone DEFAULT CURRENT_TIMESTAMP NOT NULL,
    case_id character varying(14) NOT NULL,
    nic character varying(50),
    mpi_id character varying(50),
    patient_id character varying(50),
    first_name character varying(50),
    last_name character varying(50),
    alias character varying(50),
    sex character varying(1),
    phone character varying(15),
    place_birth character varying(50),
    birth date,
    estimated_age integer,
    passport character varying(50),
    driver_license character varying(50),
    docket character varying(100),
    education_level character varying(2),
    ed_level_ot character varying(100),
    country_id character varying(3),
    ethnicity_id character varying(3),
    district_id integer,
    community_id integer,
    last_record_date date,
    receive_date date,
    receive_time time without time zone,
    receive_case_id character varying(14),
    create_date date,
    create_time time without time zone,
    create_username character varying(10),
    modify_date date,
    modify_time time without time zone,
    modify_username character varying(10),
    isdc boolean,
    dc_date date,
    dc_time time without time zone,
    dc_username character varying(10),
    phone2 character varying(15),
    receive_modify_date date,
    receive_modify_time time without time zone
);


ALTER TABLE incd.incdbpatientbasiclogtbl OWNER TO postgres;

--
-- TOC entry 230 (class 1259 OID 16439)
-- Name: incdbpatientbasictbl; Type: TABLE; Schema: incd; Owner: postgres
--

CREATE TABLE incd.incdbpatientbasictbl (
    case_id character varying(14) NOT NULL,
    nic character varying(10),
    mpi_id character varying(50),
    patient_id character varying(50),
    first_name character varying(50),
    last_name character varying(50),
    alias character varying(50),
    sex character varying(1),
    phone character varying(15),
    place_birth character varying(50),
    birth date,
    estimated_age integer,
    passport character varying(50),
    driver_license character varying(50),
    docket character varying(100),
    education_level character varying(2),
    ed_level_ot character varying(100),
    country_id character varying(3),
    ethnicity_id character varying(3),
    district_id integer,
    community_id integer,
    last_record_date date,
    receive_date date,
    receive_time time without time zone,
    receive_case_id character varying(14),
    create_date date,
    create_time time without time zone,
    create_username character varying(10),
    modify_date date,
    modify_time time without time zone,
    modify_username character varying(10),
    isdc boolean,
    dc_date date,
    dc_time time without time zone,
    dc_username character varying(10),
    phone2 character varying(15),
    receive_modify_date date,
    receive_modify_time time without time zone,
    CONSTRAINT check_sex_tw CHECK (((sex)::text = ANY ((ARRAY['1'::character varying, '2'::character varying])::text[])))
);


ALTER TABLE incd.incdbpatientbasictbl OWNER TO postgres;

--
-- TOC entry 3630 (class 0 OID 0)
-- Dependencies: 230
-- Name: COLUMN incdbpatientbasictbl.nic; Type: COMMENT; Schema: incd; Owner: postgres
--

COMMENT ON COLUMN incd.incdbpatientbasictbl.nic IS '台灣身分證字號';


--
-- TOC entry 231 (class 1259 OID 16445)
-- Name: incdbreportbasictbl; Type: TABLE; Schema: incd; Owner: postgres
--

CREATE TABLE incd.incdbreportbasictbl (
    report_no character varying(10) NOT NULL,
    report_name character varying(200) NOT NULL,
    report_level character varying(2) NOT NULL,
    report_parent character varying(2),
    seq integer,
    group_seq integer,
    create_date character varying(8),
    create_time character varying(6),
    create_username character varying(10),
    modify_date character varying(8),
    modify_time character varying(6),
    modify_username character varying(10),
    isdc character varying(1),
    dc_date character varying(8),
    dc_time character varying(6),
    dc_username character varying(10)
);


ALTER TABLE incd.incdbreportbasictbl OWNER TO postgres;

--
-- TOC entry 232 (class 1259 OID 16451)
-- Name: incdbrulbinformationtbl; Type: TABLE; Schema: incd; Owner: postgres
--

CREATE TABLE incd.incdbrulbinformationtbl (
    id character varying(40) NOT NULL,
    userclass character varying(40) NOT NULL,
    serialno integer NOT NULL,
    option character varying(40),
    value character varying(40)
);


ALTER TABLE incd.incdbrulbinformationtbl OWNER TO postgres;

--
-- TOC entry 233 (class 1259 OID 16457)
-- Name: incdbsysfunctiontbl; Type: TABLE; Schema: incd; Owner: postgres
--

CREATE TABLE incd.incdbsysfunctiontbl (
    fun_no character varying(10) NOT NULL,
    fun_name character varying(100),
    level character varying(1),
    fnu_sort character varying(2),
    fun_rel character varying(10),
    url character varying(100),
    icon_name character varying(60),
    create_date character varying(8),
    create_time character varying(6),
    create_username character varying(10),
    modify_date character varying(8),
    modify_time character varying(6),
    modify_username character varying(10),
    inactivate character varying(1),
    inactivate_date character varying(8),
    inactivate_time character varying(9),
    inactivate_username character varying(10)
);


ALTER TABLE incd.incdbsysfunctiontbl OWNER TO postgres;

--
-- TOC entry 234 (class 1259 OID 16461)
-- Name: incdbsysroleauthtbl; Type: TABLE; Schema: incd; Owner: postgres
--

CREATE TABLE incd.incdbsysroleauthtbl (
    role_id character varying(10) NOT NULL,
    fun_no character varying(10) NOT NULL,
    create_date character varying(8),
    create_time character varying(6),
    create_username character varying(10),
    modify_date character varying(8),
    modify_time character varying(6),
    modify_username character varying(10),
    inactivate character varying(1),
    inactivate_date character varying(8),
    inactivate_time character varying(6),
    inactivate_username character varying(10)
);


ALTER TABLE incd.incdbsysroleauthtbl OWNER TO postgres;

--
-- TOC entry 235 (class 1259 OID 16466)
-- Name: incdbsysroletbl; Type: TABLE; Schema: incd; Owner: postgres
--

CREATE TABLE incd.incdbsysroletbl (
    role_id character varying(10) NOT NULL,
    role_name character varying(60),
    remark character varying(200),
    create_date character varying(8),
    create_time character varying(6),
    create_username character varying(10),
    modify_date character varying(8),
    modify_time character varying(6),
    modify_username character varying(10),
    inactivate character varying(1),
    inactivate_date character varying(8),
    inactivate_time character varying(6),
    inactivate_username character varying(10)
);


ALTER TABLE incd.incdbsysroletbl OWNER TO postgres;

--
-- TOC entry 236 (class 1259 OID 16470)
-- Name: incdbuserlogtbl; Type: TABLE; Schema: incd; Owner: postgres
--

CREATE TABLE incd.incdbuserlogtbl (
    "timestamp" character varying(15) NOT NULL,
    username character varying(255) NOT NULL,
    password character varying(100),
    first_name character varying(50),
    surname character varying(50),
    job_id character varying(10),
    facility_id character varying(10),
    create_date character varying(8),
    create_time character varying(6),
    create_username character varying(100),
    modify_date character varying(8),
    modify_time character varying(6),
    modify_username character varying(255),
    inactivate character varying(1),
    inactivate_date character varying(8),
    inactivate_time character varying(6),
    inactivate_username character varying(255)
);


ALTER TABLE incd.incdbuserlogtbl OWNER TO postgres;

--
-- TOC entry 237 (class 1259 OID 16475)
-- Name: incdbusertbl; Type: TABLE; Schema: incd; Owner: postgres
--

CREATE TABLE incd.incdbusertbl (
    username character varying(255) NOT NULL,
    password character varying(100),
    first_name character varying(50),
    surname character varying(50),
    job_id character varying(10),
    facility_id character varying(10),
    create_date character varying(8),
    create_time character varying(6),
    create_username character varying(100),
    modify_date character varying(8),
    modify_time character varying(6),
    modify_username character varying(255),
    inactivate character varying(1),
    inactivate_date character varying(8),
    inactivate_time character varying(6),
    inactivate_username character varying(255)
);


ALTER TABLE incd.incdbusertbl OWNER TO postgres;

--
-- TOC entry 238 (class 1259 OID 16479)
-- Name: incdthealthscreeninglogtbl; Type: TABLE; Schema: incd; Owner: postgres
--

CREATE TABLE incd.incdthealthscreeninglogtbl (
    "timestamp" timestamp without time zone DEFAULT CURRENT_TIMESTAMP NOT NULL,
    case_id character varying(14) NOT NULL,
    report_no character varying(18) NOT NULL,
    create_date date,
    create_time time without time zone,
    create_username character varying(10),
    modify_date date,
    modify_time time without time zone,
    modify_username character varying(10),
    isdc boolean,
    dc_date date,
    dc_time time without time zone,
    dc_username character varying(10),
    record_date date,
    record_time time without time zone,
    age integer,
    pa_vi character varying(1),
    pa_walk character varying(1),
    pa_mi character varying(1),
    rda_food_fv character varying(1),
    rda_food_sd character varying(1),
    drink character varying(1),
    quit_drink boolean,
    so_show_drink boolean,
    frequency_drink smallint,
    help_quit_drink boolean,
    cage_drink boolean,
    cage_annoyed_drink boolean,
    cage_guilty_drink boolean,
    cage_morning_drink boolean,
    cage_suggest boolean,
    smoke boolean,
    quit_smoke boolean,
    cigar boolean,
    frequency_cigar smallint,
    marijuana character varying(1),
    frequency_marijuana character varying(1),
    cigarette boolean,
    frequency_cigarette smallint,
    mixed boolean,
    frequency_mixed smallint,
    vapes boolean,
    frequency_vapes smallint,
    tried_quit_smoke boolean,
    help_quit_smoke boolean,
    ip_do_things character varying(1),
    feeling character varying(1),
    phq_score integer,
    height numeric(5,1),
    weight numeric(5,1),
    bmi numeric(4,1),
    waist_circum numeric(5,1),
    sbp integer,
    dbp integer,
    pulse integer,
    visceral_fat numeric(5,2),
    body_fat numeric(5,2),
    rbs numeric(10,2),
    fbs numeric(10,2),
    cholesterol numeric(10,2),
    hba1c numeric(5,2),
    protein numeric(5,2),
    remark character varying(200),
    cv boolean,
    kidney boolean,
    diabetes boolean,
    no_diseases boolean,
    cv_risk_score integer,
    dm_risk_age integer,
    dm_risk_family character varying(1),
    dm_risk_waist character varying(1),
    dm_risk_pa character varying(1),
    dm_risk_food character varying(1),
    dm_risk_med character varying(1),
    dm_risk_bg character varying(1),
    dm_risk_bmi character varying(1),
    dm_risk_score integer,
    ref_polyclinic boolean,
    ref_nurse boolean,
    ref_fnp boolean,
    ref_pnp boolean,
    ref_doctor boolean,
    ref_nutritionist boolean,
    ref_physical_activity boolean,
    ref_cdsmp boolean,
    ref_pharec boolean,
    ref_specialist boolean,
    ref_internist boolean,
    ref_nephrologist boolean,
    ref_ophthalmologist boolean,
    ref_podiatry boolean,
    follow_up_month integer,
    receive_date date,
    receive_time time without time zone,
    receive_case_id character varying(14),
    receive_report_no character varying(18),
    status integer,
    user_district_id integer,
    user_community_id integer,
    center_out boolean,
    cholesterol_hl character varying(1),
    spo2 numeric(5,2),
    device_name character varying(60),
    receive_modify_date date,
    receive_modify_time time without time zone
);


ALTER TABLE incd.incdthealthscreeninglogtbl OWNER TO postgres;

--
-- TOC entry 239 (class 1259 OID 16487)
-- Name: incdthealthscreeningtbl; Type: TABLE; Schema: incd; Owner: postgres
--

CREATE TABLE incd.incdthealthscreeningtbl (
    case_id character varying(14) NOT NULL,
    report_no character varying(18) NOT NULL,
    create_date date,
    create_time time without time zone,
    create_username character varying(10),
    modify_date date,
    modify_time time without time zone,
    modify_username character varying(10),
    isdc boolean,
    dc_date date,
    dc_time time without time zone,
    dc_username character varying(10),
    record_date date,
    record_time time without time zone,
    age integer,
    pa_vi character varying(1),
    pa_walk character varying(1),
    pa_mi character varying(1),
    rda_food_fv character varying(1),
    rda_food_sd character varying(1),
    drink character varying(1),
    quit_drink boolean,
    so_show_drink boolean,
    frequency_drink smallint,
    help_quit_drink boolean,
    cage_drink boolean,
    cage_annoyed_drink boolean,
    cage_guilty_drink boolean,
    cage_morning_drink boolean,
    cage_suggest boolean,
    smoke boolean,
    quit_smoke boolean,
    cigar boolean,
    frequency_cigar smallint,
    marijuana character varying(1),
    frequency_marijuana character varying(1),
    cigarette boolean,
    frequency_cigarette smallint,
    mixed boolean,
    frequency_mixed smallint,
    vapes boolean,
    frequency_vapes smallint,
    tried_quit_smoke boolean,
    help_quit_smoke boolean,
    ip_do_things character varying(1),
    feeling character varying(1),
    phq_score integer,
    height numeric(5,1),
    weight numeric(5,1),
    bmi numeric(4,1),
    waist_circum numeric(5,1),
    sbp integer,
    dbp integer,
    pulse integer,
    visceral_fat numeric(5,2),
    body_fat numeric(5,2),
    rbs numeric(10,2),
    fbs numeric(10,2),
    cholesterol numeric(10,2),
    hba1c numeric(5,2),
    protein numeric(5,2),
    remark character varying(200),
    cv boolean,
    kidney boolean,
    diabetes boolean,
    no_diseases boolean,
    cv_risk_score integer,
    dm_risk_age integer,
    dm_risk_family character varying(1),
    dm_risk_waist character varying(1),
    dm_risk_pa character varying(1),
    dm_risk_food character varying(1),
    dm_risk_med character varying(1),
    dm_risk_bg character varying(1),
    dm_risk_bmi character varying(1),
    dm_risk_score integer,
    ref_polyclinic boolean,
    ref_nurse boolean,
    ref_fnp boolean,
    ref_pnp boolean,
    ref_doctor boolean,
    ref_nutritionist boolean,
    ref_physical_activity boolean,
    ref_cdsmp boolean,
    ref_pharec boolean,
    ref_specialist boolean,
    ref_internist boolean,
    ref_nephrologist boolean,
    ref_ophthalmologist boolean,
    ref_podiatry boolean,
    follow_up_month integer,
    receive_date date,
    receive_time time without time zone,
    receive_case_id character varying(14),
    receive_report_no character varying(18),
    status integer,
    user_district_id integer,
    user_community_id integer,
    center_out boolean,
    cholesterol_hl character varying(1),
    spo2 numeric(5,2),
    device_name character varying(60),
    receive_modify_date date,
    receive_modify_time time without time zone,
    CONSTRAINT check_phq_score_range CHECK (((phq_score >= 0) AND (phq_score <= 27))),
    CONSTRAINT check_spo2_range CHECK (((spo2 >= 0) AND (spo2 <= 100)))
);


ALTER TABLE incd.incdthealthscreeningtbl OWNER TO postgres;

--
-- TOC entry 3631 (class 0 OID 0)
-- Dependencies: 239
-- Name: COLUMN incdthealthscreeningtbl.height; Type: COMMENT; Schema: incd; Owner: postgres
--

COMMENT ON COLUMN incd.incdthealthscreeningtbl.height IS '身高 (cm)';


--
-- TOC entry 3632 (class 0 OID 0)
-- Dependencies: 239
-- Name: COLUMN incdthealthscreeningtbl.weight; Type: COMMENT; Schema: incd; Owner: postgres
--

COMMENT ON COLUMN incd.incdthealthscreeningtbl.weight IS '體重 (kg)';


--
-- TOC entry 3633 (class 0 OID 0)
-- Dependencies: 239
-- Name: COLUMN incdthealthscreeningtbl.sbp; Type: COMMENT; Schema: incd; Owner: postgres
--

COMMENT ON COLUMN incd.incdthealthscreeningtbl.sbp IS '收縮壓 (mmHg)';


--
-- TOC entry 3634 (class 0 OID 0)
-- Dependencies: 239
-- Name: COLUMN incdthealthscreeningtbl.spo2; Type: COMMENT; Schema: incd; Owner: postgres
--

COMMENT ON COLUMN incd.incdthealthscreeningtbl.spo2 IS '血氧濃度 (%)';


--
-- TOC entry 240 (class 1259 OID 16494)
-- Name: incdthomevisitlogtbl; Type: TABLE; Schema: incd; Owner: postgres
--

CREATE TABLE incd.incdthomevisitlogtbl (
    "timestamp" timestamp without time zone DEFAULT CURRENT_TIMESTAMP NOT NULL,
    case_id character varying(14) NOT NULL,
    report_no character varying(19) NOT NULL,
    record_date date,
    record_time time without time zone,
    age integer,
    feeling character varying(1),
    sbp integer,
    dbp integer,
    rbs numeric(10,2),
    rbs_mmol character varying(10),
    fbs numeric(10,2),
    fbs_mmol character varying(10),
    spo2 numeric(5,2),
    temperature numeric(4,1),
    pulse integer,
    respiration integer,
    medical_condition boolean,
    medical_other_mental boolean,
    medical_other_kidney boolean,
    medical_other_heart boolean,
    medical_other_copd boolean,
    medication boolean,
    medication_yes boolean,
    medication_yes_freq smallint,
    exercise boolean,
    exercise_freq smallint,
    rda_food_fv character varying(1),
    rda_food_sd character varying(1),
    drink boolean,
    drink_quit boolean,
    drink_social boolean,
    drink_freq smallint,
    drink_help_quit boolean,
    wound boolean,
    dressing boolean,
    footcare_assessment boolean,
    footcare_education boolean,
    footcare_refer boolean,
    education_medication boolean,
    education_exercise boolean,
    education_nutrition boolean,
    education_demonstration boolean,
    referral boolean,
    referral_date date,
    remark character varying(200),
    user_district_id integer,
    user_community_id integer,
    device_name character varying(60),
    status smallint,
    create_date date,
    create_time time without time zone,
    create_username character varying(10),
    modify_date date,
    modify_time time without time zone,
    modify_username character varying(10),
    isdc boolean,
    dc_date date,
    dc_time time without time zone,
    dc_username character varying(10),
    receive_date date,
    receive_time time without time zone,
    receive_modify_date date,
    receive_modify_time time without time zone
);


ALTER TABLE incd.incdthomevisitlogtbl OWNER TO postgres;

--
-- TOC entry 241 (class 1259 OID 16503)
-- Name: incdthomevisittbl; Type: TABLE; Schema: incd; Owner: postgres
--

CREATE TABLE incd.incdthomevisittbl (
    case_id character varying(14) NOT NULL,
    report_no character varying(19) NOT NULL,
    record_date date,
    record_time time without time zone,
    age integer,
    feeling character varying(1),
    sbp integer,
    dbp integer,
    rbs numeric(10,2),
    rbs_mmol character varying(10),
    fbs numeric(10,2),
    fbs_mmol character varying(10),
    spo2 numeric(5,2),
    temperature numeric(4,1),
    pulse integer,
    respiration integer,
    medical_condition boolean,
    medical_other_mental boolean,
    medical_other_kidney boolean,
    medical_other_heart boolean,
    medical_other_copd boolean,
    medication boolean,
    medication_yes boolean,
    medication_yes_freq smallint,
    exercise boolean,
    exercise_freq smallint,
    rda_food_fv character varying(1),
    rda_food_sd character varying(1),
    drink boolean,
    drink_quit boolean,
    drink_social boolean,
    drink_freq smallint,
    drink_help_quit boolean,
    wound boolean,
    dressing boolean,
    footcare_assessment boolean,
    footcare_education boolean,
    footcare_refer boolean,
    education_medication boolean,
    education_exercise boolean,
    education_nutrition boolean,
    education_demonstration boolean,
    referral boolean,
    referral_date date,
    remark character varying(200),
    user_district_id integer,
    user_community_id integer,
    device_name character varying(60),
    status smallint,
    create_date date,
    create_time time without time zone,
    create_username character varying(10),
    modify_date date,
    modify_time time without time zone,
    modify_username character varying(10),
    isdc boolean,
    dc_date date,
    dc_time time without time zone,
    dc_username character varying(10),
    receive_date date,
    receive_time time without time zone,
    receive_modify_date date,
    receive_modify_time time without time zone
);


ALTER TABLE incd.incdthomevisittbl OWNER TO postgres;

--
-- TOC entry 242 (class 1259 OID 16510)
-- Name: incdthomevisitwoundlogtbl; Type: TABLE; Schema: incd; Owner: postgres
--

CREATE TABLE incd.incdthomevisitwoundlogtbl (
    "timestamp" timestamp without time zone DEFAULT CURRENT_TIMESTAMP NOT NULL,
    case_id character varying(14) NOT NULL,
    report_no character varying(19) NOT NULL,
    wound_sort smallint NOT NULL,
    wound_length numeric(10,2),
    wound_width numeric(10,2),
    wound_depth numeric(10,2)
);


ALTER TABLE incd.incdthomevisitwoundlogtbl OWNER TO postgres;

--
-- TOC entry 243 (class 1259 OID 16518)
-- Name: incdthomevisitwoundtbl; Type: TABLE; Schema: incd; Owner: postgres
--

CREATE TABLE incd.incdthomevisitwoundtbl (
    case_id character varying(14) NOT NULL,
    report_no character varying(19) NOT NULL,
    wound_sort smallint NOT NULL,
    wound_length numeric(10,2),
    wound_width numeric(10,2),
    wound_depth numeric(10,2),
    image_name character varying(50)
);


ALTER TABLE incd.incdthomevisitwoundtbl OWNER TO postgres;

--
-- TOC entry 244 (class 1259 OID 16524)
-- Name: incdtreportuselogtbl; Type: TABLE; Schema: incd; Owner: postgres
--

CREATE TABLE incd.incdtreportuselogtbl (
    "timestamp" character varying(15) NOT NULL,
    user_class character varying(10) NOT NULL,
    report_no character varying(10) NOT NULL,
    ip character varying(15),
    use_date character varying(8),
    use_time character varying(6),
    use_username character varying(10)
);


ALTER TABLE incd.incdtreportuselogtbl OWNER TO postgres;

--
-- TOC entry 245 (class 1259 OID 16530)
-- Name: incdtsysloginlogtbl; Type: TABLE; Schema: incd; Owner: postgres
--

CREATE TABLE incd.incdtsysloginlogtbl (
    login_date character varying(8) NOT NULL,
    logi_time character varying(6) NOT NULL,
    username character varying(10) NOT NULL,
    ip character varying(15)
);


ALTER TABLE incd.incdtsysloginlogtbl OWNER TO postgres;

--
-- TOC entry 246 (class 1259 OID 16536)
-- Name: incdtuserrolelogtbl; Type: TABLE; Schema: incd; Owner: postgres
--

CREATE TABLE incd.incdtuserrolelogtbl (
    "timestamp" character varying(15) NOT NULL,
    username character varying(10) NOT NULL,
    role_id character varying(10) NOT NULL,
    create_date character varying(8),
    create_time character varying(6),
    create_username character varying(10),
    inactivate character varying(1),
    inactivate_date character varying(8),
    inactivate_time character varying(6),
    inactivate_username character varying(10)
);


ALTER TABLE incd.incdtuserrolelogtbl OWNER TO postgres;

--
-- TOC entry 247 (class 1259 OID 16542)
-- Name: incdtuserroletbl; Type: TABLE; Schema: incd; Owner: postgres
--

CREATE TABLE incd.incdtuserroletbl (
    username character varying(10) NOT NULL,
    role_id character varying(10) NOT NULL,
    create_date character varying(8),
    create_time character varying(6),
    create_username character varying(10),
    inactivate character varying(1),
    inactivate_date character varying(8),
    inactivate_time character varying(6),
    inactivate_username character varying(10)
);


ALTER TABLE incd.incdtuserroletbl OWNER TO postgres;

--
-- TOC entry 248 (class 1259 OID 16547)
-- Name: report_no_home_visit_serial; Type: SEQUENCE; Schema: incd; Owner: postgres
--

CREATE SEQUENCE incd.report_no_home_visit_serial
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    MAXVALUE 9999
    CACHE 1
    CYCLE;


ALTER SEQUENCE incd.report_no_home_visit_serial OWNER TO postgres;

--
-- TOC entry 249 (class 1259 OID 16548)
-- Name: report_no_serial; Type: SEQUENCE; Schema: incd; Owner: postgres
--

CREATE SEQUENCE incd.report_no_serial
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    MAXVALUE 9999
    CACHE 1
    CYCLE;


ALTER SEQUENCE incd.report_no_serial OWNER TO postgres;

--
-- TOC entry 3595 (class 0 OID 16391)
-- Dependencies: 221
-- Data for Name: incdbappversiontbl; Type: TABLE DATA; Schema: incd; Owner: postgres
--

COPY incd.incdbappversiontbl (app_name, app_version, app_download_url, create_date, create_time, create_username, modify_date, modify_time, modify_username) FROM stdin;
i_Screen	1.0.4	http://10.10.1.139/APP/app-debug.apk	20241111	150000	sys	20241111	150000	sys
\.


--
-- TOC entry 3596 (class 0 OID 16396)
-- Dependencies: 222
-- Data for Name: incdbcommunitytbl; Type: TABLE DATA; Schema: incd; Owner: postgres
--

COPY incd.incdbcommunitytbl (community_id, community_name, district_id, seq, create_date, create_time, create_username, modify_date, modify_time, modify_username, isdc, dc_date, dc_time, dc_username) FROM stdin;
1	松山區	1	1	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
2	信義區	1	2	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
3	大安區	1	3	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
4	中山區	1	4	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
5	中正區	1	5	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
6	大同區	1	6	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
7	萬華區	1	7	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
8	文山區	1	8	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
9	南港區	1	9	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
10	內湖區	1	10	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
11	士林區	1	11	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
12	北投區	1	12	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
13	板橋區	2	1	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
14	三重區	2	2	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
15	中和區	2	3	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
16	永和區	2	4	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
17	新莊區	2	5	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
18	新店區	2	6	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
19	樹林區	2	7	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
20	鶯歌區	2	8	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
21	三峽區	2	9	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
22	淡水區	2	10	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
23	汐止區	2	11	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
24	瑞芳區	2	12	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
25	土城區	2	13	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
26	蘆洲區	2	14	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
27	五股區	2	15	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
28	泰山區	2	16	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
29	林口區	2	17	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
30	深坑區	2	18	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
31	石碇區	2	19	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
32	坪林區	2	20	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
33	三芝區	2	21	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
34	石門區	2	22	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
35	八里區	2	23	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
36	平溪區	2	24	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
37	雙溪區	2	25	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
38	貢寮區	2	26	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
39	金山區	2	27	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
40	萬里區	2	28	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
41	烏來區	2	29	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
42	桃園區	3	1	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
43	中壢區	3	2	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
44	大溪區	3	3	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
45	楊梅區	3	4	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
46	蘆竹區	3	5	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
47	大園區	3	6	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
48	龜山區	3	7	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
49	八德區	3	8	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
50	龍潭區	3	9	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
51	平鎮區	3	10	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
52	新屋區	3	11	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
53	觀音區	3	12	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
54	復興區	3	13	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
55	中區	4	1	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
56	東區	4	2	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
57	南區	4	3	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
58	西區	4	4	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
59	北區	4	5	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
60	西屯區	4	6	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
61	南屯區	4	7	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
62	北屯區	4	8	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
63	豐原區	4	9	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
64	東勢區	4	10	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
65	大甲區	4	11	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
66	清水區	4	12	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
67	沙鹿區	4	13	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
68	梧棲區	4	14	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
69	后里區	4	15	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
70	神岡區	4	16	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
71	潭子區	4	17	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
72	大雅區	4	18	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
73	新社區	4	19	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
74	石岡區	4	20	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
75	外埔區	4	21	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
76	大安區	4	22	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
77	烏日區	4	23	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
78	大肚區	4	24	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
79	龍井區	4	25	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
80	霧峰區	4	26	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
81	太平區	4	27	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
82	大里區	4	28	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
83	和平區	4	29	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
84	中西區	5	1	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
85	東區	5	2	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
86	南區	5	3	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
87	北區	5	4	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
88	安平區	5	5	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
89	安南區	5	6	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
90	永康區	5	7	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
91	歸仁區	5	8	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
92	新化區	5	9	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
93	左鎮區	5	10	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
94	玉井區	5	11	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
95	楠西區	5	12	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
96	南化區	5	13	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
97	仁德區	5	14	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
98	關廟區	5	15	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
99	龍崎區	5	16	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
100	官田區	5	17	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
101	麻豆區	5	18	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
102	佳里區	5	19	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
103	西港區	5	20	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
104	七股區	5	21	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
105	將軍區	5	22	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
106	學甲區	5	23	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
107	北門區	5	24	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
108	新營區	5	25	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
109	後壁區	5	26	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
110	白河區	5	27	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
111	東山區	5	28	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
112	六甲區	5	29	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
113	下營區	5	30	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
114	柳營區	5	31	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
115	鹽水區	5	32	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
116	善化區	5	33	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
117	大內區	5	34	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
118	山上區	5	35	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
119	新市區	5	36	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
120	安定區	5	37	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
121	新興區	6	1	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
122	前金區	6	2	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
123	苓雅區	6	3	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
124	鹽埕區	6	4	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
125	鼓山區	6	5	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
126	旗津區	6	6	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
127	前鎮區	6	7	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
128	三民區	6	8	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
129	楠梓區	6	9	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
130	小港區	6	10	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
131	左營區	6	11	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
132	仁武區	6	12	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
133	大社區	6	13	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
134	岡山區	6	14	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
135	路竹區	6	15	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
136	阿蓮區	6	16	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
137	田寮區	6	17	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
138	燕巢區	6	18	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
139	橋頭區	6	19	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
140	梓官區	6	20	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
141	彌陀區	6	21	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
142	永安區	6	22	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
143	湖內區	6	23	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
144	鳳山區	6	24	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
145	大寮區	6	25	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
146	林園區	6	26	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
147	鳥松區	6	27	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
148	大樹區	6	28	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
149	旗山區	6	29	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
150	美濃區	6	30	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
151	六龜區	6	31	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
152	內門區	6	32	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
153	杉林區	6	33	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
154	甲仙區	6	34	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
155	桃源區	6	35	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
156	那瑪夏區	6	36	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
157	茂林區	6	37	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
158	茄萣區	6	38	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
159	中正區	7	1	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
160	七堵區	7	2	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
161	暖暖區	7	3	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
162	仁愛區	7	4	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
163	中山區	7	5	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
164	安樂區	7	6	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
165	信義區	7	7	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
166	東區	8	1	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
167	北區	8	2	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
168	香山區	8	3	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
169	東區	9	1	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
170	西區	9	2	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
171	竹北市	10	1	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
172	湖口鄉	10	2	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
173	新豐鄉	10	3	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
174	新埔鎮	10	4	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
175	關西鎮	10	5	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
176	芎林鄉	10	6	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
177	寶山鄉	10	7	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
178	竹東鎮	10	8	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
179	五峰鄉	10	9	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
180	橫山鄉	10	10	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
181	尖石鄉	10	11	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
182	北埔鄉	10	12	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
183	峨眉鄉	10	13	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
184	苗栗市	11	1	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
185	苑裡鎮	11	2	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
186	通霄鎮	11	3	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
187	竹南鎮	11	4	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
188	頭份市	11	5	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
189	後龍鎮	11	6	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
190	卓蘭鎮	11	7	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
191	大湖鄉	11	8	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
192	公館鄉	11	9	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
193	銅鑼鄉	11	10	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
194	南庄鄉	11	11	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
195	頭屋鄉	11	12	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
196	三義鄉	11	13	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
197	西湖鄉	11	14	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
198	造橋鄉	11	15	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
199	三灣鄉	11	16	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
200	獅潭鄉	11	17	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
201	泰安鄉	11	18	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
202	彰化市	12	1	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
203	鹿港鎮	12	2	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
204	和美鎮	12	3	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
205	線西鄉	12	4	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
206	伸港鄉	12	5	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
207	福興鄉	12	6	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
208	秀水鄉	12	7	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
209	花壇鄉	12	8	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
210	芬園鄉	12	9	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
211	員林市	12	10	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
212	溪湖鎮	12	11	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
213	田中鎮	12	12	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
214	大村鄉	12	13	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
215	埔鹽鄉	12	14	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
216	埔心鄉	12	15	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
217	永靖鄉	12	16	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
218	社頭鄉	12	17	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
219	二水鄉	12	18	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
220	北斗鎮	12	19	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
221	二林鎮	12	20	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
222	田尾鄉	12	21	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
223	埤頭鄉	12	22	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
224	芳苑鄉	12	23	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
225	大城鄉	12	24	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
226	竹塘鄉	12	25	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
227	溪州鄉	12	26	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
228	南投市	13	1	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
229	中寮鄉	13	2	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
230	草屯鎮	13	3	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
231	國姓鄉	13	4	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
232	埔里鎮	13	5	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
233	仁愛鄉	13	6	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
234	名間鄉	13	7	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
235	集集鎮	13	8	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
236	水里鄉	13	9	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
237	魚池鄉	13	10	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
238	信義鄉	13	11	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
239	竹山鎮	13	12	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
240	鹿谷鄉	13	13	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
241	斗南鎮	14	1	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
242	大埤鄉	14	2	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
243	虎尾鎮	14	3	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
244	土庫鎮	14	4	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
245	褒忠鄉	14	5	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
246	東勢鄉	14	6	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
247	台西鄉	14	7	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
248	崙背鄉	14	8	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
249	麥寮鄉	14	9	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
250	斗六市	14	10	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
251	林內鄉	14	11	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
252	古坑鄉	14	12	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
253	莿桐鄉	14	13	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
254	西螺鎮	14	14	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
255	二崙鄉	14	15	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
256	北港鎮	14	16	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
257	水林鄉	14	17	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
258	口湖鄉	14	18	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
259	四湖鄉	14	19	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
260	元長鄉	14	20	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
261	太保市	15	1	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
262	朴子市	15	2	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
263	布袋鎮	15	3	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
264	大林鎮	15	4	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
265	民雄鄉	15	5	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
266	溪口鄉	15	6	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
267	新港鄉	15	7	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
268	六腳鄉	15	8	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
269	東石鄉	15	9	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
270	義竹鄉	15	10	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
271	鹿草鄉	15	11	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
272	水上鄉	15	12	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
273	中埔鄉	15	13	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
274	竹崎鄉	15	14	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
275	梅山鄉	15	15	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
276	番路鄉	15	16	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
277	大埔鄉	15	17	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
278	阿里山鄉	15	18	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
279	屏東市	16	1	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
280	三地門鄉	16	2	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
281	霧台鄉	16	3	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
282	瑪家鄉	16	4	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
283	九如鄉	16	5	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
284	里港鄉	16	6	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
285	高樹鄉	16	7	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
286	鹽埔鄉	16	8	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
287	長治鄉	16	9	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
288	麟洛鄉	16	10	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
289	竹田鄉	16	11	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
290	內埔鄉	16	12	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
291	萬丹鄉	16	13	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
292	潮州鎮	16	14	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
293	泰武鄉	16	15	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
294	來義鄉	16	16	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
295	萬巒鄉	16	17	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
296	崁頂鄉	16	18	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
297	新埤鄉	16	19	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
298	南州鄉	16	20	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
299	林邊鄉	16	21	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
300	東港鎮	16	22	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
301	琉球鄉	16	23	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
302	佳冬鄉	16	24	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
303	新園鄉	16	25	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
304	枋寮鄉	16	26	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
305	枋山鄉	16	27	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
306	春日鄉	16	28	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
307	獅子鄉	16	29	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
308	車城鄉	16	30	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
309	牡丹鄉	16	31	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
310	恆春鎮	16	32	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
311	滿州鄉	16	33	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
312	宜蘭市	17	1	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
313	頭城鎮	17	2	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
314	礁溪鄉	17	3	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
315	壯圍鄉	17	4	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
316	員山鄉	17	5	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
317	羅東鎮	17	6	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
318	三星鄉	17	7	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
319	大同鄉	17	8	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
320	五結鄉	17	9	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
321	冬山鄉	17	10	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
322	蘇澳鎮	17	11	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
323	南澳鄉	17	12	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
324	花蓮市	18	1	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
325	新城鄉	18	2	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
326	秀林鄉	18	3	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
327	吉安鄉	18	4	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
328	壽豐鄉	18	5	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
329	鳳林鎮	18	6	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
330	光復鄉	18	7	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
331	豐濱鄉	18	8	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
332	瑞穗鄉	18	9	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
333	萬榮鄉	18	10	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
334	玉里鎮	18	11	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
335	卓溪鄉	18	12	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
336	富里鄉	18	13	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
337	台東市	19	1	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
338	成功鎮	19	2	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
339	關山鎮	19	3	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
340	卑南鄉	19	4	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
341	鹿野鄉	19	5	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
342	池上鄉	19	6	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
343	東河鄉	19	7	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
344	長濱鄉	19	8	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
345	太麻里鄉	19	9	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
346	大武鄉	19	10	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
347	綠島鄉	19	11	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
348	海端鄉	19	12	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
349	延平鄉	19	13	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
350	金峰鄉	19	14	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
351	達仁鄉	19	15	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
352	蘭嶼鄉	19	16	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
353	馬公市	20	1	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
354	西嶼鄉	20	2	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
355	望安鄉	20	3	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
356	七美鄉	20	4	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
357	白沙鄉	20	5	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
358	湖西鄉	20	6	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
359	金城鎮	21	1	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
360	金湖鎮	21	2	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
361	金沙鎮	21	3	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
362	金寧鄉	21	4	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
363	烈嶼鄉	21	5	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
364	烏坵鄉	21	6	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
365	南竿鄉	22	1	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
366	北竿鄉	22	2	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
367	莒光鄉	22	3	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
368	東引鄉	22	4	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
\.


--
-- TOC entry 3597 (class 0 OID 16401)
-- Dependencies: 223
-- Data for Name: incdbcountriestbl; Type: TABLE DATA; Schema: incd; Owner: postgres
--

COPY incd.incdbcountriestbl (country_id, country_name, seq, create_date, create_time, create_username, modify_date, modify_time, modify_username, isdc, dc_date, dc_time, dc_username) FROM stdin;
199	Saint Lucia	1	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
1	Afghanistan	2	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
2	Albania	3	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
3	Algeria	4	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
4	American Samoa	5	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
5	Andorra	6	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
6	Angola	7	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
7	Anguilla	8	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
8	Antarctica	9	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
9	Antigua And Barbuda	10	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
10	Argentina	11	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
11	Armenia	12	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
12	Aruba	13	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
14	Australia	14	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
15	Austria	15	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
16	Azerbaijan	16	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
17	Bahrain	17	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
19	Bangladesh	18	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
20	Barbados	19	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
22	Belarus	20	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
23	Belgium	21	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
24	Belize	22	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
25	Benin	23	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
26	Bermuda	24	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
27	Bhutan	25	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
28	Bolivia	26	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
29	Bosnia And Herzegovina	27	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
30	Botswana	28	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
31	Bouvet Island	29	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
32	Brazil	30	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
33	British Indian Ocean Territories	31	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
34	British Virgin Islands	32	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
35	Brunei	33	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
36	Bulgaria	34	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
37	Burkina Faso	35	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
38	Myanmar	36	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
39	Burundi	37	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
40	Cambodia	38	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
41	Cameroon	39	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
42	Canada	40	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
43	Cape Verde	41	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
44	Cayman Islands	42	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
45	Central African Republic	43	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
46	Chad	44	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
47	Chile	45	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
48	China	46	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
49	Christmas Island	47	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
51	Cocos (Keeling) Islands	48	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
52	Colombia	49	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
53	Comoros	50	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
54	Congo	51	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
55	Cook Islands	52	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
57	Costa Rica	53	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
58	Cote D’Ivoire	54	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
59	Croatia	55	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
60	Cuba	56	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
61	Cyprus	57	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
62	Czech Republic	58	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
63	Denmark	59	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
64	Djibouti	60	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
65	Dominica	61	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
66	Dominican Republic	62	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
67	Ecuador	63	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
68	Egypt	64	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
69	El Salvador	65	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
70	Equatorial Guinea	66	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
71	Eritrea	67	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
72	Estonia	68	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
73	Ethiopia	69	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
75	Falkland Islands (Islas Malvinas)	70	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
76	Faroe Islands	71	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
77	Fiji	72	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
78	Finland	73	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
79	France	74	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
80	French Guiana	75	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
81	French Polynesia	76	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
82	French Southern and Antarctic Lands	77	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
83	Gabon	78	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
84	Palestinian Territory, Occupied	79	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
85	Georgia	80	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
86	Germany	81	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
87	Ghana	82	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
88	Gibraltar	83	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
90	Greece	84	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
91	Greenland	85	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
92	Grenada	86	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
93	Guadeloupe	87	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
94	Guam	88	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
95	Guatemala	89	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
96	Guernsey	90	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
97	Guinea	91	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
98	Guinea-Bissau	92	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
99	Guyana	93	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
100	Haiti	94	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
101	Heard Island and McDonald Islands	95	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
102	Holy See (Vatican City)	96	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
103	Honduras	97	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
104	Hong Kong	98	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
106	Hungary	99	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
107	Iceland	100	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
108	India	101	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
109	Indonesia	102	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
110	Iran	103	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
111	Iraq	104	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
112	Ireland	105	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
113	Israel	106	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
114	Italy	107	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
115	Jamaica	108	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
117	Japan	109	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
119	Jersey	110	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
121	Jordan	111	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
123	Kazakstan	112	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
124	Kenya	113	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
126	Kiribati	114	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
127	Korea, North	115	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
128	Korea, South	116	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
129	Kuwait	117	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
130	Kyrgyzstan	118	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
131	Laos	119	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
132	Latvia	120	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
133	Lebanon	121	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
134	Lesotho	122	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
135	Liberia	123	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
136	Libya	124	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
137	Liechtenstein	125	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
138	Lithuania	126	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
139	Luxembourg	127	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
140	Macau	128	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
141	Macedonia, The Former Yugoslavia	129	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
142	Madagascar	130	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
143	Malawi	131	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
144	Malaysia	132	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
145	Maldives	133	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
146	Mali	134	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
147	Malta	135	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
148	Man, Isle Of	136	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
149	Marshall Islands	137	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
150	Martinique	138	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
151	Mauritania	139	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
152	Mauritius	140	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
153	Mayotte	141	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
154	Mexico	142	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
155	Micronesia, Federated States	143	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
157	Moldova	144	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
158	Monaco	145	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
159	Mongolia	146	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
160	Montserrat	147	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
161	Morocco	148	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
162	Mozambique	149	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
163	Namibia	150	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
164	Nauru	151	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
166	Nepal	152	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
167	Netherlands	153	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
168	Netherlands Antilles	154	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
169	New Caledonia	155	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
170	New Zealand	156	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
171	Nicaragua	157	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
172	Niger	158	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
173	Nigeria	159	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
174	Niue	160	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
175	Norfolk Island	161	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
176	Northern Mariana Islands	162	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
177	Norway	163	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
178	Oman	164	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
179	Pakistan	165	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
180	Palau	166	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
182	Panama	167	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
183	Papua New Guinea	168	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
185	Paraguay	169	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
186	Peru	170	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
187	Philippines	171	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
188	Pitcairn Islands	172	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
189	Poland	173	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
190	Portugal	174	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
191	Puerto Rico	175	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
192	Qatar	176	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
193	Reunion	177	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
194	Romania	178	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
195	Russia	179	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
196	Rwanda	180	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
197	Saint Helena	181	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
198	Saint Kitts And Nevis	182	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
200	Saint Pierre And Miquelon	183	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
201	Saint Vincent and the Grenadines	184	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
202	San Marino	185	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
203	Sao Tome And Principe	186	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
204	Saudi Arabia	187	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
205	Senegal	188	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
206	Serbia	189	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
207	Seychelles	190	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
208	Sierra Leone	191	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
209	Singapore	192	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
210	Slovakia	193	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
211	Slovenia	194	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
212	Solomon Islands	195	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
213	Somalia	196	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
214	South Africa	197	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
215	South Georgia	198	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
216	Spain	199	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
218	Sri Lanka	200	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
219	Sudan	201	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
220	Suriname	202	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
221	Svalbard and Jan Mayen	203	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
222	Swaziland	204	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
223	Sweden	205	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
224	Switzerland	206	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
225	Syria	207	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
226	Taiwan	208	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
227	Tajikistan	209	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
228	Tanzania	210	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
229	Thailand	211	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
230	The Bahamas	212	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
231	The Gambia	213	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
232	Togo	214	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
233	Tokelau	215	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
234	Tonga	216	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
235	Trinidad And Tobago	217	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
237	Tunisia	218	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
238	Turkey	219	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
239	Turkmenistan	220	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
240	Turks And Caicos Islands	221	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
241	Tuvalu	222	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
242	Uganda	223	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
243	Ukraine	224	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
244	United Arab Emirates	225	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
245	United Kingdom	226	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
247	Uruguay	227	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
248	Uzbekistan	228	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
249	Vanuatu	229	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
250	Venezuela	230	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
251	Vietnam	231	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
252	Virgin Islands	232	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
254	Wallis And Futuna	233	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
256	Western Sahara	234	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
257	Western Samoa	235	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
258	Yemen	236	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
259	The Democratic Republic of the Congo	237	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
260	Zambia	238	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
261	Zimbabwe	239	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
262	United States Of America	240	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
263	Unknown	241	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
264	CuraU+00C3§ao	242	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
265	Bonaire, Saint Eustatius and Saba	243	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
266	Montenegro	244	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
267	United States Minor Outlying Islands	245	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
268	Saint Martin	246	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
\.


--
-- TOC entry 3598 (class 0 OID 16405)
-- Dependencies: 224
-- Data for Name: incdbdashboardbasictbl; Type: TABLE DATA; Schema: incd; Owner: postgres
--

COPY incd.incdbdashboardbasictbl (dashboard_no, dashboard_name, dashboard_level, dashboard_parent, seq, group_seq, create_date, create_time, create_username, modify_date, modify_time, modify_username, isdc, dc_date, dc_time, dc_username) FROM stdin;
1	Screening	1		1	1	20240813	150000	sys	20240813	150000	sys	N	\N	\N	\N
2	Numbers of health screening	2		1	1	20240813	150000	sys	20240813	150000	sys	N	\N	\N	\N
3	Numbers of overweight (BMI: 25 - 29.9) 	2		2	1	20240813	150000	sys	20240813	150000	sys	N	\N	\N	\N
4	Numbers of obese (BMI: >30)	2		3	1	20240813	150000	sys	20240813	150000	sys	N	\N	\N	\N
5	Numbers of CVD high risk (Risk score >= 30)	2		4	1	20240813	150000	sys	20240813	150000	sys	N	\N	\N	\N
6	Numbers of Diabetes high risk (Findrisc score more than 12)	2		5	1	20240813	150000	sys	20240813	150000	sys	N	\N	\N	\N
7	Diabetes	1		2	2	20240813	150000	sys	20240813	150000	sys	N	\N	\N	\N
8	Number of clients with FBS <= 126mg/dl	2		1	2	20240813	150000	sys	20240813	150000	sys	N	\N	\N	\N
9	Number of clients with RBS <= 200 mg/dl	2		2	2	20240813	150000	sys	20240813	150000	sys	N	\N	\N	\N
10	Number of HbA1c done	2		3	2	20240813	150000	sys	20240813	150000	sys	N	\N	\N	\N
11	Number of clients with HbA1c < 7%	2		4	2	20240813	150000	sys	20240813	150000	sys	N	\N	\N	\N
12	Number of clients referred 	2		5	2	20240813	150000	sys	20240813	150000	sys	N	\N	\N	\N
13	Hypertension	1		3	3	20240813	150000	sys	20240813	150000	sys	N	\N	\N	\N
14	Number of clients with Blood Pressure >130/90 mg/Hg	2		1	3	20240813	150000	sys	20240813	150000	sys	N	\N	\N	\N
15	Number of clients with systolic pressure >130 mg/Hg	2		2	3	20240813	150000	sys	20240813	150000	sys	N	\N	\N	\N
16	Number of clients with diastolic blood pressure >90 mg/Hg 	2		3	3	20240813	150000	sys	20240813	150000	sys	N	\N	\N	\N
\.


--
-- TOC entry 3599 (class 0 OID 16412)
-- Dependencies: 225
-- Data for Name: incdbdistricttbl; Type: TABLE DATA; Schema: incd; Owner: postgres
--

COPY incd.incdbdistricttbl (district_id, district_name, seq, create_date, create_time, create_username, modify_date, modify_time, modify_username, isdc, dc_date, dc_time, dc_username) FROM stdin;
1	台北市	1	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
2	新北市	2	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
3	桃園市	3	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
4	台中市	4	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
5	台南市	5	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
6	高雄市	6	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
7	基隆市	7	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
8	新竹市	8	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
9	嘉義市	9	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
10	新竹縣	10	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
11	苗栗縣	11	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
12	彰化縣	12	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
13	南投縣	13	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
14	雲林縣	14	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
15	嘉義縣	15	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
16	屏東縣	16	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
17	宜蘭縣	17	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
18	花蓮縣	18	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
19	台東縣	19	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
20	澎湖縣	20	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
21	金門縣	21	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
22	連江縣	22	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
\.


--
-- TOC entry 3600 (class 0 OID 16420)
-- Dependencies: 226
-- Data for Name: incdbfacilitiestbl; Type: TABLE DATA; Schema: incd; Owner: postgres
--

COPY incd.incdbfacilitiestbl (facility_id, facility_name, facility_code, health_region_id, health_region, seq, create_date, create_time, create_userno, modify_date, modify_time, modify_username, isdc, dc_date, dc_time, dc_userno) FROM stdin;
15	Anse La Raye Wellness Center	ANWC	7	7	1	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
12	Babonneau Wellness Center	BWC	2	2	2	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
35	Belle Vue Wellness Center	BVWC	5	5	3	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
7	Bexon Wellness Center	BXWC	8	8B	4	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
27	Canaries Wellness Center	CANW	7	7	5	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
4	Castries Wellness Center	CAWC	8	8A	6	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
54	Central Procurement	CPU			7	20240719	120000	sys	20240719	120000	sys	Y	\N	\N	\N
10	Ciceron Wellness Center	CRWC	8	8B	8	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
31	Delcer Wellness Center	DWC	6	6	9	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
18	Dennery Hospital	DEN	3	3	10	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
24	Desruisseaux Wellness Center	DXWC	4	4	11	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
9	Entrepot Wellness Center	ENWC	8	8B	12	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
29	Etangs Wellness Center	EWC	6	6	13	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
86	Field Operations	FOPS			14	20240719	120000	sys	20240719	120000	sys	Y	\N	\N	\N
13	Fond Assau Wellness center	FAWC	2	2	15	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
28	Fond St Jacques Wellness Center	FJWC	6	6	16	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
36	Grace Wellness Center	GO	5	5	17	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
2	Grand Riviere Wellness Center	GRV	1	1	18	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
1	Gros Islet Polyclinic	GPC	1	1	19	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
17	Jacmel Wellness Center	JWC	7	7	20	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
5	La Clery Wellness Center	LCWC	8	8A	21	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
16	La Croix Maingot Wellness Center	LMWC	7	7	22	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
30	La Fargue Wellness Center	LFWC	6	6	23	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
50	La Guerre Wellness Center	LGWC	2	2	24	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
19	La Ressource Wellness Center	LRWC	3	3	25	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
33	Laborie Wellness Center	LWC	5	5	26	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
21	Micoud Wellness Center	MIWC	4	4	27	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
23	Mon Repos Wellness Center	MRWC	4	4	28	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
3	Monchy Wellness Centre	MWC	1	1	29	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
26	Mongouge Wellness Center	MGWC	6	6	30	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
90	Private Clinic	PCLI			31	20240719	120000	sys	20240719	120000	sys	Y	\N	\N	\N
20	Richfond Wellness Center	RFWC	3	3	32	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
34	Saltibus Wellness Center	SWC	5	5	33	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
25	Soufriere Hospital	SH	6	6	34	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
6	Ti Rocher (Castries) Wellness Center	TRWC	8	8B	35	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
22	Ti Rocher (Micoud) Wellness Center	TMWC	4	4	36	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
14	Vanard Wellness Center	VWC	7	7	37	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
32	Vieux Fort Wellness Center	VFWC	5	5	38	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
\.


--
-- TOC entry 3601 (class 0 OID 16424)
-- Dependencies: 227
-- Data for Name: incdbjobstbl; Type: TABLE DATA; Schema: incd; Owner: postgres
--

COPY incd.incdbjobstbl (job_id, job_name, seq, create_date, create_time, create_username, modify_date, modify_time, modify_username, isdc, dc_date, dc_time, dc_username) FROM stdin;
50015	Acting Chief Pharmacist	1	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
50012	Assistant PNO	2	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
50023	Assistant SMO	3	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
50042	Biostatistician	4	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
50049	Central Procurement Storekeeper	5	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
50001	Chief Medical Officer (CMO)	6	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
50033	Chief Nutritionist	7	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
50014	Chief Pharmacist	8	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
50003	CMO/SMO Secretary	9	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
50009	Community Health Aide (CHA)	10	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
50008	Community Health Nurse (CHN)	11	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
50050	Community Mental Health Aid	12	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
50045	Community Mental Health Nurse	13	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
50067	Community Paediatrician	14	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
50054	Community Psychiatric Social Worker	15	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
20004	Consultant (Medical)	16	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
20048	Consultant A & E	17	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
50053	Covid 19 Vaccinator	18	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
50047	Data Entry Clerk	19	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
50040	Dental Assistant	20	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
50038	Dental Hygenist	21	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
50039	Dental Therapist	22	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
50037	Dentist	23	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
50035	Dietitian	24	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
50004	District Medical Officer (DMO)	25	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
20003	Doctor	26	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
50024	Emergency Technician (EMT)	27	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
50041	Epidemiologist	28	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
20006	Executive Director	29	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
50011	Family Nurse Practitioner (FNP)	30	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
50034	Field Nutrition Officer	31	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
50031	Gynecologist	32	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
50010	Health Centre Attendant (HCA)	33	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
20031	House Officer	34	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
50061	Lab Superintendent	35	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
50027	Laboratory Technicians (LT)	36	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
20005	Medical Director	37	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
50062	Medical Lab Assistant (MLA)	38	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
50017	Medical Specialist	39	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
50043	Medical Surveillance Officer	40	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
165004	Monitoring and Evaluation Officer	41	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
50046	Monitoring and Evaluation Officer	42	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
50059	Nephrologist	43	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
50019	Nutritionist (N)	44	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
50030	Ophthalmologist	45	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
50066	Pathologist	46	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
50018	Pharmacist	47	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
50020	Pharmacy Technician	48	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
50060	Phlebotomist	49	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
50006	PNO Secretary/Clerk	50	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
50032	Podiatrist	51	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
50069	Polyclinic Accountant	52	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
50056	Polyclinic Administrator	53	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
50068	Polyclinic Assistant Accountant	54	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
50057	Polyclinic Executive Officer	55	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
50005	Principal Nursing Officer (PNO)	56	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
50052	Private Pediatric Clerk	57	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
50051	Private Pediatrician	58	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
50065	Procurement Officer 1	59	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
50064	Procurement Officer 2	60	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
50063	Procurement Officer 3	61	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
50021	Psychiatric Nurse Practitioner (PNP)	62	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
50055	Psychotherapist	63	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
50007	Public Health Nursing Supervisor (PHNS)	64	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
20001	Records Clerk	65	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
50013	Records Clerk	66	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
50025	Registered Nurse (RN)	67	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
50026	Registered Nurse Assistant (RNA)	68	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
50048	Research Officer	69	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
50036	Senior Dental Surgeon	70	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
50002	Senior Medical Officer (SMO)	71	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
50016	Sessional DMO	72	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
50058	Social Worker	73	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
50022	Staff Nurse	74	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
50044	Statistical Assistant	75	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
20002	Statistical Assistant 1	76	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
165001	Volunteer Nurse	77	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
50028	Volunteer Nurse (VN)	78	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
\.


--
-- TOC entry 3602 (class 0 OID 16428)
-- Dependencies: 228
-- Data for Name: incdbmunicipalitiestbl; Type: TABLE DATA; Schema: incd; Owner: postgres
--

COPY incd.incdbmunicipalitiestbl (municipality_id, m_c_name, t_d_id, t_d_name, facility_id, health_region_id, health_region, wc_name, wc_code, sequence, create_date, create_time, create_username, modify_date, modify_time, modify_username, isdc, dc_date, dc_time, dc_username) FROM stdin;
71	ACTIVE HILL	3	CASTRIES	5	8	8A	La Clery Wellness Center	LCL	1	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
83	AGARD LANDS	3	CASTRIES	4	8	8A	Castries Wellness Center	CAS	2	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
56	ALMONDALE	3	CASTRIES	12	2	2	Babonneau Wellness Center	BAB	3	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
251	AMERIC	6	GROS ISLET	50	2	2	La Guerre Wellness Center	LAG	4	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
374	ANBRE	8	MICOUD	21	4	4	Micoud Wellness Center	MIC	5	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
342	ANNUS	7	LABORIE	33	5	5	Laborie Wellness Center	LAB	6	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
201	ANSE CANOT	5	DENNERY	18	3	3	Dennery Hospital	DEN	7	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
443	ANSE CHASTANET	9	SOUFRIERE	25	6	6	Soufriere Hospital	SOU	8	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
190	ANSE COCHON	2	CANARIES	27	7	7	Canaries Wellness Center	CAN	9	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
510	ANSE DE SABLES/BEANE FIELD	10	VIEUX-FORT	32	5	5	Vieux Fort Wellness Center	VFO	10	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
191	ANSE GALET	2	CANARIES	27	7	7	Canaries Wellness Center	CAN	11	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
375	ANSE GER	8	MICOUD	24	4	4	Desruisseaux Wellness Center	DES	12	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
192	ANSE LA VERDUE	2	CANARIES	27	7	7	Canaries Wellness Center	CAN	13	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
202	ATHENS	5	DENNERY	18	3	3	Dennery Hospital	DEN	14	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
203	AU LEON	5	DENNERY	19	3	3	La Ressource Wellness Center	LAR	15	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
1	AU TABOR	1	ANSE LA RAYE	15	7	7	Anse La Raye Wellness Center	ALR	16	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
2	AU TABOR HILL	1	ANSE LA RAYE	15	7	7	Anse La Raye Wellness Center	ALR	17	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
506	AUGIER	10	VIEUX-FORT	32	5	5	Vieux Fort Wellness Center	VFO	18	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
57	AURENDEL HILL	3	CASTRIES	9	8	8B	Entrepot Wellness Center	ENT	19	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
100	BABONNEAU PROPER	3	CASTRIES	12	2	2	Babonneau Wellness Center	BAB	20	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
58	BAGATELLE	3	CASTRIES	9	8	8B	Entrepot Wellness Center	ENT	21	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
111	BALATA	3	CASTRIES	12	2	2	Babonneau Wellness Center	BAB	22	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
344	BALCA	7	LABORIE	34	5	5	Saltibus Wellness Center	SAL	23	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
346	BALEMBOUCHE	7	LABORIE	33	5	5	Laborie Wellness Center	LAB	24	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
28	BANANNES BAY	3	CASTRIES	4	8	8A	Castries Wellness Center	CAS	25	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
347	BANSE	7	LABORIE	33	5	5	Laborie Wellness Center	LAB	26	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
204	BARA BARA	5	DENNERY	19	3	3	La Ressource Wellness Center	LAR	27	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
29	BARNARD HILL	3	CASTRIES	4	8	8A	Castries Wellness Center	CAS	28	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
484	BARON’S DRIVE/COIN DE L’ANSE	9	SOUFRIERE	25	6	6	Soufriere Hospital	SOU	29	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
205	BARRE DE L’ISLE	5	DENNERY	20	3	3	Richfond Wellness Center	RIC	30	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
113	BARRE DENIS	3	CASTRIES	16	7	7	La Croix Maingot Wellness Center	LCM	31	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
140	BARRE DUCHAUSSEE	3	CASTRIES	16	7	7	La Croix Maingot Wellness Center	LCM	32	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
141	BARRE ST JOSEPH	3	CASTRIES	16	7	7	La Croix Maingot Wellness Center	LCM	33	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
206	BAZILE	5	DENNERY	18	3	3	Dennery Hospital	DEN	34	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
509	BEANE FIELD	10	VIEUX-FORT	32	5	5	Vieux Fort Wellness Center	VFO	35	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
376	BEAUCHAMP	8	MICOUD	22	4	4	Ti Rocher (Micoud) Wellness Center	TRM	36	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
253	BEAUSEJOUR	6	GROS ISLET	1	1	1	Gros Islet Polyclinic	GRO	37	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
511	BEAUSEJOUR	10	VIEUX-FORT	32	5	5	Vieux Fort Wellness Center	VFO	38	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
254	BEAUSEJOUR/FOSTIN’S DEVELOPMENT	6	GROS ISLET	1	1	1	Gros Islet Polyclinic	GRO	39	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
444	BEAUSEJOUR/MYERS BRIDGE	9	SOUFRIERE	29	6	6	Etangs Wellness Center	ETA	40	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
255	BEAUSEJOUR/NDC	6	GROS ISLET	1	1	1	Gros Islet Polyclinic	GRO	41	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
146	BELAIR	3	CASTRIES	14	7	7	Vanard Wellness Center	VAN	42	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
445	BELFOND	9	SOUFRIERE	29	6	6	Etangs Wellness Center	ETA	43	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
30	BELLA ROSA	3	CASTRIES	4	8	8A	Castries Wellness Center	CAS	44	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
256	BELLA ROSA	6	GROS ISLET	1	1	1	Gros Islet Polyclinic	GRO	45	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
446	BELLE PLAIN	9	SOUFRIERE	29	6	6	Etangs Wellness Center	ETA	46	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
151	BELLE VUE	4	CHOISEUL	26	6	6	Mongouge Wellness Center	MOG	47	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
338	BELLE VUE	6	GROS ISLET	1	1	1	Gros Islet Polyclinic	GRO	48	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
501	BELLE VUE	10	VIEUX-FORT	35	5	5	Belle Vue Wellness Center	BEV	49	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
339	BELLE VUE ESTATE	6	GROS ISLET	1	1	1	Gros Islet Polyclinic	GRO	50	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
208	BELMONT	5	DENNERY	19	3	3	La Ressource Wellness Center	LAR	51	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
193	BELVEDERE	2	CANARIES	27	7	7	Canaries Wellness Center	CAN	52	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
447	BELVEDERE	9	SOUFRIERE	28	6	6	Fond St Jacques Wellness Center	FSJ	53	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
112	BEXON	3	CASTRIES	7	8	8B	Bexon Wellness Center	BEX	54	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
343	BEYAR	7	LABORIE	33	5	5	Laborie Wellness Center	LAB	55	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
60	BISHOP’S GAP/GHIRAWOO ROAD	3	CASTRIES	9	8	8B	Entrepot Wellness Center	ENT	56	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
59	BISSEE	3	CASTRIES	5	8	8A	La Clery Wellness Center	LCL	57	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
512	BLACK BAY	10	VIEUX-FORT	32	5	5	Vieux Fort Wellness Center	VFO	58	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
78	BLACK MALLET	3	CASTRIES	9	8	8B	Entrepot Wellness Center	ENT	59	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
378	BLANCHARD	8	MICOUD	24	4	4	Desruisseaux Wellness Center	DES	60	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
61	BOCAGE	3	CASTRIES	9	8	8B	Entrepot Wellness Center	ENT	61	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
257	BOGUIS	6	GROS ISLET	50	2	2	La Guerre Wellness Center	LAG	62	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
258	BOGUIS/DESA BLOND	6	GROS ISLET	12	2	2	Babonneau Wellness Center	BAB	63	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
433	BOIS CANOT	8	MICOUD	21	4	4	Micoud Wellness Center	MIC	64	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
31	BOIS CATCHET	3	CASTRIES	4	8	8A	Castries Wellness Center	CAS	65	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
3	BOIS D’INDE	1	ANSE LA RAYE	17	7	7	Jacmel Wellness Center	JAC	66	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
153	BOIS D’INDE	4	CHOISEUL	31	6	6	Delcer Wellness Center	DEL	67	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
448	BOIS D’INDE	9	SOUFRIERE	28	6	6	Fond St Jacques Wellness Center	FSJ	68	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
259	BOIS D’ORANGE	6	GROS ISLET	1	1	1	Gros Islet Polyclinic	GRO	69	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
260	BOIS D’ORANGE/TROUYA	6	GROS ISLET	1	1	1	Gros Islet Polyclinic	GRO	70	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
209	BOIS JOLI	5	DENNERY	18	3	3	Dennery Hospital	DEN	71	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
84	BOIS PATAT	3	CASTRIES	4	8	8A	Castries Wellness Center	CAS	72	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
350	BONGALO	7	LABORIE	33	5	5	Laborie Wellness Center	LAB	73	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
261	BONNETERRE	6	GROS ISLET	1	1	1	Gros Islet Polyclinic	GRO	74	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
262	BONNETERRE GARDENS	6	GROS ISLET	1	1	1	Gros Islet Polyclinic	GRO	75	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
249	BORDELAIS	5	DENNERY	18	3	3	Dennery Hospital	DEN	76	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
210	BOSQUET D’OR	5	DENNERY	18	3	3	Dennery Hospital	DEN	77	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
449	BOUTON	9	SOUFRIERE	25	6	6	Soufriere Hospital	SOU	78	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
539	BRUCEVILLE/SHANTY TOWN	10	VIEUX-FORT	32	5	5	Vieux Fort Wellness Center	VFO	79	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
101	CABICHE/BABONNEAU	3	CASTRIES	12	2	2	Babonneau Wellness Center	BAB	80	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
546	CACOA	10	VIEUX-FORT	32	5	5	Vieux Fort Wellness Center	VFO	81	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
102	CACOA/BABONNEAU	3	CASTRIES	13	2	2	Fond Assau Wellness center	FAS	82	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
154	CAFFIERE	4	CHOISEUL	30	6	6	La Fargue Wellness Center	LAF	83	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
15	CAICO/MILLET	1	ANSE LA RAYE	14	7	7	Vanard Wellness Center	VAN	84	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
263	CAILLE DES	6	GROS ISLET	12	2	2	Babonneau Wellness Center	BAB	85	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
32	CALVARY	3	CASTRIES	4	8	8A	Castries Wellness Center	CAS	86	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
450	CALVARY/CALVAIRE	9	SOUFRIERE	25	6	6	Soufriere Hospital	SOU	87	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
384	CALYPSO	8	MICOUD	22	4	4	Ti Rocher (Micoud) Wellness Center	TRM	88	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
385	CANELLES	8	MICOUD	21	4	4	Micoud Wellness Center	MIC	89	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
513	CANTONEMENT	10	VIEUX-FORT	32	5	5	Vieux Fort Wellness Center	VFO	90	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
265	CAP ESTATE	6	GROS ISLET	1	1	1	Gros Islet Polyclinic	GRO	91	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
266	CAP ESTATE/ANSE DU CAP	6	GROS ISLET	1	1	1	Gros Islet Polyclinic	GRO	92	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
274	CAP ESTATE/BECUNE PARK	6	GROS ISLET	1	1	1	Gros Islet Polyclinic	GRO	93	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
275	CAP ESTATE/BECUNE POINT	6	GROS ISLET	1	1	1	Gros Islet Polyclinic	GRO	94	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
271	CAP ESTATE/CARIBBEAN PARK	6	GROS ISLET	1	1	1	Gros Islet Polyclinic	GRO	95	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
273	CAP ESTATE/GOLF PARK	6	GROS ISLET	1	1	1	Gros Islet Polyclinic	GRO	96	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
268	CAP ESTATE/LOWER SALINE POINT	6	GROS ISLET	1	1	1	Gros Islet Polyclinic	GRO	97	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
270	CAP ESTATE/MON DU CAP	6	GROS ISLET	1	1	1	Gros Islet Polyclinic	GRO	98	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
272	CAP ESTATE/RANCH SITE	6	GROS ISLET	1	1	1	Gros Islet Polyclinic	GRO	99	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
267	CAP ESTATE/SADDLE BACK	6	GROS ISLET	1	1	1	Gros Islet Polyclinic	GRO	100	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
269	CAP ESTATE/UPPER SALINE POINT	6	GROS ISLET	1	1	1	Gros Islet Polyclinic	GRO	101	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
97	CAPITAL HILL	3	CASTRIES	10	8	8B	Ciceron Wellness Center	CIC	102	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
62	CARELLIE	3	CASTRIES	4	8	8A	Castries Wellness Center	CAS	103	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
514	CARIERRE	10	VIEUX-FORT	21	4	4	Micoud Wellness Center	MIC	104	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
386	CARRIERE	8	MICOUD	36	5	5	Grace Wellness Center	GCE	105	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
276	CAS EN BAS	6	GROS ISLET	1	1	1	Gros Islet Polyclinic	GRO	106	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
515	CATIN	10	VIEUX-FORT	32	5	5	Vieux Fort Wellness Center	VFO	107	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
377	CATTER BEAUFOND	8	MICOUD	21	4	4	Micoud Wellness Center	MIC	108	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
264	CAYE MANJE’	6	GROS ISLET	3	1	1	Monchy Wellness Centre	MON	109	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
387	CAZUCA	8	MICOUD	21	4	4	Micoud Wellness Center	MIC	110	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
33	CEDARS	3	CASTRIES	9	8	8B	Entrepot Wellness Center	ENT	111	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
166	CEDARS/CHU TIGRE	4	CHOISEUL	30	6	6	La Fargue Wellness Center	LAF	112	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
494	CENAC	9	SOUFRIERE	25	6	6	Soufriere Hospital	SOU	113	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
194	CHALON	2	CANARIES	27	7	7	Canaries Wellness Center	CAN	114	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
4	CHAMPEN ESTATE	1	ANSE LA RAYE	15	7	7	Anse La Raye Wellness Center	ALR	115	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
72	CHASE GARDENS	3	CASTRIES	4	8	8A	Castries Wellness Center	CAS	116	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
106	CHASSIN/BABONNEAU	3	CASTRIES	13	2	2	Fond Assau Wellness center	FAS	117	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
451	CHATEAU BELAIR	9	SOUFRIERE	29	6	6	Etangs Wellness Center	ETA	118	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
195	CHATIN	2	CANARIES	27	7	7	Canaries Wellness Center	CAN	119	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
379	CHIQUE/BLANCHARD	8	MICOUD	24	4	4	Desruisseaux Wellness Center	DES	120	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
64	CHOC	3	CASTRIES	5	8	8A	La Clery Wellness Center	LCL	121	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
114	CHOPPIN	3	CASTRIES	7	8	8B	Bexon Wellness Center	BEX	122	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
442	CHOUCOMEL	8	MICOUD	22	4	4	Ti Rocher (Micoud) Wellness Center	TRM	123	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
189	CHRISTIAN HILL	4	CHOISEUL	30	6	6	La Fargue Wellness Center	LAF	124	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
65	CICERON	3	CASTRIES	10	8	8B	Ciceron Wellness Center	CIC	125	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
35	CITY	3	CASTRIES	4	8	8A	Castries Wellness Center	CAS	126	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
39	CITY GATE	3	CASTRIES	5	8	8A	La Clery Wellness Center	LCL	127	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
516	COCOA DAN	10	VIEUX-FORT	32	5	5	Vieux Fort Wellness Center	VFO	128	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
452	COLOMBETTE	9	SOUFRIERE	25	6	6	Soufriere Hospital	SOU	129	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
493	COMPAR	9	SOUFRIERE	25	6	6	Soufriere Hospital	SOU	130	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
38	CONWAY	3	CASTRIES	4	8	8A	Castries Wellness Center	CAS	131	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
40	COOLIE TOWN	3	CASTRIES	17	7	7	Jacmel Wellness Center	JAC	132	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
413	COOLIE TOWN	8	MICOUD	23	4	4	Mon Repos Wellness Center	MRP	133	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
517	COOLIE TOWN	10	VIEUX-FORT	36	5	5	Grace Wellness Center	GCE	134	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
277	CORINTH	6	GROS ISLET	2	1	1	Grand Riviere Wellness Center	GRV	135	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
278	CORINTH ESTATE	6	GROS ISLET	2	1	1	Grand Riviere Wellness Center	GRV	136	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
279	CORINTH/LA BEL LAIR	6	GROS ISLET	2	1	1	Grand Riviere Wellness Center	GRV	137	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
67	COUBARIL	3	CASTRIES	10	8	8B	Ciceron Wellness Center	CIC	138	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
470	COUBARIL ESTATE	9	SOUFRIERE	25	6	6	Soufriere Hospital	SOU	139	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
453	CRESSLANDS	9	SOUFRIERE	25	6	6	Soufriere Hospital	SOU	140	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
117	CROWNLANDS/MARC	3	CASTRIES	7	8	8B	Bexon Wellness Center	BEX	141	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
127	CUL DE SAC	3	CASTRIES	16	7	7	La Croix Maingot Wellness Center	LCM	142	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
351	DABAN	7	LABORIE	34	5	5	Saltibus Wellness Center	SAL	143	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
155	DACRETIN	4	CHOISEUL	26	6	6	Mongouge Wellness Center	MOG	144	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
5	DAME DE TRAVERSAY	1	ANSE LA RAYE	14	7	7	Vanard Wellness Center	VAN	145	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
41	DARLING ROAD	3	CASTRIES	4	8	8A	Castries Wellness Center	CAS	146	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
280	DAUPHIN	6	GROS ISLET	3	1	1	Monchy Wellness Centre	MON	147	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
502	DE MAILLY	10	VIEUX-FORT	35	5	5	Belle Vue Wellness Center	BEV	148	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
156	DEBREIUL	4	CHOISEUL	30	6	6	La Fargue Wellness Center	LAF	149	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
130	DEGLOS	3	CASTRIES	6	8	8B	Ti Rocher (Castries) Wellness Center	TRC	150	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
215	DELAIDE	5	DENNERY	20	3	3	Richfond Wellness Center	RIC	151	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
157	DELCER	4	CHOISEUL	31	6	6	Delcer Wellness Center	DEL	152	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
388	DELOMEL	8	MICOUD	24	4	4	Desruisseaux Wellness Center	DES	153	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
211	DENNERY BY PASS	5	DENNERY	18	3	3	Dennery Hospital	DEN	154	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
212	DENNERY BY PASS/GREEN MOUNTAIN	5	DENNERY	18	3	3	Dennery Hospital	DEN	155	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
213	DENNERY BY PASS/ROCKY LANE	5	DENNERY	18	3	3	Dennery Hospital	DEN	156	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
214	DENNERY BY PASS/WHITE ROCK GARDENS	5	DENNERY	18	3	3	Dennery Hospital	DEN	157	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
245	DENNERY VILLAGE	5	DENNERY	18	3	3	Dennery Hospital	DEN	158	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
507	DERIERRE BOIS	10	VIEUX-FORT	32	5	5	Vieux Fort Wellness Center	VFO	159	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
131	DERIERRE FORT/OLD VICTORIA ROAD	3	CASTRIES	10	8	8B	Ciceron Wellness Center	CIC	160	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
518	DERIERRE MORNE	10	VIEUX-FORT	32	5	5	Vieux Fort Wellness Center	VFO	161	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
216	DERNIERE RIVIERE	5	DENNERY	19	3	3	La Ressource Wellness Center	LAR	162	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
219	DERNIERE RIVIERE/FOND MARICIENT	5	DENNERY	19	3	3	La Ressource Wellness Center	LAR	163	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
220	DERNIERE RIVIERE/FOND PETIT	5	DENNERY	19	3	3	La Ressource Wellness Center	LAR	164	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
218	DERNIERE RIVIERE/MARDI GRAS	5	DENNERY	19	3	3	La Ressource Wellness Center	LAR	165	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
217	DERNIERE RIVIERE/MORNE PANACHE	5	DENNERY	20	3	3	Richfond Wellness Center	RIC	166	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
6	DERRIERE DOS	1	ANSE LA RAYE	14	7	7	Vanard Wellness Center	VAN	167	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
7	DERRIERE LAGOON	1	ANSE LA RAYE	17	7	7	Jacmel Wellness Center	JAC	168	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
158	DERRIERE MORNE	4	CHOISEUL	31	6	6	Delcer Wellness Center	DEL	169	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
281	DES BARRAS	6	GROS ISLET	12	2	2	Babonneau Wellness Center	BAB	170	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
282	DES BARRAS/CACOLIE	6	GROS ISLET	12	2	2	Babonneau Wellness Center	BAB	171	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
422	DES BLANCHARD	8	MICOUD	24	4	4	Desruisseaux Wellness Center	DES	172	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
196	DES BOTTES	2	CANARIES	25	6	6	Soufriere Hospital	SOU	173	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
495	DESCOLONS	9	SOUFRIERE	25	6	6	Soufriere Hospital	SOU	174	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
221	DESPINOZE	5	DENNERY	19	3	3	La Ressource Wellness Center	LAR	175	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
340	DESRAMEAUX	6	GROS ISLET	3	1	1	Monchy Wellness Centre	MON	176	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
389	DESRUISSEAUX	8	MICOUD	24	4	4	Desruisseaux Wellness Center	DES	177	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
455	DEVILLE	9	SOUFRIERE	29	6	6	Etangs Wellness Center	ETA	178	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
456	DIAMOND/DIAMOND ESTATE	9	SOUFRIERE	25	6	6	Soufriere Hospital	SOU	179	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
528	DOCAMEL/LA RESOURCE	10	VIEUX-FORT	32	5	5	Vieux Fort Wellness Center	VFO	180	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
222	DUBONAIRE	5	DENNERY	20	3	3	Richfond Wellness Center	RIC	181	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
132	DUBRASSAY	3	CASTRIES	6	8	8B	Ti Rocher (Castries) Wellness Center	TRC	182	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
159	DUGARD	4	CHOISEUL	30	6	6	La Fargue Wellness Center	LAF	183	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
393	DUGARD	8	MICOUD	22	4	4	Ti Rocher (Micoud) Wellness Center	TRM	184	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
160	DUPRE	4	CHOISEUL	30	6	6	La Fargue Wellness Center	LAF	185	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
8	DURANDEAU	1	ANSE LA RAYE	14	7	7	Vanard Wellness Center	VAN	186	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
519	EAU PIQUANT/ST URBAIN	10	VIEUX-FORT	32	5	5	Vieux Fort Wellness Center	VFO	187	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
544	EN BAMBOO	10	VIEUX-FORT	35	5	5	Belle Vue Wellness Center	BEV	188	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
345	EN LEUR BA/BALCA	7	LABORIE	34	5	5	Saltibus Wellness Center	SAL	189	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
390	EN MANGO	8	MICOUD	24	4	4	Desruisseaux Wellness Center	DES	190	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
110	EN POIS DOUX/BABONNEAU	3	CASTRIES	13	2	2	Fond Assau Wellness center	FAS	191	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
16	ENBAR PWIN/MILLET	1	ANSE LA RAYE	14	7	7	Vanard Wellness Center	VAN	192	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
68	ENTREPOT	3	CASTRIES	9	8	8B	Entrepot Wellness Center	ENT	193	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
223	ERRARD	5	DENNERY	18	3	3	Dennery Hospital	DEN	194	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
395	ESCAP	8	MICOUD	23	4	4	Mon Repos Wellness Center	MRP	195	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
161	ESPERANCE	4	CHOISEUL	31	6	6	Delcer Wellness Center	DEL	196	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
457	ESPERANCE	9	SOUFRIERE	28	6	6	Fond St Jacques Wellness Center	FSJ	197	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
503	ESPERANCE	10	VIEUX-FORT	35	5	5	Belle Vue Wellness Center	BEV	198	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
458	ETANGS	9	SOUFRIERE	29	6	6	Etangs Wellness Center	ETA	199	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
42	FAUX A CHAUD	3	CASTRIES	4	8	8A	Castries Wellness Center	CAS	200	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
128	FERRAND	3	CASTRIES	7	8	8B	Bexon Wellness Center	BEX	201	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
118	FLOISSAC/MARC	3	CASTRIES	7	8	8B	Bexon Wellness Center	BEX	202	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
107	FOND ASSAU/BABONNEAU	3	CASTRIES	13	2	2	Fond Assau Wellness center	FAS	203	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
349	FOND BERANGE	7	LABORIE	34	5	5	Saltibus Wellness Center	SAL	204	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
460	FOND BERNIER	9	SOUFRIERE	25	6	6	Soufriere Hospital	SOU	205	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
461	FOND CACOA	9	SOUFRIERE	25	6	6	Soufriere Hospital	SOU	206	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
133	FOND CANIE	3	CASTRIES	13	2	2	Fond Assau Wellness center	FAS	207	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
545	FOND CAPECHE	10	VIEUX-FORT	32	5	5	Vieux Fort Wellness Center	VFO	208	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
224	FOND D’OR	5	DENNERY	18	3	3	Dennery Hospital	DEN	209	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
394	FOND DOR/DUGARD	8	MICOUD	22	4	4	Ti Rocher (Micoud) Wellness Center	TRM	210	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
462	FOND DOUX	9	SOUFRIERE	29	6	6	Etangs Wellness Center	ETA	211	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
9	FOND EAU ROUGE	1	ANSE LA RAYE	15	7	7	Anse La Raye Wellness Center	ALR	212	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
396	FOND ESTATE	8	MICOUD	23	4	4	Mon Repos Wellness Center	MRP	213	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
491	FOND GENS LIBRE	9	SOUFRIERE	31	6	6	Delcer Wellness Center	DEL	214	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
43	FOND MANGER	3	CASTRIES	16	7	7	La Croix Maingot Wellness Center	LCM	215	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
520	FOND SABOT	10	VIEUX-FORT	35	5	5	Belle Vue Wellness Center	BEV	216	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
391	FOND/DESRUISSEAUX	8	MICOUD	24	4	4	Desruisseaux Wellness Center	DES	217	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
55	FOREST RESERVE	3	CASTRIES						218	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
134	FORESTIERE	3	CASTRIES	6	8	8B	Ti Rocher (Castries) Wellness Center	TRC	219	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
163	FRANCIOU	4	CHOISEUL	31	6	6	Delcer Wellness Center	DEL	220	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
225	GADETTE	5	DENNERY	19	3	3	La Ressource Wellness Center	LAR	221	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
397	GALBA	8	MICOUD	21	4	4	Micoud Wellness Center	MIC	222	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
283	GARRAND	6	GROS ISLET	12	2	2	Babonneau Wellness Center	BAB	223	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
353	GAYABOIS	7	LABORIE	34	5	5	Saltibus Wellness Center	SAL	224	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
354	GENTIL	7	LABORIE	33	5	5	Laborie Wellness Center	LAB	225	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
79	GEORGE CHARLES BOULEVARD	3	CASTRIES	9	8	8B	Entrepot Wellness Center	ENT	226	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
75	GEORGEVILLE	3	CASTRIES	4	8	8A	Castries Wellness Center	CAS	227	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
355	GETRINE	7	LABORIE	34	5	5	Saltibus Wellness Center	SAL	228	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
103	GIRARD/BABONNEAU	3	CASTRIES	13	2	2	Fond Assau Wellness center	FAS	229	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
356	GIRAUD	7	LABORIE	34	5	5	Saltibus Wellness Center	SAL	230	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
226	GLAVIER	5	DENNERY	18	3	3	Dennery Hospital	DEN	231	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
380	GOMIER	8	MICOUD	24	4	4	Desruisseaux Wellness Center	DES	232	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
136	GOODLANDS	3	CASTRIES	10	8	8B	Ciceron Wellness Center	CIC	233	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
381	GOUETTE	8	MICOUD	24	4	4	Desruisseaux Wellness Center	DES	234	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
521	GRACE	10	VIEUX-FORT	36	5	5	Grace Wellness Center	GCE	235	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
227	GRANDE RAVINE	5	DENNERY	20	3	3	Richfond Wellness Center	RIC	236	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
228	GRANDE RIVIERE	5	DENNERY	20	3	3	Richfond Wellness Center	RIC	237	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
284	GRANDE RIVIERE	6	GROS ISLET	2	1	1	Grand Riviere Wellness Center	GRV	238	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
285	GRANDE RIVIERE/ASSOU CANAL	6	GROS ISLET	2	1	1	Grand Riviere Wellness Center	GRV	239	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
293	GRANDE RIVIERE/DEGAZON	6	GROS ISLET	2	1	1	Grand Riviere Wellness Center	GRV	240	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
229	GRANDE RIVIERE/DES BRANCH	5	DENNERY	20	3	3	Richfond Wellness Center	RIC	241	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
230	GRANDE RIVIERE/EN LEUR MORNE/DISCOMPERE	5	DENNERY	20	3	3	Richfond Wellness Center	RIC	242	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
231	GRANDE RIVIERE/FUNIER	5	DENNERY	20	3	3	Richfond Wellness Center	RIC	243	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
286	GRANDE RIVIERE/INGLE WOODS	6	GROS ISLET	2	1	1	Grand Riviere Wellness Center	GRV	244	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
232	GRANDE RIVIERE/MORNE CACA COCHON	5	DENNERY	20	3	3	Richfond Wellness Center	RIC	245	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
287	GRANDE RIVIERE/MORNE ELWIN	6	GROS ISLET	2	1	1	Grand Riviere Wellness Center	GRV	246	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
289	GRANDE RIVIERE/NORBERT	6	GROS ISLET	3	1	1	Monchy Wellness Centre	MON	247	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
290	GRANDE RIVIERE/PIAT	6	GROS ISLET	2	1	1	Grand Riviere Wellness Center	GRV	248	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
292	GRANDE RIVIERE/POSTLEWAITHE	6	GROS ISLET	2	1	1	Grand Riviere Wellness Center	GRV	249	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
291	GRANDE RIVIERE/WHITE ROCK	6	GROS ISLET	2	1	1	Grand Riviere Wellness Center	GRV	250	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
36	GRASS STREET	3	CASTRIES	4	8	8A	Castries Wellness Center	CAS	251	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
104	GREEN GOLD/BABONNEAU	3	CASTRIES	13	2	2	Fond Assau Wellness center	FAS	252	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
333	GROS ISLET TOWN	6	GROS ISLET	1	1	1	Gros Islet Polyclinic	GRO	253	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
334	GROS ISLET/EDGE WATER	6	GROS ISLET	1	1	1	Gros Islet Polyclinic	GRO	254	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
496	GROS PITON	9	SOUFRIERE	31	6	6	Delcer Wellness Center	DEL	255	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
137	GUESNEAU	3	CASTRIES	6	8	8B	Ti Rocher (Castries) Wellness Center	TRC	256	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
357	H’ERELLE	7	LABORIE	33	5	5	Laborie Wellness Center	LAB	257	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
525	HEWANORRA ORCHARD	10	VIEUX-FORT	32	5	5	Vieux Fort Wellness Center	VFO	258	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
105	HILL 20/BABONNEAU	3	CASTRIES	12	2	2	Babonneau Wellness Center	BAB	259	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
85	HILLCREST GARDENS	3	CASTRIES	4	8	8A	Castries Wellness Center	CAS	260	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
430	HONEYMOON BEACH	8	MICOUD	21	4	4	Micoud Wellness Center	MIC	261	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
523	HOPE ESTATE	10	VIEUX-FORT	36	5	5	Grace Wellness Center	GCE	262	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
44	HOSPITAL ROAD	3	CASTRIES	4	8	8A	Castries Wellness Center	CAS	263	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
69	INDEPENDENCE CITY	3	CASTRIES	9	8	8B	Entrepot Wellness Center	ENT	264	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
524	INDUSTRIAL ESTATE	10	VIEUX-FORT	32	5	5	Vieux Fort Wellness Center	VFO	265	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
164	INDUSTRY	4	CHOISEUL	31	6	6	Delcer Wellness Center	DEL	266	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
27	INVORGOIL ESTATE	1	ANSE LA RAYE	15	7	7	Anse La Raye Wellness Center	ALR	267	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
10	JACMEL	1	ANSE LA RAYE	17	7	7	Jacmel Wellness Center	JAC	268	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
463	JALOUSIE	9	SOUFRIERE	25	6	6	Soufriere Hospital	SOU	269	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
11	JEAN BAPTISTE	1	ANSE LA RAYE	17	7	7	Jacmel Wellness Center	JAC	270	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
45	JOHN COMPTON HIGHWAY	3	CASTRIES	4	8	8A	Castries Wellness Center	CAS	271	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
526	JOYEUX	10	VIEUX-FORT	36	5	5	Grace Wellness Center	GCE	272	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
372	KENNEDY HIGHWAY	7	LABORIE	33	5	5	Laborie Wellness Center	LAB	273	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
138	LA CARIERRE	3	CASTRIES	5	8	8A	La Clery Wellness Center	LCL	274	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
233	LA CAYE	5	DENNERY	20	3	3	Richfond Wellness Center	RIC	275	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
70	LA CLERY	3	CASTRIES	5	8	8A	La Clery Wellness Center	LCL	276	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
398	LA COURVILLE	8	MICOUD	22	4	4	Ti Rocher (Micoud) Wellness Center	TRM	277	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
439	LA CROIX	8	MICOUD	23	4	4	Mon Repos Wellness Center	MRP	278	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
294	LA CROIX CHAUBOUGH	6	GROS ISLET	12	2	2	Babonneau Wellness Center	BAB	279	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
139	LA CROIX MAINGOT	3	CASTRIES	16	7	7	La Croix Maingot Wellness Center	LCM	280	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
459	LA DAUPHINE ESTATE	9	SOUFRIERE	29	6	6	Etangs Wellness Center	ETA	281	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
165	LA FARGUE	4	CHOISEUL	30	6	6	La Fargue Wellness Center	LAF	282	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
399	LA FILLE	8	MICOUD	21	4	4	Micoud Wellness Center	MIC	283	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
348	LA GRACE	7	LABORIE	33	5	5	Laborie Wellness Center	LAB	284	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
295	LA GUERRE	6	GROS ISLET	50	2	2	La Guerre Wellness Center	LAG	285	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
296	LA GUERRE/CHICKENBACK STREET	6	GROS ISLET	50	2	2	La Guerre Wellness Center	LAG	286	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
438	LA GWEN BA	8	MICOUD	23	4	4	Mon Repos Wellness Center	MRP	287	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
358	LA HAUT	7	LABORIE	33	5	5	Laborie Wellness Center	LAB	288	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
435	LA HAUT	8	MICOUD	23	4	4	Mon Repos Wellness Center	MRP	289	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
488	LA HAUT	9	SOUFRIERE	25	6	6	Soufriere Hospital	SOU	290	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
74	LA PANSEE	3	CASTRIES	4	8	8A	Castries Wellness Center	CAS	291	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
464	LA PEARLE	9	SOUFRIERE	25	6	6	Soufriere Hospital	SOU	292	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
234	LA PELLE	5	DENNERY	19	3	3	La Ressource Wellness Center	LAR	293	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
359	LA PERLE	7	LABORIE	34	5	5	Saltibus Wellness Center	SAL	294	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
167	LA POINTE	4	CHOISEUL	31	6	6	Delcer Wellness Center	DEL	295	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
246	LA POINTE	5	DENNERY	18	3	3	Dennery Hospital	DEN	296	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
400	LA POINTE	8	MICOUD	23	4	4	Mon Repos Wellness Center	MRP	297	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
527	LA RESOURCE	10	VIEUX-FORT	32	5	5	Vieux Fort Wellness Center	VFO	298	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
235	LA RESSOURCE	5	DENNERY	19	3	3	La Ressource Wellness Center	LAR	299	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
529	LA RETRAITE	10	VIEUX-FORT	36	5	5	Grace Wellness Center	GCE	300	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
248	LA SORCIERE	5	DENNERY	19	3	3	La Ressource Wellness Center	LAR	301	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
46	LA TOC	3	CASTRIES	4	8	8A	Castries Wellness Center	CAS	302	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
530	LA TOURNEY/CEDAR HEIGHTS	10	VIEUX-FORT	32	5	5	Vieux Fort Wellness Center	VFO	303	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
12	LA TREILLE	1	ANSE LA RAYE	14	7	7	Vanard Wellness Center	VAN	304	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
115	LABAYEE	3	CASTRIES	7	8	8B	Bexon Wellness Center	BEX	305	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
168	LAMAZE	4	CHOISEUL	30	6	6	La Fargue Wellness Center	LAF	306	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
92	LANSE ROAD	3	CASTRIES	5	8	8A	La Clery Wellness Center	LCL	307	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
47	LASTIC HILL	3	CASTRIES	4	8	8A	Castries Wellness Center	CAS	308	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
401	LATILLE	8	MICOUD	21	4	4	Micoud Wellness Center	MIC	309	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
169	LE RICHE	4	CHOISEUL	26	6	6	Mongouge Wellness Center	MOG	310	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
402	L’EAU MINEAU	8	MICOUD	22	4	4	Ti Rocher (Micoud) Wellness Center	TRM	311	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
485	LENNY HILL	9	SOUFRIERE	25	6	6	Soufriere Hospital	SOU	312	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
76	LESLIE LAND	3	CASTRIES	4	8	8A	Castries Wellness Center	CAS	313	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
382	LEZY	8	MICOUD	24	4	4	Desruisseaux Wellness Center	DES	314	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
297	L’HERMITAGE	6	GROS ISLET	3	1	1	Monchy Wellness Centre	MON	315	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
403	LOMBARD	8	MICOUD	23	4	4	Mon Repos Wellness Center	MRP	316	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
392	LONDON ROAD	8	MICOUD	24	4	4	Desruisseaux Wellness Center	DES	317	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
360	LONDONDERRY	7	LABORIE	34	5	5	Saltibus Wellness Center	SAL	318	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
434	L’ORANGERIE ROAD	8	MICOUD	23	4	4	Mon Repos Wellness Center	MRP	319	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
247	LOUVET	5	DENNERY	19	3	3	La Ressource Wellness Center	LAR	320	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
236	LUMIERE	5	DENNERY	19	3	3	La Ressource Wellness Center	LAR	321	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
440	L’UNION	8	MICOUD	23	4	4	Mon Repos Wellness Center	MRP	322	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
373	MACDOMEL	7	LABORIE	33	5	5	Laborie Wellness Center	LAB	323	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
531	MAGANIER	10	VIEUX-FORT	36	5	5	Grace Wellness Center	GCE	324	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
404	MAHAUT	8	MICOUD	21	4	4	Micoud Wellness Center	MIC	325	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
170	MAILLY MOTETE	4	CHOISEUL	30	6	6	La Fargue Wellness Center	LAF	326	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
497	MAL MAISON	9	SOUFRIERE	25	6	6	Soufriere Hospital	SOU	327	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
405	MALGRETOUTE	8	MICOUD	25	6	6	Soufriere Hospital	SOU	328	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
465	MALGRETOUTE	9	SOUFRIERE	23	4	4	Mon Repos Wellness Center	MRP	329	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
406	MAMIKU	8	MICOUD	23	4	4	Mon Repos Wellness Center	MRP	330	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
250	MANDELE	5	DENNERY	18	3	3	Dennery Hospital	DEN	331	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
116	MARC	3	CASTRIES	7	8	8B	Bexon Wellness Center	BEX	332	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
77	MARCHAND	3	CASTRIES	9	8	8B	Entrepot Wellness Center	ENT	333	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
152	MARCHE GAYE	4	CHOISEUL	34	5	5	Saltibus Wellness Center	SAL	334	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
143	MARIGOT	3	CASTRIES	16	7	7	La Croix Maingot Wellness Center	LCM	335	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
298	MARISULE	6	GROS ISLET	2	1	1	Grand Riviere Wellness Center	GRV	336	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
301	MARISULE/BELLE VILLE	6	GROS ISLET	2	1	1	Grand Riviere Wellness Center	GRV	337	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
299	MARISULE/BON AIR	6	GROS ISLET	1	1	1	Gros Islet Polyclinic	GRO	338	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
300	MARISULE/EAST WINDS	6	GROS ISLET	1	1	1	Gros Islet Polyclinic	GRO	339	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
302	MARISULE/LA BRELLOTTE	6	GROS ISLET	1	1	1	Gros Islet Polyclinic	GRO	340	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
303	MARISULE/TOP OF THE WORLD	6	GROS ISLET	2	1	1	Grand Riviere Wellness Center	GRV	341	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
304	MARQUIS ESTATE	6	GROS ISLET	12	2	2	Babonneau Wellness Center	BAB	342	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
171	MARTIN	4	CHOISEUL	26	6	6	Mongouge Wellness Center	MOG	343	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
13	MASSACRE	1	ANSE LA RAYE	15	7	7	Anse La Raye Wellness Center	ALR	344	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
305	MASSADE	6	GROS ISLET	1	1	1	Gros Islet Polyclinic	GRO	345	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
172	MAVAY	4	CHOISEUL	29	6	6	Etangs Wellness Center	ETA	346	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
80	MAYNARD HILL	3	CASTRIES	9	8	8B	Entrepot Wellness Center	ENT	347	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
122	MIAMI/BEXON	3	CASTRIES	7	8	8B	Bexon Wellness Center	BEX	348	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
467	MIGNY	9	SOUFRIERE	28	6	6	Fond St Jacques Wellness Center	FSJ	349	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
14	MILLET	1	ANSE LA RAYE	14	7	7	Vanard Wellness Center	VAN	350	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
437	MINE’	8	MICOUD	23	4	4	Mon Repos Wellness Center	MRP	351	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
468	MOCHA	9	SOUFRIERE	28	6	6	Fond St Jacques Wellness Center	FSJ	352	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
407	MON REPOS	8	MICOUD	23	4	4	Mon Repos Wellness Center	MRP	353	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
306	MONCHY	6	GROS ISLET	3	1	1	Monchy Wellness Centre	MON	354	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
319	MONCHY/BOIS D’INE	6	GROS ISLET	3	1	1	Monchy Wellness Centre	MON	355	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
321	MONCHY/CARDINAL	6	GROS ISLET	3	1	1	Monchy Wellness Centre	MON	356	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
307	MONCHY/CAREFFE	6	GROS ISLET	1	1	1	Gros Islet Polyclinic	GRO	357	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
318	MONCHY/CAREFFE GARDENS	6	GROS ISLET	1	1	1	Gros Islet Polyclinic	GRO	358	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
308	MONCHY/CLETUS VILLAGE	6	GROS ISLET	3	1	1	Monchy Wellness Centre	MON	359	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
309	MONCHY/LA BORNE	6	GROS ISLET	3	1	1	Monchy Wellness Centre	MON	360	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
312	MONCHY/LA RETRAITE	6	GROS ISLET	3	1	1	Monchy Wellness Centre	MON	361	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
311	MONCHY/LAFEUILLE	6	GROS ISLET	3	1	1	Monchy Wellness Centre	MON	362	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
322	MONCHY/LAWI FWEN	6	GROS ISLET	3	1	1	Monchy Wellness Centre	MON	363	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
320	MONCHY/MALGRETOUTE	6	GROS ISLET	3	1	1	Monchy Wellness Centre	MON	364	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
314	MONCHY/MOULIN A VENT	6	GROS ISLET	3	1	1	Monchy Wellness Centre	MON	365	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
323	MONCHY/MOUNT LAYAU	6	GROS ISLET	3	1	1	Monchy Wellness Centre	MON	366	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
315	MONCHY/RAVINE MACOCK	6	GROS ISLET	3	1	1	Monchy Wellness Centre	MON	367	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
313	MONCHY/RIVIERE MITAN	6	GROS ISLET	3	1	1	Monchy Wellness Centre	MON	368	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
310	MONCHY/SANS SOUCI	6	GROS ISLET	3	1	1	Monchy Wellness Centre	MON	369	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
316	MONCHY/TI DAUPHIN	6	GROS ISLET	3	1	1	Monchy Wellness Centre	MON	370	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
317	MONCHY/VIEUX SUCREIC	6	GROS ISLET	3	1	1	Monchy Wellness Centre	MON	371	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
324	MONGIRAUD	6	GROS ISLET	1	1	1	Gros Islet Polyclinic	GRO	372	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
173	MONGOUGE	4	CHOISEUL	26	6	6	Mongouge Wellness Center	MOG	373	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
325	MONIER	6	GROS ISLET	2	1	1	Grand Riviere Wellness Center	GRV	374	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
66	MONKEY TOWN/CICERON	3	CASTRIES	10	8	8B	Ciceron Wellness Center	CIC	375	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
175	MONZIE	4	CHOISEUL	30	6	6	La Fargue Wellness Center	LAF	376	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
408	MOREAU	8	MICOUD	22	4	4	Ti Rocher (Micoud) Wellness Center	TRM	377	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
108	MORNE ASSAU/BABONNEAU	3	CASTRIES	13	2	2	Fond Assau Wellness center	FAS	378	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
469	MORNE BONIN	9	SOUFRIERE	28	6	6	Fond St Jacques Wellness Center	FSJ	379	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
532	MORNE CAYENNE	10	VIEUX-FORT	35	5	5	Belle Vue Wellness Center	BEV	380	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
18	MORNE CISEAUX	1	ANSE LA RAYE	17	7	7	Jacmel Wellness Center	JAC	381	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
341	MORNE CITON	6	GROS ISLET	3	1	1	Monchy Wellness Centre	MON	382	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
19	MORNE D’OR	1	ANSE LA RAYE	17	7	7	Jacmel Wellness Center	JAC	383	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
82	MORNE DUDON	3	CASTRIES	4	8	8A	Castries Wellness Center	CAS	384	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
361	MORNE GOMIER	7	LABORIE	33	5	5	Laborie Wellness Center	LAB	385	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
176	MORNE JACQUES	4	CHOISEUL	29	6	6	Etangs Wellness Center	ETA	386	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
471	MORNE LA CROIX	9	SOUFRIERE	31	6	6	Delcer Wellness Center	DEL	387	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
454	MORNE LASTIC	9	SOUFRIERE	25	6	6	Soufriere Hospital	SOU	388	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
362	MORNE LE BLANC	7	LABORIE	33	5	5	Laborie Wellness Center	LAB	389	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
363	MORNE LEZARD ESTATE	7	LABORIE	34	5	5	Saltibus Wellness Center	SAL	390	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
178	MORNE PALAMA	4	CHOISEUL	26	6	6	Mongouge Wellness Center	MOG	391	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
237	MORNE PANACHE	5	DENNERY	20	3	3	Richfond Wellness Center	RIC	392	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
364	MORNE PAUL	7	LABORIE	33	5	5	Laborie Wellness Center	LAB	393	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
86	MORNE ROAD	3	CASTRIES	10	8	8B	Ciceron Wellness Center	CIC	394	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
119	MORNE ROUGE/MARC	3	CASTRIES	7	8	8B	Bexon Wellness Center	BEX	395	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
547	MORNE SERPENT	6	GROS ISLET	2	1	1	Grand Riviere Wellness Center	GRV	396	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
177	MORNE SION	4	CHOISEUL	26	6	6	Mongouge Wellness Center	MOG	397	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
197	MORNE SIQUOT	2	CANARIES	27	7	7	Canaries Wellness Center	CAN	398	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
498	MORNE TABAC	9	SOUFRIERE	25	6	6	Soufriere Hospital	SOU	399	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
533	MORNE VERT	10	VIEUX-FORT	36	5	5	Grace Wellness Center	GCE	400	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
383	MORNE VIENT	8	MICOUD	24	4	4	Desruisseaux Wellness Center	DES	401	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
174	MOTETE	4	CHOISEUL	30	6	6	La Fargue Wellness Center	LAF	402	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
534	MOULE A CHIQUE	10	VIEUX-FORT	32	5	5	Vieux Fort Wellness Center	VFO	403	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
207	MOUNT BEAUJOLAIS	5	DENNERY	18	3	3	Dennery Hospital	DEN	404	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
436	MOUNT EROLE	8	MICOUD	23	4	4	Mon Repos Wellness Center	MRP	405	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
87	MOUNT PLEASANT	3	CASTRIES	4	8	8A	Castries Wellness Center	CAS	406	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
409	MYETTE GARDENS	8	MICOUD	21	4	4	Micoud Wellness Center	MIC	407	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
472	NEW DEVELOPMENT	9	SOUFRIERE	25	6	6	Soufriere Hospital	SOU	408	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
48	NEW VILLAGE	3	CASTRIES	4	8	8A	Castries Wellness Center	CAS	409	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
410	NEW VILLAGE	8	MICOUD	21	4	4	Micoud Wellness Center	MIC	410	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
162	NEWFIELD/FIETTE	4	CHOISEUL	26	6	6	Mongouge Wellness Center	MOG	411	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
508	OBRIER	10	VIEUX-FORT	32	5	5	Vieux Fort Wellness Center	VFO	412	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
123	ODSAN	3	CASTRIES	7	8	8B	Bexon Wellness Center	BEX	413	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
365	OLIBO	7	LABORIE	33	5	5	Laborie Wellness Center	LAB	414	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
252	PAIX BOUCHE	6	GROS ISLET	50	2	2	La Guerre Wellness Center	LAG	415	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
423	PAIX BOUCHE	8	MICOUD	22	4	4	Ti Rocher (Micoud) Wellness Center	TRM	416	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
473	PALMISTE	9	SOUFRIERE	25	6	6	Soufriere Hospital	SOU	417	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
411	PALMISTE ESTATE	8	MICOUD	21	4	4	Micoud Wellness Center	MIC	418	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
366	PARC ESTATE	7	LABORIE	34	5	5	Saltibus Wellness Center	SAL	419	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
88	PARKER’S HILL	3	CASTRIES	4	8	8A	Castries Wellness Center	CAS	420	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
238	PASCAL	5	DENNERY	18	3	3	Dennery Hospital	DEN	421	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
412	PATIENCE	8	MICOUD	23	4	4	Mon Repos Wellness Center	MRP	422	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
49	PATTERSON’S GAP	3	CASTRIES	9	8	8B	Entrepot Wellness Center	ENT	423	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
50	PAVEE	3	CASTRIES	4	8	8A	Castries Wellness Center	CAS	424	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
37	PEARTS GAP	3	CASTRIES	4	8	8A	Castries Wellness Center	CAS	425	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
441	PELOUZE	8	MICOUD	23	4	4	Mon Repos Wellness Center	MRP	426	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
142	PEROU	3	CASTRIES	16	7	7	La Croix Maingot Wellness Center	LCM	427	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
500	PETIT PITON	9	SOUFRIERE	25	6	6	Soufriere Hospital	SOU	428	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
367	PIAYE	7	LABORIE	33	5	5	Laborie Wellness Center	LAB	429	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
535	PIERROT	10	VIEUX-FORT	32	5	5	Vieux Fort Wellness Center	VFO	430	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
326	PIGEON ISLAND	6	GROS ISLET	1	1	1	Gros Islet Polyclinic	GRO	431	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
135	PITON FLORE	3	CASTRIES	6	8	8B	Ti Rocher (Castries) Wellness Center	TRC	432	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
414	PLANARD	8	MICOUD	22	4	4	Ti Rocher (Micoud) Wellness Center	TRM	433	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
466	PLAT PAYS	9	SOUFRIERE	25	6	6	Soufriere Hospital	SOU	434	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
327	PLATEAU	6	GROS ISLET	50	2	2	La Guerre Wellness Center	LAG	435	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
537	PLUT	10	VIEUX-FORT	36	5	5	Grace Wellness Center	GCE	436	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
51	POINTE SERAPHINE	3	CASTRIES	4	8	8A	Castries Wellness Center	CAS	437	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
538	POMME	10	VIEUX-FORT	32	5	5	Vieux Fort Wellness Center	VFO	438	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
179	PONYON	4	CHOISEUL	26	6	6	Mongouge Wellness Center	MOG	439	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
182	PORTALESE	4	CHOISEUL	26	6	6	Mongouge Wellness Center	MOG	440	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
415	PRASLIN	8	MICOUD	23	4	4	Mon Repos Wellness Center	MRP	441	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
144	QUATRE CHEMINS	3	CASTRIES	6	8	8B	Ti Rocher (Castries) Wellness Center	TRC	442	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
474	RABOT	9	SOUFRIERE	25	6	6	Soufriere Hospital	SOU	443	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
431	RAILLON ROAD	8	MICOUD	23	4	4	Mon Repos Wellness Center	MRP	444	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
429	RAMEAU	8	MICOUD	21	4	4	Micoud Wellness Center	MIC	445	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
180	RAVENEAU	4	CHOISEUL	26	6	6	Mongouge Wellness Center	MOG	446	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
63	RAVINE CHABOT	3	CASTRIES	9	8	8B	Entrepot Wellness Center	ENT	447	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
475	RAVINE CLAIRE	9	SOUFRIERE	28	6	6	Fond St Jacques Wellness Center	FSJ	448	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
124	RAVINE POISSON	3	CASTRIES	7	8	8B	Bexon Wellness Center	BEX	449	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
90	RAVINE TOUTERELLE	3	CASTRIES	9	8	8B	Entrepot Wellness Center	ENT	450	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
328	REDUIT	6	GROS ISLET	1	1	1	Gros Islet Polyclinic	GRO	451	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
329	REDUIT ORCHARD	6	GROS ISLET	1	1	1	Gros Islet Polyclinic	GRO	452	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
330	REDUIT PARK	6	GROS ISLET	1	1	1	Gros Islet Polyclinic	GRO	453	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
145	RESINARD	3	CASTRIES	13	2	2	Fond Assau Wellness center	FAS	454	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
181	REUNION	4	CHOISEUL	30	6	6	La Fargue Wellness Center	LAF	455	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
239	RICHE FOND	5	DENNERY	20	3	3	Richfond Wellness Center	RIC	456	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
240	RICHE FOND/LA BELLE VIE	5	DENNERY	20	3	3	Richfond Wellness Center	RIC	457	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
241	RICHE FOND/NEW VILLAGE	5	DENNERY	20	3	3	Richfond Wellness Center	RIC	458	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
183	RIVER DOREE	4	CHOISEUL	30	6	6	La Fargue Wellness Center	LAF	459	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
200	RIVERSIDE ROAD	2	CANARIES	27	7	7	Canaries Wellness Center	CAN	460	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
184	ROBLOT	4	CHOISEUL	30	6	6	La Fargue Wellness Center	LAF	461	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
89	ROCK HALL	3	CASTRIES	9	8	8B	Entrepot Wellness Center	ENT	462	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
331	RODNEY BAY	6	GROS ISLET	1	1	1	Gros Islet Polyclinic	GRO	463	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
332	RODNEY HEIGHTS	6	GROS ISLET	1	1	1	Gros Islet Polyclinic	GRO	464	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
52	ROSE HILL	3	CASTRIES	4	8	8A	Castries Wellness Center	CAS	465	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
20	ROSEAU VALLEY	1	ANSE LA RAYE	17	7	7	Jacmel Wellness Center	JAC	466	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
416	ROUARNE	8	MICOUD	21	4	4	Micoud Wellness Center	MIC	467	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
476	RUBY ESTATE	9	SOUFRIERE	25	6	6	Soufriere Hospital	SOU	468	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
418	SAINT MARIE ROAD	8	MICOUD	23	4	4	Mon Repos Wellness Center	MRP	469	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
368	SALTIBUS	7	LABORIE	34	5	5	Saltibus Wellness Center	SAL	470	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
91	SAN SOUCI	3	CASTRIES	5	8	8A	La Clery Wellness Center	LCL	471	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
126	SAND DE FEU	3	CASTRIES	7	8	8B	Bexon Wellness Center	BEX	472	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
369	SAPHIRE	7	LABORIE	33	5	5	Laborie Wellness Center	LAB	473	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
477	SAPPHIRE	9	SOUFRIERE	25	6	6	Soufriere Hospital	SOU	474	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
125	SAROT	3	CASTRIES	7	8	8B	Bexon Wellness Center	BEX	475	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
421	SAUT	8	MICOUD	24	4	4	Desruisseaux Wellness Center	DES	476	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
185	SAUZAY	4	CHOISEUL	30	6	6	La Fargue Wellness Center	LAF	477	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
417	SAVANNES	8	MICOUD	32	5	5	Vieux Fort Wellness Center	VFO	478	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
188	SAVANNES GEORGE/CONSTITUTION PARK	4	CHOISEUL	30	6	6	La Fargue Wellness Center	LAF	479	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
432	SIX MILES/DESCATIER	8	MICOUD	22	4	4	Ti Rocher (Micoud) Wellness Center	TRM	480	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
129	SOUCIS	3	CASTRIES	16	7	7	La Croix Maingot Wellness Center	LCM	481	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
478	SOUFRIERE ESTATE	9	SOUFRIERE	25	6	6	Soufriere Hospital	SOU	482	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
428	ST HELEN ESTATE	8	MICOUD	21	4	4	Micoud Wellness Center	MIC	483	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
540	ST JUDE’S HIGHWAY	10	VIEUX-FORT	32	5	5	Vieux Fort Wellness Center	VFO	484	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
21	ST LAWRENCE	1	ANSE LA RAYE	15	7	7	Anse La Raye Wellness Center	ALR	485	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
22	ST LAWRENCE ESTATE	1	ANSE LA RAYE	15	7	7	Anse La Raye Wellness Center	ALR	486	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
479	ST PHILLIP	9	SOUFRIERE	28	6	6	Fond St Jacques Wellness Center	FSJ	487	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
492	ST REMY ESTATE	9	SOUFRIERE	29	6	6	Etangs Wellness Center	ETA	488	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
242	ST. JOSEPH ESTATE	5	DENNERY	18	3	3	Dennery Hospital	DEN	489	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
490	STONEFIELD	9	SOUFRIERE	25	6	6	Soufriere Hospital	SOU	490	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
480	SULPHUR SPRINGS	9	SOUFRIERE	25	6	6	Soufriere Hospital	SOU	491	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
93	SUMMERSDALE	3	CASTRIES	5	8	8A	La Clery Wellness Center	LCL	492	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
34	SUNBILT	3	CASTRIES	9	8	8B	Entrepot Wellness Center	ENT	493	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
94	SUNNY ACRES	3	CASTRIES	5	8	8A	La Clery Wellness Center	LCL	494	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
109	TALVERN/BABONNEAU	3	CASTRIES	13	2	2	Fond Assau Wellness center	FAS	495	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
95	TAPION	3	CASTRIES	4	8	8A	Castries Wellness Center	CAS	496	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
489	TERRE BLANCHE	9	SOUFRIERE	25	6	6	Soufriere Hospital	SOU	497	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
17	TETE CHEMIN/MILLET	1	ANSE LA RAYE	14	7	7	Vanard Wellness Center	VAN	498	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
370	TETE MORNE	7	LABORIE	30	6	6	La Fargue Wellness Center	LAF	499	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
536	TETE MORNE/MORNE ANDREW	10	VIEUX-FORT	32	5	5	Vieux Fort Wellness Center	VFO	500	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
243	THAMAZO	5	DENNERY	20	3	3	Richfond Wellness Center	RIC	501	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
96	THE MORNE	3	CASTRIES	10	8	8B	Ciceron Wellness Center	CIC	502	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
198	THEODORINE	2	CANARIES	27	7	7	Canaries Wellness Center	CAN	503	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
244	THOMAZO/TOURNESSE	5	DENNERY	20	3	3	Richfond Wellness Center	RIC	504	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
481	TI BOUG	9	SOUFRIERE	28	6	6	Fond St Jacques Wellness Center	FSJ	505	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
147	TI COLON	3	CASTRIES	16	7	7	La Croix Maingot Wellness Center	LCM	506	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
499	TI DELCER	9	SOUFRIERE	29	6	6	Etangs Wellness Center	ETA	507	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
419	TI RIVIERE	8	MICOUD	21	4	4	Micoud Wellness Center	MIC	508	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
148	TI ROCHER	3	CASTRIES	6	8	8B	Ti Rocher (Castries) Wellness Center	TRC	509	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
420	TI ROCHER	8	MICOUD	22	4	4	Ti Rocher (Micoud) Wellness Center	TRM	510	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
482	TORAILLE	9	SOUFRIERE	25	6	6	Soufriere Hospital	SOU	511	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
424	TOU COCHON	8	MICOUD	22	4	4	Ti Rocher (Micoud) Wellness Center	TRM	512	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
149	TOURAT/SOUCIS	3	CASTRIES	16	7	7	La Croix Maingot Wellness Center	LCM	513	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
483	TOWN	9	SOUFRIERE	25	6	6	Soufriere Hospital	SOU	514	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
541	TOWN	10	VIEUX-FORT	32	5	5	Vieux Fort Wellness Center	VFO	515	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
150	TROIS PITON	3	CASTRIES	6	8	8B	Ti Rocher (Castries) Wellness Center	TRC	516	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
120	TROU COCHON/MARC	3	CASTRIES	7	8	8B	Bexon Wellness Center	BEX	517	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
121	TROU FLORENT/MARC	3	CASTRIES	7	8	8B	Bexon Wellness Center	BEX	518	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
81	TROU ROUGE	3	CASTRIES	9	8	8B	Entrepot Wellness Center	ENT	519	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
425	TROUMASSEE	8	MICOUD	21	4	4	Micoud Wellness Center	MIC	520	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
335	UNION	6	GROS ISLET	2	1	1	Grand Riviere Wellness Center	GRV	521	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
336	UNION TERRACE	6	GROS ISLET	2	1	1	Grand Riviere Wellness Center	GRV	522	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
486	UNION VALE	9	SOUFRIERE	31	6	6	Delcer Wellness Center	DEL	523	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
337	UNION/TI MORNE	6	GROS ISLET	12	2	2	Babonneau Wellness Center	BAB	524	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
23	VANARD	1	ANSE LA RAYE	14	7	7	Vanard Wellness Center	VAN	525	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
24	VENUS	1	ANSE LA RAYE	14	7	7	Vanard Wellness Center	VAN	526	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
504	VIANCELLE	10	VIEUX-FORT	35	5	5	Belle Vue Wellness Center	BEV	527	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
186	VICTORIA	4	CHOISEUL	26	6	6	Mongouge Wellness Center	MOG	528	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
98	VIDE BOUTEILLE	3	CASTRIES	5	8	8A	La Clery Wellness Center	LCL	529	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
543	VIEUX FORT/LABORIE HIGHWAY	10	VIEUX-FORT	32	5	5	Vieux Fort Wellness Center	VFO	530	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
505	VIGE’	10	VIEUX-FORT	32	5	5	Vieux Fort Wellness Center	VFO	531	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
99	VIGIE	3	CASTRIES	4	8	8A	Castries Wellness Center	CAS	532	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
25	VILLAGE	1	ANSE LA RAYE	15	7	7	Anse La Raye Wellness Center	ALR	533	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
199	VILLAGE	2	CANARIES	27	7	7	Canaries Wellness Center	CAN	534	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
187	VILLAGE	4	CHOISEUL	30	6	6	La Fargue Wellness Center	LAF	535	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
371	VILLAGE	7	LABORIE	33	5	5	Laborie Wellness Center	LAB	536	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
426	VILLAGE	8	MICOUD	21	4	4	Micoud Wellness Center	MIC	537	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
26	VILLAGE/PETITE BOURGH	1	ANSE LA RAYE	15	7	7	Anse La Raye Wellness Center	ALR	538	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
427	VOLET	8	MICOUD	21	4	4	Micoud Wellness Center	MIC	539	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
352	WARWICK/DABAN	7	LABORIE	34	5	5	Saltibus Wellness Center	SAL	540	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
53	WATERWORKS	3	CASTRIES	9	8	8B	Entrepot Wellness Center	ENT	541	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
542	WESTALL GROUP/THE MANGUE	10	VIEUX-FORT	32	5	5	Vieux Fort Wellness Center	VFO	542	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
54	WILTON’S YARD/GRAVE YARD	3	CASTRIES	4	8	8A	Castries Wellness Center	CAS	543	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
522	WOODLANDS	10	VIEUX-FORT	36	5	5	Grace Wellness Center	GCE	544	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
73	YORKE HILL	3	CASTRIES	5	8	8A	La Clery Wellness Center	LCL	545	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
487	ZENON	9	SOUFRIERE	25	6	6	Soufriere Hospital	SOU	546	20240719	120000	sys	20240719	120000	sys	N	\N	\N	\N
\.


--
-- TOC entry 3603 (class 0 OID 16432)
-- Dependencies: 229
-- Data for Name: incdbpatientbasiclogtbl; Type: TABLE DATA; Schema: incd; Owner: postgres
--

COPY incd.incdbpatientbasiclogtbl ("timestamp", case_id, nic, mpi_id, patient_id, first_name, last_name, alias, sex, phone, place_birth, birth, passport, driver_license, docket, education_level, ed_level_ot, country_id, ethnicity_id, district_id, community_id, receive_date, receive_time, receive_case_id, create_date, create_time, create_username, modify_date, modify_time, modify_username, isdc, dc_date, dc_time, dc_username, phone2) FROM stdin;
\.


--
-- TOC entry 3604 (class 0 OID 16439)
-- Dependencies: 230
-- Data for Name: incdbpatientbasictbl; Type: TABLE DATA; Schema: incd; Owner: postgres
--

COPY incd.incdbpatientbasictbl (case_id, nic, mpi_id, patient_id, first_name, last_name, alias, sex, phone, place_birth, birth, passport, driver_license, docket, education_level, ed_level_ot, country_id, ethnicity_id, district_id, community_id, receive_date, receive_time, receive_case_id, create_date, create_time, create_username, modify_date, modify_time, modify_username, isdc, dc_date, dc_time, dc_username, phone2) FROM stdin;
\.


--
-- TOC entry 3605 (class 0 OID 16445)
-- Dependencies: 231
-- Data for Name: incdbreportbasictbl; Type: TABLE DATA; Schema: incd; Owner: postgres
--

COPY incd.incdbreportbasictbl (report_no, report_name, report_level, report_parent, seq, group_seq, create_date, create_time, create_username, modify_date, modify_time, modify_username, isdc, dc_date, dc_time, dc_username) FROM stdin;
1	Health Screening Data	2	\N	1	\N	20240827	170000	sys	20240827	170000	sys	N	\N	\N	\N
2	Numbers of health screening (the case has height & Weight, blood pressure, FBS or RBS, Pulse , Waist circum) 	2	\N	2	\N	20240827	170000	sys	20240827	170000	sys	N	\N	\N	\N
3	Number of clients referred	2	\N	3	\N	20240827	170000	sys	20240827	170000	sys	N	\N	\N	\N
4	Health Screening Data statistics-month	2	\N	4	\N	20241223	120000	sys	20241223	120000	sys	N	\N	\N	\N
5	Health Screening Data statistics-day	2	\N	5	\N	20241223	120000	sys	20241223	120000	sys	N	\N	\N	\N
6	Home Visit Data	2	\N	6	\N	20260312	140000	sys	20260312	140000	sys	N	\N	\N	\N
\.


--
-- TOC entry 3606 (class 0 OID 16451)
-- Dependencies: 232
-- Data for Name: incdbrulbinformationtbl; Type: TABLE DATA; Schema: incd; Owner: postgres
--

COPY incd.incdbrulbinformationtbl (id, userclass, serialno, option, value) FROM stdin;
health_region	region	9	8	8B
health_region	region	8	8	8A
health_region	region	7	7	7
health_region	region	6	6	6
health_region	region	5	5	5
health_region	region	4	4	4
health_region	region	3	3	3
health_region	region	2	2	2
health_region	region	1	1	1
\.


--
-- TOC entry 3607 (class 0 OID 16457)
-- Dependencies: 233
-- Data for Name: incdbsysfunctiontbl; Type: TABLE DATA; Schema: incd; Owner: postgres
--

COPY incd.incdbsysfunctiontbl (fun_no, fun_name, level, fnu_sort, fun_rel, url, icon_name, create_date, create_time, create_username, modify_date, modify_time, modify_username, inactivate, inactivate_date, inactivate_time, inactivate_username) FROM stdin;
menu001	Client Registration	0	1		servlet/patientBasic/PtList	fa-people-group	20240109	140000	sys	20240109	140000	sys	N	\N	\N	\N
menu002	Report	0	3		servlet/report/report	fa-paste	20240109	140000	sys	20240109	140000	sys	N	\N	\N	\N
menu003	Create User	0	5		servlet/sys/createUser	fa-user-gear	20240109	140000	sys	20240109	140000	sys	N	\N	\N	\N
menu005	Dashboard	0	4	\N	servlet/report/dashboard	fa-chart-line	20240708	140000	sys	20240708	140000	sys	N	\N	\N	\N
menu006	Modify Password	0	6	\N	servlet/sys/modifyPwd	fa-solid fa-key	20241223	120000	sys	20241223	120000	sys	N	\N	\N	\N
menu004	PID Patient Sync with SLUHIS	0	2	\N	servlet/patientPid/pidReg	fa-id-card	20240702	140000	sys	20240702	140000	sys	N	\N	\N	\N
\.


--
-- TOC entry 3608 (class 0 OID 16461)
-- Dependencies: 234
-- Data for Name: incdbsysroleauthtbl; Type: TABLE DATA; Schema: incd; Owner: postgres
--

COPY incd.incdbsysroleauthtbl (role_id, fun_no, create_date, create_time, create_username, modify_date, modify_time, modify_username, inactivate, inactivate_date, inactivate_time, inactivate_username) FROM stdin;
incd000	menu001	20240109	150000	sys	20240109	150000	sys	N	\N	\N	\N
incd000	menu002	20240109	150000	sys	20240109	150000	sys	N	\N	\N	\N
incd000	menu003	20240109	150000	sys	20240109	150000	sys	N	\N	\N	\N
incd001	menu001	20240109	150000	sys	20240109	150000	sys	N	\N	\N	\N
incd001	menu002	20240109	150000	sys	20240109	150000	sys	N	\N	\N	\N
incd002	menu001	20240109	150000	sys	20240109	150000	sys	N	\N	\N	\N
incd000	menu004	20240902	150000	sys	20240902	150000	sys	N	\N	\N	\N
incd000	menu005	20240902	150000	sys	20240902	150000	sys	N	\N	\N	\N
incd000	menu006	20241223	120000	sys	20241223	120000	sys	N	\N	\N	\N
\.


--
-- TOC entry 3609 (class 0 OID 16466)
-- Dependencies: 235
-- Data for Name: incdbsysroletbl; Type: TABLE DATA; Schema: incd; Owner: postgres
--

COPY incd.incdbsysroletbl (role_id, role_name, remark, create_date, create_time, create_username, modify_date, modify_time, modify_username, inactivate, inactivate_date, inactivate_time, inactivate_username) FROM stdin;
incd000	MOH/Project	PNO/SLUHIS/NCD Unit	20240109	150000	sys	20240109	150000	sys	N	\N	\N	\N
incd001	PHNS	PHNS(Public Health Nursing Supervisor)	20240109	150000	sys	20240109	150000	sys	N	\N	\N	\N
incd002	Nurses	FNP (Family Nursing Practitioner), CHN (Community Health Nurse), RN(Registered Nurse), CHA (Community Health Aid)	20240109	150000	sys	20240109	150000	sys	N	\N	\N	\N
\.


--
-- TOC entry 3610 (class 0 OID 16470)
-- Dependencies: 236
-- Data for Name: incdbuserlogtbl; Type: TABLE DATA; Schema: incd; Owner: postgres
--

COPY incd.incdbuserlogtbl ("timestamp", username, password, first_name, surname, job_id, facility_id, create_date, create_time, create_username, modify_date, modify_time, modify_username, inactivate, inactivate_date, inactivate_time, inactivate_username) FROM stdin;
\.


--
-- TOC entry 3611 (class 0 OID 16475)
-- Dependencies: 237
-- Data for Name: incdbusertbl; Type: TABLE DATA; Schema: incd; Owner: postgres
--

COPY incd.incdbusertbl (username, password, first_name, surname, job_id, facility_id, create_date, create_time, create_username, modify_date, modify_time, modify_username, inactivate, inactivate_date, inactivate_time, inactivate_username) FROM stdin;
download	V4Lgps/VSQf7STXn66OfIYvR+X4=	download	download			20240131	122514	cgh	20240131	122542	cgh	N	\N	\N	\N
cgh	yMBvZpm+fxZerN4gm19urvRuaAE=	cgh_f1	cgh_s	50012	2	20240104	133000	cgh	20240112	091811	cgh	N	\N	\N	\N
\.


--
-- TOC entry 3612 (class 0 OID 16479)
-- Dependencies: 238
-- Data for Name: incdthealthscreeninglogtbl; Type: TABLE DATA; Schema: incd; Owner: postgres
--

COPY incd.incdthealthscreeninglogtbl ("timestamp", case_id, report_no, create_date, create_time, create_username, modify_date, modify_time, modify_username, isdc, dc_date, dc_time, dc_username, record_date, record_time, age, pa_vi, pa_walk, pa_mi, rda_food_fv, rda_food_sd, drink, quit_drink, so_show_drink, frequency_drink, help_quit_drink, cage_drink, cage_annoyed_drink, cage_guilty_drink, cage_morning_drink, cage_suggest, smoke, quit_smoke, cigar, frequency_cigar, marijuana, frequency_marijuana, cigarette, frequency_cigarette, mixed, frequency_mixed, vapes, frequency_vapes, tried_quit_smoke, help_quit_smoke, ip_do_things, feeling, phq_score, height, weight, bmi, waist_circum, sbp, dbp, pulse, visceral_fat, body_fat, rbs, fbs, cholesterol, hba1c, protein, remark, cv, kidney, diabetes, no_diseases, cv_risk_score, dm_risk_age, dm_risk_family, dm_risk_waist, dm_risk_pa, dm_risk_food, dm_risk_med, dm_risk_bg, dm_risk_bmi, dm_risk_score, ref_polyclinic, ref_nurse, ref_fnp, ref_pnp, ref_doctor, ref_nutritionist, ref_physical_activity, ref_cdsmp, ref_pharec, ref_specialist, ref_internist, ref_nephrologist, ref_ophthalmologist, ref_podiatry, follow_up_month, receive_date, receive_time, receive_case_id, receive_report_no, status, user_district_id, user_community_id, center_out, cholesterol_hl, spo2, device_name, receive_modify_date, receive_modify_time) FROM stdin;
\.


--
-- TOC entry 3613 (class 0 OID 16487)
-- Dependencies: 239
-- Data for Name: incdthealthscreeningtbl; Type: TABLE DATA; Schema: incd; Owner: postgres
--

COPY incd.incdthealthscreeningtbl (case_id, report_no, create_date, create_time, create_username, modify_date, modify_time, modify_username, isdc, dc_date, dc_time, dc_username, record_date, record_time, age, pa_vi, pa_walk, pa_mi, rda_food_fv, rda_food_sd, drink, quit_drink, so_show_drink, frequency_drink, help_quit_drink, cage_drink, cage_annoyed_drink, cage_guilty_drink, cage_morning_drink, cage_suggest, smoke, quit_smoke, cigar, frequency_cigar, marijuana, frequency_marijuana, cigarette, frequency_cigarette, mixed, frequency_mixed, vapes, frequency_vapes, tried_quit_smoke, help_quit_smoke, ip_do_things, feeling, phq_score, height, weight, bmi, waist_circum, sbp, dbp, pulse, visceral_fat, body_fat, rbs, fbs, cholesterol, hba1c, protein, remark, cv, kidney, diabetes, no_diseases, cv_risk_score, dm_risk_age, dm_risk_family, dm_risk_waist, dm_risk_pa, dm_risk_food, dm_risk_med, dm_risk_bg, dm_risk_bmi, dm_risk_score, ref_polyclinic, ref_nurse, ref_fnp, ref_pnp, ref_doctor, ref_nutritionist, ref_physical_activity, ref_cdsmp, ref_pharec, ref_specialist, ref_internist, ref_nephrologist, ref_ophthalmologist, ref_podiatry, follow_up_month, receive_date, receive_time, receive_case_id, receive_report_no, status, user_district_id, user_community_id, center_out, cholesterol_hl, spo2, device_name, receive_modify_date, receive_modify_time) FROM stdin;
\.


--
-- TOC entry 3614 (class 0 OID 16494)
-- Dependencies: 240
-- Data for Name: incdthomevisitlogtbl; Type: TABLE DATA; Schema: incd; Owner: postgres
--

COPY incd.incdthomevisitlogtbl ("timestamp", case_id, report_no, record_date, record_time, age, feeling, sbp, dbp, rbs, rbs_mmol, fbs, fbs_mmol, spo2, temperature, pulse, respiration, medical_condition, medical_other_mental, medical_other_kidney, medical_other_heart, medical_other_copd, medication, medication_yes, medication_yes_freq, exercise, exercise_freq, rda_food_fv, rda_food_sd, drink, drink_quit, drink_social, drink_freq, drink_help_quit, wound, dressing, footcare_assessment, footcare_education, footcare_refer, education_medication, education_exercise, education_nutrition, education_demonstration, referral, referral_date, remark, user_district_id, user_community_id, device_name, status, create_date, create_time, create_username, modify_date, modify_time, modify_username, isdc, dc_date, dc_time, dc_username, receive_date, receive_time, receive_modify_date, receive_modify_time) FROM stdin;
\.


--
-- TOC entry 3615 (class 0 OID 16503)
-- Dependencies: 241
-- Data for Name: incdthomevisittbl; Type: TABLE DATA; Schema: incd; Owner: postgres
--

COPY incd.incdthomevisittbl (case_id, report_no, record_date, record_time, age, feeling, sbp, dbp, rbs, rbs_mmol, fbs, fbs_mmol, spo2, temperature, pulse, respiration, medical_condition, medical_other_mental, medical_other_kidney, medical_other_heart, medical_other_copd, medication, medication_yes, medication_yes_freq, exercise, exercise_freq, rda_food_fv, rda_food_sd, drink, drink_quit, drink_social, drink_freq, drink_help_quit, wound, dressing, footcare_assessment, footcare_education, footcare_refer, education_medication, education_exercise, education_nutrition, education_demonstration, referral, referral_date, remark, user_district_id, user_community_id, device_name, status, create_date, create_time, create_username, modify_date, modify_time, modify_username, isdc, dc_date, dc_time, dc_username, receive_date, receive_time, receive_modify_date, receive_modify_time) FROM stdin;
\.


--
-- TOC entry 3616 (class 0 OID 16510)
-- Dependencies: 242
-- Data for Name: incdthomevisitwoundlogtbl; Type: TABLE DATA; Schema: incd; Owner: postgres
--

COPY incd.incdthomevisitwoundlogtbl ("timestamp", case_id, report_no, wound_sort, wound_length, wound_width, wound_depth) FROM stdin;
2026-01-22 04:04:21.687972	20260115000110	H202601210158460027	1	3.0	3.1	3.2
2026-01-22 04:04:21.687972	20260115000110	H202601210158460027	2	55	51	\N
2026-01-22 23:11:57.097852	20260115000110	H202601210158460027	1	3.1	3.1	3.2
2026-01-22 23:11:57.097852	20260115000110	H202601210158460027	2	55	51	\N
2026-01-23 01:29:03.307146	20260115000110	H202601210158460027	1	3.1	3.1	3.2
2026-01-23 01:29:03.307146	20260115000110	H202601210158460027	2	5.1	5.2	\N
2026-01-23 01:46:46.984276	20260115000110	H202601210158460027	1	3.1	3.1	3.2
2026-01-23 01:46:46.984276	20260115000110	H202601210158460027	2	5.1	5.2	\N
2026-01-23 03:27:53.821616	20260115000110	H202601210158460027	1	3.1	3.1	3.2
2026-01-23 03:27:53.821616	20260115000110	H202601210158460027	2	5.1	5.2	\N
2026-01-23 03:28:36.045949	20260115000110	H202601210158460027	1	3.1	3.1	3.2
2026-01-23 03:28:36.045949	20260115000110	H202601210158460027	2	5.1	5.2	\N
2026-01-23 04:04:36.87582	20260115000110	H202601210158460027	1	3.1	3.1	3.2
2026-01-23 04:04:36.87582	20260115000110	H202601210158460027	2	5.1	5.2	\N
2026-01-23 04:32:26.978155	20260115000110	H202601210158460027	1	3.1	3.1	3.2
2026-01-23 04:32:26.978155	20260115000110	H202601210158460027	2	5.1	5.2	\N
2026-01-23 04:40:15.327574	20260115000110	H202601210158460027	1	3.1	3.1	3.2
2026-01-23 04:40:15.327574	20260115000110	H202601210158460027	2	5.1	5.2	\N
2026-01-26 23:12:51.86619	20260115000110	H202601262312290033	1	1	\N	\N
2026-01-26 23:19:09.301426	20251217000107	H202601262318440034	1	4.1	4.2	4.3
2026-01-26 23:19:24.82823	20260115000110	H202601262312290033	1	1	\N	\N
2026-03-05 01:28:26.830691	20260130000127	H202601300236130073	1	\N	\N	\N
2026-03-11 05:10:04.994607	20260130000127	H202603110501030115	1	\N	\N	\N
2026-03-11 05:13:25.008719	20260311000130	H202603110512290116	1	\N	\N	\N
2026-03-11 05:14:59.393118	20260311000130	H202603110512290116	1	\N	\N	\N
2026-03-12 04:16:37.762355	20260130000127	H202603110501030115	1	\N	\N	\N
2026-03-13 00:47:22.616897	20260311000130	H202603122346470119	1	\N	\N	\N
2026-03-13 00:47:22.616897	20260311000130	H202603122346470119	2	\N	\N	\N
2026-03-13 02:04:17.120249	20260311000130	H202603122346470119	1	\N	\N	\N
2026-03-13 02:10:23.992839	20260311000130	H202603122346470119	1	\N	\N	\N
\.


--
-- TOC entry 3617 (class 0 OID 16518)
-- Dependencies: 243
-- Data for Name: incdthomevisitwoundtbl; Type: TABLE DATA; Schema: incd; Owner: postgres
--

COPY incd.incdthomevisitwoundtbl (case_id, report_no, wound_sort, wound_length, wound_width, wound_depth, image_name) FROM stdin;
20260115000110	H202601210158460027	1	3.1	3.1	3.2	H202601210158460027_1.jpg
20260115000110	H202601210158460027	2	5.1	5.2	\N	H202601210158460027_2.jpg
20260115000110	H202601262042550032	1	1	2	3	H202601262042550032_1.jpg
20251217000107	H202601262318440034	1	4.1	4.2	4.3	H202601262318440034_1.png
20260115000110	H202601262312290033	1	1	\N	\N	H202601262312290033_1.jpg
20260115000110	H202601272140250035	1	1	1	1	H202601272140250035_1.jpg
	H202601272237130036	1	10	11	12	H202601272237130036_1.jpg
	H202601272237130036	2	13	14	15	H202601272237130036_2.jpg
20260127000113	H202601272243120037	1	1	1	1	H202601272243120037_1.jpg
20260127000113	H202601272300290040	1	1.0	2.0	3.0	H202601272300290040_1.png
20260127000113	H202601272302380041	1	1	2	3	H202601272302380041_1.jpg
20260127000113	H202601272302380041	3	4	5	6	H202601272302380041_3.jpg
20260127000113	H202601272303450042	1	3	2	1	H202601272303450042_1.png
20260127000113	H202601272303450042	4	1	2	3	H202601272303450042_4.png
20260129000120	H202601292142010047	1	1	1	1	H202601292142010047_1.jpg
20260129000121	H202601292245210048	1	\N	\N	\N	H202601292245210048_1.jpg
20260129000121	H202601292245210048	2	\N	\N	\N	H202601292245210048_2.jpg
20260129000121	H202601292249410049	1	1	1	1	H202601292249410049_1.png
20260129000121	H202601292249410049	4	2	2	2	H202601292249410049_4.png
	H202601292256210050	1	1	1	1	H202601292256210050_1.jpg
20260130000128	H202601300243200074	1	1	13	31	H202601300243200074_1.jpg
20260130000128	H202601300243200074	5	5	5	5	H202601300243200074_5.jpg
20260130000127	H202603050128260077	1	1.5	1.6	1.7	H202603050128260077_1.jpg
20260130000127	H202603050128260078	1	2	2	2	'
20260130000127	H202601300236130073	1	\N	\N	\N	H202601300236130073_1.jpg
20260311000130	H202603110512290116	1	\N	\N	\N	H202603110512290116_1.jpg
20260130000127	H202603110501030115	1	1	1	1	H202603110501030115_1.jpg
20260130000127	H202603120421220118	1	1	2	3	202603/H202603120421220118_1.jpg
20260311000130	H202603110513250117	1	\N	\N	\N	H202603110513250117_1.png
20260311000130	H202603110513250117	2	\N	\N	\N	H202603110513250117_2.png
\.


--
-- TOC entry 3618 (class 0 OID 16524)
-- Dependencies: 244
-- Data for Name: incdtreportuselogtbl; Type: TABLE DATA; Schema: incd; Owner: postgres
--

COPY incd.incdtreportuselogtbl ("timestamp", user_class, report_no, ip, use_date, use_time, use_username) FROM stdin;
1726023365958	D	3	10.19.14.6	20240910	225605	cgh
1726451397980	RD	1	10.19.10.168	20240915	214957	cgh
1726729191728	D	2	10.10.148.35	20240919	025951	cgh
1726729201127	D	3	10.10.148.35	20240919	030001	cgh
1726729223639	D	2	10.10.148.35	20240919	030023	cgh
1731377778990	D	2	10.19.10.238	20241111	211618	cgh
1731377982558	D	2	10.19.10.238	20241111	211942	cgh
1731377992540	D	2	10.19.10.238	20241111	211952	cgh
1732686401414	RD	1	10.19.10.46	20241127	004641	cgh
1732865233559	D	2	10.10.151.190	20241129	022713	cgh
1732868973808	RQ	1	10.19.10.46	20241129	032933	cgh
1732868988725	D	2	10.19.10.46	20241129	032948	cgh
1733187247209	RQ	1	10.10.90.140	20241202	195407	cgh
1733187259373	RD	1	10.10.90.140	20241202	195419	cgh
1733187341568	D	2	10.10.90.140	20241202	195541	cgh
1739415237378	D	2	10.19.14.2	20250212	215357	cgh
1741838891512	D	3	10.19.10.46	20250313	000811	cgh
1751936049390	D	10	10.19.10.46	20250707	205409	cgh
1751936210140	D	6	10.19.10.46	20250707	205650	cgh
1751936418222	RQ	3	10.19.10.46	20250707	210018	cgh
1751936564552	RQ	5	10.19.10.46	20250707	210244	cgh
1751936640241	RQ	4	10.19.10.46	20250707	210400	cgh
1751936718964	RQ	3	10.19.10.46	20250707	210518	cgh
1757040520766	D	3	10.19.10.46	20250904	224840	cgh
1757040537584	D	3	10.19.10.46	20250904	224857	cgh
1757040544789	D	3	10.19.10.46	20250904	224904	cgh
1757041763505	D	3	10.19.10.46	20250904	230923	cgh
1757043498770	D	2	10.19.10.46	20250904	233818	cgh
1757895199839	D	5	10.19.10.46	20250914	201319	cgh
1773303262568	RQ	6	10.19.14.7	20260312	041422	cgh
\.


--
-- TOC entry 3619 (class 0 OID 16530)
-- Dependencies: 245
-- Data for Name: incdtsysloginlogtbl; Type: TABLE DATA; Schema: incd; Owner: postgres
--

COPY incd.incdtsysloginlogtbl (login_date, logi_time, username, ip) FROM stdin;
20240125	104928	cgh	10.10.15.135
20240129	215917	cgh	49.216.25.121
20240130	110641	cgh	69.80.2.157
20240130	110717	cgh	69.80.2.157
20240130	220734	cgh	69.80.2.144
20240131	085104	cgh	211.75.130.80
20240131	085431	cgh	10.19.10.46
20240131	092215	cgh	223.137.129.223
20240131	092415	cgh	211.75.130.80
20240131	093206	cgh	223.137.129.223
20240131	101545	cgh	10.19.10.46
20240131	105122	cgh	211.75.130.80
20240131	122417	cgh	10.19.10.46
20240131	122552	download	10.19.10.46
20240131	131111	cgh	211.75.130.80
20240131	163825	cgh	10.19.10.46
20240131	164313	cgh	10.19.10.46
20240131	164350	cgh	10.19.10.46
20240131	164414	download	10.19.10.46
20240201	162213	download	10.19.10.46
20240207	095827	cgh	10.19.10.46
20240207	095832	cgh	10.19.10.46
20240207	100354	cgh	10.19.10.46
20240207	100404	cgh	10.19.10.46
20240207	100754	cgh	10.19.10.46
20240207	100801	test	10.19.10.46
20240207	100824	01	10.19.10.46
20240207	100843	cgh	10.19.10.46
20240207	100927	cgh	10.19.10.46
20240207	102327	cgh	10.19.10.46
20240214	035714	cgh	69.80.2.144
20240214	151504	cgh	10.19.10.46
20240214	213128	cgh	69.80.31.111
20240214	220719	cgh	69.80.31.111
20240215	034727	cgh	69.80.31.111
20240215	044409	cgh	69.80.31.111
20240215	091251	cgh	172.17.0.1
20240215	211414	cgh	69.80.31.111
20240215	233536	cgh	69.80.31.111
20240216	020907	cgh	69.80.31.111
20240216	024549	cgh	69.80.31.111
20240216	053415	cgh	172.17.0.1
20240216	221614	cgh	69.80.31.111
20240219	003134	cgh	220.128.158.26
20240219	021523	cgh	220.128.158.26
20240219	031926	cgh	220.128.158.26
20240219	042357	cgh	220.128.158.26
20240219	050944	cgh	220.128.158.26
20240219	212009	cgh	69.80.31.111
20240219	220557	cgh	209.59.91.131
20240220	043027	cgh	69.80.2.144
20240220	044444	cgh	220.128.158.26
20240220	044502	cgh	220.128.158.26
20240220	052602	cgh	220.128.158.26
20240220	141728	cgh	10.19.10.46
20240220	141751	cgh	10.19.10.46
20240221	003523	cgh	60.245.120.6
20240221	023022	cgh	69.80.31.111
20240221	031149	cgh	220.128.158.26
20240221	153800	cgh	223.137.124.139
20240221	224341	cgh	69.80.2.144
20240223	211039	cgh	69.80.31.111
20240226	230759	test	114.44.159.152
20240226	230814	cgh	114.44.159.152
20240226	231003	test	114.44.159.152
20240227	000401	cgh	114.44.159.152
20240227	000510	test	114.44.159.152
20240227	024531	cgh	209.59.91.185
20240227	025022	cgh	69.80.31.111
20240227	032013	cgh	69.80.2.144
20240227	035421	cgh	69.80.2.144
20240227	082649	cgh	10.19.10.46
20240227	103314	test	114.44.159.152
20240227	103315	cgh	69.80.2.157
20240227	103321	cgh	114.44.159.152
20240227	141019	cgh	211.75.130.80
20240227	141330	test	223.137.124.139
20240227	141419	test	223.137.124.139
20240227	141430	test	223.137.124.139
20240227	161129	cgh	10.19.14.4
20240227	161240	cgh	10.19.14.4
20240227	162208	cgh	211.75.130.80
20240227	210004	cgh	69.80.31.111
20240227	210557	cgh	69.80.31.111
20240227	223100	cgh	209.59.91.184
20240227	225034	cgh	209.59.91.184
20240228	001046	cgh	69.80.31.111
20240228	025627	cgh	69.80.31.111
20240229	023403	cgh	69.80.2.144
20240301	005735	cgh	114.44.135.160
20240301	100515	cgh	211.75.130.80
20240301	104714	cgh	211.75.130.80
20240301	112237	cgh	211.75.130.80
20240301	161342	test	223.137.124.139
20240301	161356	test	223.137.124.139
20240301	221955	cgh	65.48.170.164
20240302	023147	cgh	65.48.170.164
20240304	091046	cgh	10.19.10.46
20240305	143257	cgh	211.75.130.80
20240305	144129	cgh	10.19.10.46
20240305	151838	cgh	211.75.130.80
20240305	152121	cgh	10.19.10.46
20240306	000810	test	60.245.120.6
20240307	230628	cgh	69.80.31.111
20240308	001609	cgh	114.44.133.156
20240308	140230	cgh	211.75.130.80
20240308	171514	cgh	211.75.130.80
20240308	232855	cgh	69.80.31.111
20240311	143210	cgh	10.19.10.46
20240311	155542	cgh	10.19.10.46
20240311	163838	cgh	10.19.10.46
20240311	165320	cgh	10.19.10.46
20240311	170036	cgh	10.19.10.46
20240311	170228	cgh	10.19.10.46
20240312	105147	cgh	10.19.10.46
20240312	105230	cgh	10.19.10.46
20240312	105309	cgh	10.19.10.46
20240312	105326	cgh	10.19.10.46
20240312	105334	cgh	10.19.10.46
20240312	105343	cgh	10.19.10.46
20240312	105359	cgh	10.19.10.46
20240312	105454	cgh	10.19.10.46
20240312	105524	cgh	10.19.10.46
20240312	105623	cgh	10.19.10.46
20240312	110403	cgh	10.19.10.46
20240312	110435	cgh	10.19.10.46
20240312	110506	cgh	10.19.10.46
20240312	110516	cgh	10.19.10.46
20240312	110544	cgh	10.19.10.46
20240312	214831	cgh	49.216.50.67
20240312	215038	cgh	69.80.2.144
20240312	215124	cgh	69.80.2.144
20240312	215137	cgh	69.80.31.111
20240312	224109	cgh	69.80.31.111
20240313	215014	test	60.245.120.6
20240313	215414	cgh	114.44.132.166
20240313	222650	cgh	114.44.132.166
20240313	223019	test	60.245.120.6
20240313	223150	cgh	60.245.120.6
20240314	085520	cgh	10.19.10.46
20240314	101228	cgh	10.19.10.46
20240314	110444	cgh	10.19.10.46
20240314	115304	cgh	10.19.10.46
20240314	133337	cgh	10.19.10.46
20240314	133425	cgh	10.19.10.46
20240314	225406	cgh	69.80.31.111
20240314	235748	cgh	69.80.31.111
20240315	090715	cgh	211.75.130.80
20240315	115631	cgh	10.19.10.46
20240315	135453	cgh	10.19.10.46
20240315	135915	cgh	10.19.10.46
20240315	174001	cgh	10.19.10.46
20240315	175100	cgh	10.19.10.46
20240315	212327	cgh	65.48.170.164
20240315	225422	cgh	65.48.170.164
20240315	233352	cgh	65.48.170.164
20240316	025734	cgh	209.59.91.150
20240318	083705	cgh	10.19.10.46
20240318	083902	cgh	10.19.10.46
20240319	084631	cgh	10.19.10.46
20240319	084835	cgh	10.19.10.46
20240319	162318	cgh	10.19.10.46
20240319	164920	cgh	10.19.10.46
20240320	092242	cgh	10.19.10.46
20240320	212048	cgh	206.214.16.198
20240320	215756	cgh	204.145.147.146
20240320	215831	cgh	209.59.91.142
20240321	012747	cgh	206.214.16.198
20240321	013334	cgh	206.214.16.198
20240321	031208	cgh	69.80.2.142
20240321	080648	cgh	10.19.10.46
20240321	173023	cgh	10.19.10.46
20240321	220257	cgh	69.80.31.111
20240322	014346	cgh	65.48.170.164
20240322	040425	cgh	69.80.2.144
20240322	083647	cgh	10.19.10.46
20240322	145643	cgh	10.19.10.46
20240322	161953	cgh	10.19.10.46
20240325	223240	cgh	69.80.31.111
20240325	224851	cgh	69.80.31.111
20240326	033128	cgh	69.80.31.111
20240401	000132	cgh	114.44.162.66
20240401	140709	test	114.136.29.163
20240401	140720	cgh	114.136.29.163
20240402	110347	cgh	60.248.164.137
20240402	111834	download	60.248.164.137
20240403	043200	cgh	69.80.2.144
20240409	085104	test	211.75.130.80
20240409	085114	cgh	211.75.130.80
20240409	085216	cgh	211.75.130.80
20240409	105448	cgh	211.75.130.80
20240409	114153	cgh	211.75.130.80
20240409	230915	cgh	69.80.31.111
20240412	161740	cgh	211.75.130.80
20240413	003710	cgh	114.44.140.235
20240413	011055	cgh	114.44.140.235
20240413	015637	cgh	69.80.2.144
20240413	040217	cgh	69.80.2.144
20240414	214515	cgh	114.44.140.235
20240415	213355	cgh	69.80.31.111
20240418	002806	cgh	69.80.31.111
20240418	021301	cgh	69.80.31.111
20240418	032636	cgh	69.80.31.111
20240419	114332	cgh	223.137.158.203
20240421	212702	cgh	114.44.152.104
20240422	074724	cgh	69.80.2.157
20240423	184726	cgh	10.19.10.46
20240423	193917	cgh	10.19.10.46
20240423	200421	cgh	10.19.10.46
20240423	210107	cgh	118.169.15.65
20240423	210820	cgh	69.80.31.111
20240423	210848	cgh	69.80.31.111
20240423	210852	cgh	118.169.15.65
20240423	211208	cgh	69.80.31.111
20240424	185009	cgh	10.19.10.46
20240424	185010	cgh	10.19.10.46
20240424	185853	cgh	10.19.10.46
20240424	185859	cgh	10.19.10.46
20240424	185929	cgh	10.19.10.46
20240425	225617	cgh	114.44.139.21
20240426	021553	cgh	24.92.145.66
20240426	100850	cgh	223.137.158.203
20240426	102815	cgh	10.19.10.46
20240426	105652	cgh	223.137.158.203
20240426	110106	cgh	10.19.10.46
20240426	110147	cgh	10.19.10.46
20240426	135817	cgh	10.19.10.46
20240426	142642	cgh	10.19.10.46
20240426	143412	cgh	10.19.10.46
20240426	145818	cgh	10.19.10.46
20240426	145949	cgh	10.19.10.46
20240426	172207	cgh	211.75.130.80
20240426	231559	cgh	114.44.139.21
20240429	084037	cgh	10.19.10.46
20240429	084728	cgh	10.19.10.46
20240429	092703	cgh	10.19.10.46
20240429	135844	cgh	10.19.10.46
20240429	141348	cgh	10.19.10.46
20240429	151522	cgh	10.19.10.46
20240429	152220	cgh	10.19.10.46
20240429	155905	cgh	10.19.10.46
20240429	161654	cgh	10.19.10.46
20240429	175709	cgh	10.19.10.46
20240429	180925	cgh	10.19.10.46
20240429	210545	cgh	65.48.170.164
20240429	215614	cgh	69.80.31.111
20240429	224347	cgh	69.80.31.111
20240429	225516	cgh	69.80.31.111
20240429	232050	cgh	10.10.2.171
20240429	232232	cgh	65.48.170.164
20240429	232711	cgh	69.80.31.111
20240430	020215	cgh	10.19.10.46
20240430	020427	cgh	10.19.10.46
20240430	020741	cgh	10.19.10.46
20240430	020823	cgh	10.19.10.46
20240430	021249	cgh	10.19.10.46
20240430	021454	cgh	69.80.31.111
20240430	084928	cgh	10.19.10.49
20240430	124822	cgh	114.44.129.111
20240501	211242	cgh	1.160.96.95
20240503	024334	cgh	114.44.129.111
20240503	101043	cgh	211.75.130.80
20240503	110622	cgh	125.227.36.79
20240503	120547	cgh	211.75.130.80
20240503	122157	cgh	114.136.173.169
20240503	174651	cgh	10.19.10.46
20240503	221447	cgh	114.44.147.196
20240503	234814	cgh	114.44.147.196
20240507	050602	cgh	69.80.2.218
20240515	100001	cgh	10.19.10.238
20240528	102537	cgh	10.19.10.46
20240528	112932	cgh	10.19.10.46
20240528	122536	cgh	10.19.10.46
20240528	134224	cgh	10.19.10.46
20240528	160023	cgh	10.19.10.46
20240528	165147	cgh	211.75.130.80
20240528	172959	cgh	10.19.10.46
20240603	011609	cgh	65.48.170.164
20240604	094654	cgh	10.19.10.46
20240605	021052	cgh	65.48.170.164
20240607	163313	cgh	101.12.158.142
20240607	164631	cgh	10.19.10.46
20240607	224134	cgh	69.80.31.111
20240611	092404	cgh	49.216.137.206
20240611	102518	cgh	49.216.137.206
20240611	120642	cgh	49.216.137.206
20240611	121050	cgh	10.19.10.46
20240611	121312	cgh	49.216.137.206
20240611	122404	cgh	0:0:0:0:0:0:0:1
20240611	124927	cgh	10.19.10.46
20240611	143134	cgh	49.216.163.2
20240611	145307	cgh	10.19.14.5
20240611	153238	cgh	49.216.163.2
20240612	225419	cgh	69.80.31.111
20240614	102737	cgh	69.80.2.157
20240617	083133	cgh	10.19.10.46
20240619	223710	cgh	69.80.2.144
20240620	014906	cgh	69.80.2.144
20240620	222418	cgh	10.19.10.46
20240624	042855	cgh	10.19.10.46
20240715	231717	cgh	10.19.14.8
20240820	032315	cgh	10.19.14.4
20240825	205430	cgh	10.19.10.46
20240902	025246	cgh	10.19.10.238
20240902	025745	cgh	10.19.10.238
20240902	220427	cgh	10.19.10.73
20240904	215525	cgh	10.19.10.73
20240910	214053	cgh	10.19.10.168
20240910	214358	cgh	10.19.14.6
20240910	222315	cgh	10.19.14.6
20240910	230013	cgh	10.19.10.168
20240910	233126	cgh	10.19.10.168
20240911	034254	cgh	10.19.14.5
20240911	043701	cgh	10.19.10.46
20240911	050706	cgh	10.19.14.6
20240912	035113	cgh	10.19.14.5
20240913	033934	cgh	10.19.10.168
20240913	035020	cgh	10.19.14.4
20240913	041152	cgh	10.19.10.168
20240913	044521	cgh	10.19.14.4
20240913	045212	cgh	10.19.10.168
20240915	211836	cgh	10.19.10.46
20240915	214944	cgh	10.19.10.168
20240915	220405	cgh	10.19.14.4
20240916	025434	cgh	10.19.10.46
20240916	050353	cgh	10.19.14.9
20240917	211651	cgh	10.19.10.46
20240917	221917	cgh	10.19.10.168
20240917	225902	cgh	10.19.14.9
20240917	230611	cgh	10.19.14.9
20240917	231922	cgh	10.19.10.168
20240917	234723	cgh	10.19.14.6
20240918	000607	cgh	10.19.14.7
20240918	002803	cgh	10.19.14.9
20240918	013613	cgh	10.19.10.46
20240918	014247	cgh	10.19.14.9
20240918	015610	cgh	10.19.14.6
20240918	031801	cgh	10.19.14.9
20240918	074736	cgh	10.19.10.168
20240918	222257	cgh	10.19.10.168
20240918	225005	cgh	10.19.14.10
20240918	233935	cgh	10.19.10.46
20240918	234458	cgh	10.19.10.73
20240918	235848	cgh	10.19.14.10
20240919	000608	cgh	10.19.14.10
20240919	002903	cgh	10.19.14.9
20240919	003106	cgh	10.19.14.10
20240919	013614	cgh	10.19.10.73
20240919	025202	cgh	10.10.148.35
20240919	042256	cgh	10.19.14.10
20240919	043909	cgh	10.19.10.168
20240919	052305	cgh	10.19.10.168
20240919	052322	cgh	10.19.10.73
20240919	214406	cgh	10.19.14.9
20240920	002341	cgh	10.19.14.9
20240920	022120	cgh	10.19.14.9
20240920	040324	cgh	10.19.14.9
20240920	040639	cgh	10.19.14.9
20240920	042111	cgh	10.19.14.9
20240920	052617	cgh	10.19.14.4
20240923	032812	cgh	10.19.10.73
20240923	042000	cgh	10.19.14.9
20240923	045913	cgh	10.19.14.9
20240923	052112	cgh	10.19.14.8
20240924	023348	cgh	10.19.14.9
20240924	064706	cgh	10.19.10.46
20240924	073443	cgh	10.19.10.46
20240924	084034	cgh	10.19.10.46
20240924	230734	cgh	10.19.14.12
20240925	014745	cgh	10.19.14.12
20240925	033915	cgh	10.19.14.12
20240925	040817	cgh	10.19.14.1
20240925	042501	cgh	10.19.14.12
20240925	042753	cgh	10.19.14.1
20240925	042758	cgh	10.19.14.12
20240925	042857	cgh	10.19.14.1
20240925	043008	cgh	10.19.14.3
20240925	043010	cgh	10.19.14.12
20240925	044859	cgh	10.19.14.12
20240925	053645	cgh	10.19.14.1
20240925	063347	cgh	10.19.14.1
20240925	225947	cgh	10.19.10.73
20240926	014749	cgh	10.19.10.46
20240926	020506	cgh	10.19.14.8
20240926	024025	cgh	10.19.10.46
20240927	051832	cgh	10.19.10.168
20241001	021507	cgh	10.19.10.168
20241001	024615	cgh	10.19.14.7
20241001	025450	cgh	10.19.14.7
20241001	034059	cgh	10.19.14.3
20241001	050929	cgh	10.19.14.3
20241003	020101	cgh	10.10.2.184
20241006	223437	cgh	10.19.14.3
20241007	015605	cgh	10.19.10.46
20241007	022556	cgh	10.19.10.46
20241110	212133	cgh	10.19.10.46
20241111	010431	cgh	10.19.14.7
20241111	211524	cgh	10.19.10.238
20241111	212503	cgh	10.19.10.238
20241111	223957	cgh	10.19.10.238
20241127	004635	cgh	10.19.10.46
20241128	022235	cgh	10.19.10.46
20241128	204807	cgh	10.19.10.238
20241128	211342	cgh	10.19.10.46
20241129	021041	cgh	10.10.151.190
20241129	021111	cgh	10.10.151.190
20241129	021347	cgh	10.10.151.190
20241129	021409	cgh	10.10.151.190
20241129	032839	cgh	10.19.10.46
20241202	020151	cgh	10.19.10.46
20241202	195318	cgh	10.10.90.140
20241202	195648	cgh	10.10.90.140
20241202	202508	cgh	10.19.10.46
20241203	013503	cgh	10.19.10.46
20241222	224708	cgh	10.19.10.46
20241222	224709	cgh	10.19.10.46
20241222	230250	cgh	10.19.10.46
20241222	230609	cgh	10.19.10.46
20241223	011313	cgh	10.19.14.2
20241223	211112	cgh	10.19.10.46
20250205	223755	cgh	10.19.10.46
20250206	003830	cgh	10.19.10.238
20250206	022526	cgh	10.19.10.46
20250212	212831	cgh	10.19.14.2
20250217	215113	cgh	10.19.14.4
20250225	210937	cgh	10.19.10.46
20250310	001153	cgh	10.19.10.46
20250310	001154	cgh	10.19.10.46
20250312	032648	cgh	10.19.14.7
20250313	000739	cgh	10.19.10.46
20250313	202107	cgh	10.19.10.46
20250317	014823	cgh	10.19.10.73
20250317	034953	cgh	10.19.10.73
20250317	211103	cgh	10.19.10.73
20250321	014750	cgh	10.19.10.46
20250321	015523	cgh	10.19.10.73
20250324	223340	cgh	10.19.10.46
20250326	210312	cgh	10.19.10.46
20250410	052448	cgh	10.19.10.73
20250410	233247	cgh	10.19.10.73
20250411	025058	cgh	10.19.10.73
20250417	211126	cgh	10.19.10.46
20250417	212532	cgh	10.19.10.46
20250421	235958	cgh	10.19.10.73
20250429	020937	cgh	10.19.10.46
20250512	105102	cgh	0:0:0:0:0:0:0:1
20250513	135104	cgh	0:0:0:0:0:0:0:1
20250513	015317	cgh	10.19.14.7
20250516	031019	cgh	10.19.10.46
20250527	171456	cgh	0:0:0:0:0:0:0:1
20250527	172624	cgh	0:0:0:0:0:0:0:1
20250527	052711	cgh	10.19.14.7
20250528	134020	cgh	0:0:0:0:0:0:0:1
20250528	150857	cgh	0:0:0:0:0:0:0:1
20250528	154826	cgh	0:0:0:0:0:0:0:1
20250528	171921	cgh	0:0:0:0:0:0:0:1
20250529	093010	cgh	0:0:0:0:0:0:0:1
20250529	134044	cgh	0:0:0:0:0:0:0:1
20250529	150817	cgh	0:0:0:0:0:0:0:1
20250530	151301	cgh	0:0:0:0:0:0:0:1
20250605	222504	cgh	10.19.10.46
20250609	110325	cgh	0:0:0:0:0:0:0:1
20250707	041350	cgh	10.19.10.46
20250707	204043	cgh	10.19.10.46
20250709	202219	cgh	10.19.10.46
20250710	015020	cgh	10.19.10.73
20250715	220157	cgh	10.19.10.73
20250717	205850	cgh	10.19.10.46
20250718	021017	cgh	10.10.148.60
20250721	002005	cgh	10.19.14.4
20250721	040217	cgh	10.19.14.4
20250721	223839	cgh	10.19.10.46
20250722	044632	cgh	10.19.10.46
20250724	214341	cgh	10.19.14.2
20250724	234426	cgh	10.19.10.46
20250730	021644	cgh	10.19.10.46
20250730	045908	cgh	10.19.10.46
20250810	230115	cgh	10.19.14.2
20250812	145025	cgh	0:0:0:0:0:0:0:1
20250812	213355	cgh	10.19.14.4
20250812	214149	cgh	10.19.14.4
20250812	222237	cgh	10.19.14.4
20250813	050113	cgh	10.19.14.2
20250814	204247	cgh	10.19.10.46
20250817	231501	cgh	10.19.14.3
20250817	234755	cgh	10.19.14.1
20250825	223103	cgh	10.19.10.73
20250828	224348	cgh	10.19.10.73
20250904	224822	cgh	10.19.10.46
20250908	210918	cgh	10.19.10.46
20250908	223342	cgh	10.19.10.46
20250909	033111	cgh	10.19.10.46
20250914	201313	cgh	10.19.10.46
20250914	215715	cgh	10.19.14.7
20250914	220600	cgh	10.19.10.73
20250914	220703	cgh	10.19.14.11
20250918	203109	cgh	10.19.10.46
20250919	022745	cgh	10.19.14.7
20250919	024204	cgh	10.19.14.10
20251002	212134	cgh	10.19.14.6
20251002	213530	cgh	10.19.10.46
20251013	051417	cgh	10.19.14.4
20251015	020015	cgh	10.19.14.7
20251017	044516	cgh	10.19.14.8
20251030	034954	cgh	10.19.14.5
20251211	025835	cgh	10.19.10.73
20260114	033225	cgh	10.19.10.46
20260114	033437	cgh	10.19.10.73
20260118	201931	cgh	10.19.10.46
20260119	005908	cgh	10.19.10.73
20260119	011755	cgh	10.19.14.2
20260119	012046	cgh	10.19.14.2
20260119	022112	cgh	10.19.14.2
20260119	024254	cgh	10.19.10.73
20260121	015319	cgh	10.19.10.73
20260121	020402	cgh	10.19.14.8
20260121	151533	cgh	0:0:0:0:0:0:0:1
20260121	151831	cgh	0:0:0:0:0:0:0:1
20260121	151832	cgh	0:0:0:0:0:0:0:1
20260121	162458	cgh	0:0:0:0:0:0:0:1
20260122	085210	cgh	0:0:0:0:0:0:0:1
20260122	102912	cgh	0:0:0:0:0:0:0:1
20260122	103602	cgh	0:0:0:0:0:0:0:1
20260122	110121	cgh	0:0:0:0:0:0:0:1
20260122	112932	cgh	0:0:0:0:0:0:0:1
20260122	121715	cgh	0:0:0:0:0:0:0:1
20260122	010804	cgh	10.19.14.4
20260122	015917	cgh	10.19.14.4
20260122	151924	cgh	0:0:0:0:0:0:0:1
20260122	041104	cgh	10.19.14.4
20260126	140650	cgh	0:0:0:0:0:0:0:1
20260126	204233	cgh	10.19.14.2
20260126	212354	cgh	10.19.14.2
20260126	215710	cgh	10.19.14.5
20260126	221055	cgh	10.19.14.5
20260126	224036	cgh	10.19.14.2
20260126	230844	cgh	10.19.14.2
20260126	231230	cgh	10.19.14.5
20260126	231754	cgh	10.19.14.5
20260126	231806	cgh	10.19.14.2
20260127	213820	cgh	10.19.14.2
20260127	223236	cgh	10.19.14.4
20260129	224404	cgh	10.19.14.4
20260129	230004	cgh	10.19.10.46
20260129	230753	cgh	10.19.14.4
20260203	210852	cgh	10.19.14.3
20260204	100955	cgh	0:0:0:0:0:0:0:1
20260209	034538	cgh	10.19.14.1
20260212	214856	cgh	10.19.10.73
20260224	205624	cgh	10.19.14.3
20260225	022022	cgh	10.19.14.8
20260304	193130	cgh	10.19.10.46
20260311	050400	cgh	10.19.14.4
20260312	020728	cgh	10.19.14.7
20260312	030129	cgh	10.19.14.7
20260312	032821	cgh	10.19.14.7
20260312	033449	cgh	10.19.14.7
20260312	041411	cgh	10.19.14.7
20260312	042002	cgh	10.19.14.1
20260312	042322	cgh	10.19.14.1
20260312	234551	cgh	10.19.14.7
20260312	234554	cgh	10.19.14.7
20260312	234603	cgh	10.19.14.7
20260313	004653	cgh	10.19.14.7
20260313	020354	cgh	10.19.14.7
20260407	152257	cgh	0:0:0:0:0:0:0:1
20260426	095616	cgh	10.89.0.3
20260426	100842	cgh	10.89.0.3
20260426	100935	cgh	10.89.0.3
20260426	105721	cgh	10.89.0.3
20260426	142852	cgh	10.89.0.3
20260426	142859	cgh	10.89.0.3
20260426	145206	cgh	10.89.0.3
20260426	145209	cgh	10.89.0.3
20260426	145648	cgh	10.89.0.3
20260426	145717	cgh	10.89.0.3
20260426	151628	cgh	10.89.0.3
20260426	153357	cgh	10.89.0.3
20260426	153400	cgh	10.89.0.3
20260426	153402	cgh	10.89.0.3
20260427	141851	cgh	10.89.0.3
20260427	142110	cgh	10.89.0.3
\.


--
-- TOC entry 3620 (class 0 OID 16536)
-- Dependencies: 246
-- Data for Name: incdtuserrolelogtbl; Type: TABLE DATA; Schema: incd; Owner: postgres
--

COPY incd.incdtuserrolelogtbl ("timestamp", username, role_id, create_date, create_time, create_username, inactivate, inactivate_date, inactivate_time, inactivate_username) FROM stdin;
1706675142459	download		20240131	122514	cgh	N	\N	\N	\N
\.


--
-- TOC entry 3621 (class 0 OID 16542)
-- Dependencies: 247
-- Data for Name: incdtuserroletbl; Type: TABLE DATA; Schema: incd; Owner: postgres
--

COPY incd.incdtuserroletbl (username, role_id, create_date, create_time, create_username, inactivate, inactivate_date, inactivate_time, inactivate_username) FROM stdin;
cgh	incd000	20240109	150000	sys	N	\N	\N	\N
aping	incd000	20240125	105121	cgh	N	\N	\N	\N
download		20240131	122542	cgh	N	\N	\N	\N
test		20240221	154102	cgh	N	\N	\N	\N
Cgh1	incd000	20260224	205706	cgh	N	\N	\N	\N
\.


--
-- TOC entry 3635 (class 0 OID 0)
-- Dependencies: 220
-- Name: case_serial; Type: SEQUENCE SET; Schema: incd; Owner: postgres
--

SELECT pg_catalog.setval('incd.case_serial', 130, true);


--
-- TOC entry 3636 (class 0 OID 0)
-- Dependencies: 248
-- Name: report_no_home_visit_serial; Type: SEQUENCE SET; Schema: incd; Owner: postgres
--

SELECT pg_catalog.setval('incd.report_no_home_visit_serial', 119, true);


--
-- TOC entry 3637 (class 0 OID 0)
-- Dependencies: 249
-- Name: report_no_serial; Type: SEQUENCE SET; Schema: incd; Owner: postgres
--

SELECT pg_catalog.setval('incd.report_no_serial', 276, true);


--
-- TOC entry 3402 (class 2606 OID 16550)
-- Name: incdbappversiontbl incdbappversiontbl_pkey; Type: CONSTRAINT; Schema: incd; Owner: postgres
--

ALTER TABLE ONLY incd.incdbappversiontbl
    ADD CONSTRAINT incdbappversiontbl_pkey PRIMARY KEY (app_name);


--
-- TOC entry 3404 (class 2606 OID 24848)
-- Name: incdbcommunitytbl incdbcommunitytbl_pkey1; Type: CONSTRAINT; Schema: incd; Owner: postgres
--

ALTER TABLE ONLY incd.incdbcommunitytbl
    ADD CONSTRAINT incdbcommunitytbl_pkey1 PRIMARY KEY (community_id, district_id);


--
-- TOC entry 3406 (class 2606 OID 16554)
-- Name: incdbcountriestbl incdbcountriestbl_pkey1; Type: CONSTRAINT; Schema: incd; Owner: postgres
--

ALTER TABLE ONLY incd.incdbcountriestbl
    ADD CONSTRAINT incdbcountriestbl_pkey1 PRIMARY KEY (country_id);


--
-- TOC entry 3408 (class 2606 OID 24845)
-- Name: incdbdistricttbl incdbdistricttbl_pkey1; Type: CONSTRAINT; Schema: incd; Owner: postgres
--

ALTER TABLE ONLY incd.incdbdistricttbl
    ADD CONSTRAINT incdbdistricttbl_pkey1 PRIMARY KEY (district_id);


--
-- TOC entry 3410 (class 2606 OID 24851)
-- Name: incdbfacilitiestbl incdbfacilitiestbl_pkey1; Type: CONSTRAINT; Schema: incd; Owner: postgres
--

ALTER TABLE ONLY incd.incdbfacilitiestbl
    ADD CONSTRAINT incdbfacilitiestbl_pkey1 PRIMARY KEY (facility_id);


--
-- TOC entry 3412 (class 2606 OID 16562)
-- Name: incdbjobstbl incdbjobstbl_pkey1; Type: CONSTRAINT; Schema: incd; Owner: postgres
--

ALTER TABLE ONLY incd.incdbjobstbl
    ADD CONSTRAINT incdbjobstbl_pkey1 PRIMARY KEY (job_id);


--
-- TOC entry 3414 (class 2606 OID 24842)
-- Name: incdbmunicipalitiestbl incdbmunicipalitiestbl_pkey1; Type: CONSTRAINT; Schema: incd; Owner: postgres
--

ALTER TABLE ONLY incd.incdbmunicipalitiestbl
    ADD CONSTRAINT incdbmunicipalitiestbl_pkey1 PRIMARY KEY (municipality_id);


--
-- TOC entry 3416 (class 2606 OID 16566)
-- Name: incdbpatientbasiclogtbl incdbpatientbasiclogtbl_pkey1; Type: CONSTRAINT; Schema: incd; Owner: postgres
--

ALTER TABLE ONLY incd.incdbpatientbasiclogtbl
    ADD CONSTRAINT incdbpatientbasiclogtbl_pkey1 PRIMARY KEY ("timestamp", case_id);


--
-- TOC entry 3418 (class 2606 OID 16568)
-- Name: incdbpatientbasictbl incdbpatientbasictbl_pkey1; Type: CONSTRAINT; Schema: incd; Owner: postgres
--

ALTER TABLE ONLY incd.incdbpatientbasictbl
    ADD CONSTRAINT incdbpatientbasictbl_pkey1 PRIMARY KEY (case_id);


--
-- TOC entry 3420 (class 2606 OID 16570)
-- Name: incdbreportbasictbl incdbreportbasictbl_pkey; Type: CONSTRAINT; Schema: incd; Owner: postgres
--

ALTER TABLE ONLY incd.incdbreportbasictbl
    ADD CONSTRAINT incdbreportbasictbl_pkey PRIMARY KEY (report_no);


--
-- TOC entry 3422 (class 2606 OID 16572)
-- Name: incdbrulbinformationtbl incdbrulbinformationtbl_pkey; Type: CONSTRAINT; Schema: incd; Owner: postgres
--

ALTER TABLE ONLY incd.incdbrulbinformationtbl
    ADD CONSTRAINT incdbrulbinformationtbl_pkey PRIMARY KEY (id, userclass, serialno);


--
-- TOC entry 3426 (class 2606 OID 16574)
-- Name: incdbsysroleauthtbl incdbsyscharacterauthtbl_pkey; Type: CONSTRAINT; Schema: incd; Owner: postgres
--

ALTER TABLE ONLY incd.incdbsysroleauthtbl
    ADD CONSTRAINT incdbsyscharacterauthtbl_pkey PRIMARY KEY (role_id, fun_no);


--
-- TOC entry 3428 (class 2606 OID 16576)
-- Name: incdbsysroletbl incdbsyscharactertbl_pkey; Type: CONSTRAINT; Schema: incd; Owner: postgres
--

ALTER TABLE ONLY incd.incdbsysroletbl
    ADD CONSTRAINT incdbsyscharactertbl_pkey PRIMARY KEY (role_id);


--
-- TOC entry 3424 (class 2606 OID 16578)
-- Name: incdbsysfunctiontbl incdbsysfunctiontbl_pkey; Type: CONSTRAINT; Schema: incd; Owner: postgres
--

ALTER TABLE ONLY incd.incdbsysfunctiontbl
    ADD CONSTRAINT incdbsysfunctiontbl_pkey PRIMARY KEY (fun_no);


--
-- TOC entry 3430 (class 2606 OID 16580)
-- Name: incdbuserlogtbl incdbuserlogtbl_pkey; Type: CONSTRAINT; Schema: incd; Owner: postgres
--

ALTER TABLE ONLY incd.incdbuserlogtbl
    ADD CONSTRAINT incdbuserlogtbl_pkey PRIMARY KEY ("timestamp", username);


--
-- TOC entry 3432 (class 2606 OID 16582)
-- Name: incdbusertbl incdbusertbl_pkey; Type: CONSTRAINT; Schema: incd; Owner: postgres
--

ALTER TABLE ONLY incd.incdbusertbl
    ADD CONSTRAINT incdbusertbl_pkey PRIMARY KEY (username);


--
-- TOC entry 3434 (class 2606 OID 16584)
-- Name: incdthealthscreeninglogtbl incdthealthscreeninglogtbl_pkey; Type: CONSTRAINT; Schema: incd; Owner: postgres
--

ALTER TABLE ONLY incd.incdthealthscreeninglogtbl
    ADD CONSTRAINT incdthealthscreeninglogtbl_pkey PRIMARY KEY ("timestamp", case_id, report_no);


--
-- TOC entry 3436 (class 2606 OID 16586)
-- Name: incdthealthscreeningtbl incdthealthscreeningtbl_pkey; Type: CONSTRAINT; Schema: incd; Owner: postgres
--

ALTER TABLE ONLY incd.incdthealthscreeningtbl
    ADD CONSTRAINT incdthealthscreeningtbl_pkey PRIMARY KEY (case_id, report_no);


--
-- TOC entry 3438 (class 2606 OID 16588)
-- Name: incdthomevisittbl incdthomevisittbl_pkey; Type: CONSTRAINT; Schema: incd; Owner: postgres
--

ALTER TABLE ONLY incd.incdthomevisittbl
    ADD CONSTRAINT incdthomevisittbl_pkey PRIMARY KEY (case_id, report_no);


--
-- TOC entry 3440 (class 2606 OID 16590)
-- Name: incdthomevisitwoundtbl incdthomevisitwoundtbl_pkey; Type: CONSTRAINT; Schema: incd; Owner: postgres
--

ALTER TABLE ONLY incd.incdthomevisitwoundtbl
    ADD CONSTRAINT incdthomevisitwoundtbl_pkey PRIMARY KEY (case_id, report_no, wound_sort);


--
-- TOC entry 3442 (class 2606 OID 16592)
-- Name: incdtsysloginlogtbl incdtsysloginlogtbl_pkey; Type: CONSTRAINT; Schema: incd; Owner: postgres
--

ALTER TABLE ONLY incd.incdtsysloginlogtbl
    ADD CONSTRAINT incdtsysloginlogtbl_pkey PRIMARY KEY (login_date, logi_time, username);


--
-- TOC entry 3444 (class 2606 OID 16594)
-- Name: incdtuserrolelogtbl incdtusercharacterlogtbl_pkey; Type: CONSTRAINT; Schema: incd; Owner: postgres
--

ALTER TABLE ONLY incd.incdtuserrolelogtbl
    ADD CONSTRAINT incdtusercharacterlogtbl_pkey PRIMARY KEY ("timestamp", username, role_id);


--
-- TOC entry 3446 (class 2606 OID 16596)
-- Name: incdtuserroletbl incdtusercharactertbl_pkey; Type: CONSTRAINT; Schema: incd; Owner: postgres
--

ALTER TABLE ONLY incd.incdtuserroletbl
    ADD CONSTRAINT incdtusercharactertbl_pkey PRIMARY KEY (username, role_id);


--
-- TOC entry 3629 (class 0 OID 0)
-- Dependencies: 6
-- Name: SCHEMA incd; Type: ACL; Schema: -; Owner: pg_database_owner
--

GRANT ALL ON SCHEMA incd TO PUBLIC;


-- Completed on 2026-05-10 09:51:49

--
-- PostgreSQL database dump complete
--
