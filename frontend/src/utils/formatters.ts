import { i18n } from '../i18n';

const t = (key: string): string => i18n.global.t(key);

export const getBooleanValue = (
    row: Record<string, unknown>,
    ...keys: string[]
): boolean | undefined => {
    for (const key of keys) {
        const val = row[key];
        if (val !== undefined && val !== null && val !== '') {
            if (val === true || val === 'true' || val === '1' || val === 1 || val === 'Y')
                return true;
            if (val === false || val === 'false' || val === '0' || val === 0 || val === 'N')
                return false;
        }
    }
    return undefined;
};

export const getVal = (row: Record<string, unknown>, ...keys: string[]): string => {
    for (const k of keys) {
        if (row[k] !== undefined && row[k] !== null && row[k] !== '') return String(row[k]);
    }
    return '';
};

export const formatSmoke = (row: Record<string, unknown>): string => {
    const quit = getBooleanValue(row, 'quit_smoke', 'QUIT_SMOKE');
    if (quit === true) return t('quit_smoke');
    const smoke = getBooleanValue(row, 'smoke', 'SMOKE');
    if (smoke === true) return t('yes');
    if (smoke === false) return t('no');
    return '';
};

export const formatDrink = (row: Record<string, unknown>): string => {
    const quit = getBooleanValue(row, 'quit_drink', 'QUIT_DRINK');
    if (quit === true) return t('quit_drink');
    const drink = getBooleanValue(row, 'so_show_drink', 'SO_SHOW_DRINK', 'drink', 'DRINK');
    if (drink === true) return t('yes');
    if (drink === false) return t('no');
    return '';
};

export const shouldRefer = (row: Record<string, unknown>): boolean => {
    return (
        getBooleanValue(row, 'cage_suggest', 'CAGE_SUGGEST') === true ||
        getBooleanValue(row, 'help_quit_smoke', 'HELP_QUIT_SMOKE') === true
    );
};

export const formatBP = (row: Record<string, unknown>): string => {
    const sbp = row.sbp !== undefined ? row.sbp : row.SBP;
    const dbp = row.dbp !== undefined ? row.dbp : row.DBP;
    if (sbp != null && dbp != null && sbp !== '' && dbp !== '') return `${sbp}/${dbp}`;
    return '';
};

export const formatCvdRisk = (row: Record<string, unknown>): string => {
    const val = row.cv_risk_score !== undefined ? row.cv_risk_score : row.CV_RISK_SCORE;
    if (val == null || val === '') return '-';
    const num = Number(val);
    if (num === 99) return '≥ 30%';
    return `${num}%`;
};

export const getCvdRiskSeverity = (
    row: Record<string, unknown>,
): 'success' | 'warn' | 'danger' | 'secondary' => {
    const val = row.cv_risk_score !== undefined ? row.cv_risk_score : row.CV_RISK_SCORE;
    if (val == null || val === '') return 'secondary';
    const num = Number(val);
    if (num < 10) return 'success';
    if (num < 20) return 'warn';
    return 'danger';
};

export const getDmRiskSeverity = (
    row: Record<string, unknown>,
): 'success' | 'warn' | 'danger' | 'secondary' => {
    const val = row.dm_risk_score !== undefined ? row.dm_risk_score : row.DM_RISK_SCORE;
    if (val == null || val === '') return 'secondary';
    const num = Number(val);
    if (num < 7) return 'success';
    if (num < 12) return 'warn';
    return 'danger';
};

export const getDmRiskLabel = (row: Record<string, unknown>): string => {
    const val = row.dm_risk_score !== undefined ? row.dm_risk_score : row.DM_RISK_SCORE;
    if (val == null || val === '') return '-';
    const num = Number(val);
    if (num < 7) return `${num} (低)`;
    if (num < 12) return `${num} (中)`;
    if (num < 15) return `${num} (高)`;
    if (num < 21) return `${num} (極高)`;
    return `${num} (非常高)`;
};

/** 將 row 中的日期欄位從 8 碼純數字格式（YYYYMMDD）轉為 YYYY-MM-DD */
export const formatRecordDate = (row: Record<string, unknown>): string => {
    const rawDate = getVal(row, 'record_date', 'RECORD_DATE');
    if (rawDate.length === 8 && !rawDate.includes('-')) {
        return `${rawDate.substring(0, 4)}-${rawDate.substring(4, 6)}-${rawDate.substring(6, 8)}`;
    }
    return rawDate;
};

/** 將日期字串（YYYYMMDD 或 YYYY-MM-DD）轉為斜線格式 YYYY/MM/DD */
export const formatDateToSlash = (dateStr?: string | null): string => {
    if (!dateStr) return '';
    if (dateStr.includes('-')) return dateStr.replace(/-/g, '/');
    if (dateStr.length < 8) return dateStr;
    return `${dateStr.substring(0, 4)}/${dateStr.substring(4, 6)}/${dateStr.substring(6, 8)}`;
};
