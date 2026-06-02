-- migration_align_screening_types.sql
-- 目的：將 live incd.incdthealthscreeningtbl 中已漂移成 character varying 的數值/布林欄位，
--       校正回正規結構(localization_incdDataBase.sql 與後端 DAO Form HealthScreeningForm 的型別)，
--       使其與 incdthealthscreeninglogtbl 一致。
-- 成因：JPA entity HealthScreeningRecord 早期以 String 宣告這些欄位，在 dump 建表前由 ddl-auto 先建出 varchar。
--       entity 型別已修正；本腳本負責校正既有 live 資料表。
--
-- 安全性：
--   1. 轉型使用 NULLIF(btrim(...), '') 先把空字串/空白轉為 NULL，避免空字串轉數值失敗。
--   2. 對「已是目標型別」與「仍為 varchar」的欄位皆可重複執行(每次執行會重寫資料表，結果一致)。
--   3. 若 varchar 內存有非數值內容，該列轉型會失敗並整體 rollback；請先以下列查詢稽核：
--        SELECT report_no, age, height, weight, bmi, sbp, dbp, pulse, rbs, fbs, cholesterol, hba1c,
--               cv_risk_score, dm_risk_score, smoke
--        FROM incd.incdthealthscreeningtbl
--        WHERE NULLIF(btrim(age::text), '') !~ '^-?[0-9]+$';
--   4. 建議在交易中執行並先行備份。
-- 注意：不使用 DO/$$ dollar-quote，避免 SQL 自動格式化工具將 $$ 拆成 $ $ 造成語法錯誤。

BEGIN;

ALTER TABLE incd.incdthealthscreeningtbl
    ALTER COLUMN age TYPE integer USING NULLIF(btrim(age::text), '')::integer,
    ALTER COLUMN height TYPE numeric(5, 1) USING NULLIF(btrim(height::text), '')::numeric,
    ALTER COLUMN weight TYPE numeric(5, 1) USING NULLIF(btrim(weight::text), '')::numeric,
    ALTER COLUMN bmi TYPE numeric(4, 1) USING NULLIF(btrim(bmi::text), '')::numeric,
    ALTER COLUMN sbp TYPE integer USING NULLIF(btrim(sbp::text), '')::integer,
    ALTER COLUMN dbp TYPE integer USING NULLIF(btrim(dbp::text), '')::integer,
    ALTER COLUMN pulse TYPE integer USING NULLIF(btrim(pulse::text), '')::integer,
    ALTER COLUMN rbs TYPE numeric(10, 2) USING NULLIF(btrim(rbs::text), '')::numeric,
    ALTER COLUMN fbs TYPE numeric(10, 2) USING NULLIF(btrim(fbs::text), '')::numeric,
    ALTER COLUMN cholesterol TYPE numeric(10, 2) USING NULLIF(btrim(cholesterol::text), '')::numeric,
    ALTER COLUMN hba1c TYPE numeric(5, 2) USING NULLIF(btrim(hba1c::text), '')::numeric,
    ALTER COLUMN cv_risk_score TYPE integer USING NULLIF(btrim(cv_risk_score::text), '')::integer,
    ALTER COLUMN dm_risk_score TYPE integer USING NULLIF(btrim(dm_risk_score::text), '')::integer,
    ALTER COLUMN smoke TYPE boolean USING (
        CASE
            WHEN lower(btrim(smoke::text)) IN ('true', 't', '1', 'y', 'yes') THEN true
            WHEN NULLIF(btrim(smoke::text), '') IS NULL THEN NULL
            ELSE false
        END
    );

COMMIT;
