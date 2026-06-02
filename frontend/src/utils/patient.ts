/** 移除 case_id 的 'C' 前綴（DB 儲存格式不含前綴，UI 顯示帶前綴） */
export const stripCaseIdPrefix = (caseId?: string | null): string =>
    caseId && caseId.startsWith('C') ? caseId.substring(1) : caseId || '';

/**
 * 依據出生日期字串計算年齡
 * @param birth YYYYMMDD 或 YYYY-MM-DD 格式
 * @returns 年齡數字，或無效時回傳空字串
 */
export const computeAge = (birth: string): number | string => {
    if (!birth) return '';
    const clean = String(birth).replace(/-/g, '');
    const formatted =
        clean.length === 8
            ? clean.substring(0, 4) + '-' + clean.substring(4, 6) + '-' + clean.substring(6, 8)
            : String(birth);
    const birthDate = new Date(formatted);
    if (isNaN(birthDate.getTime())) return '';
    const today = new Date();
    let age = today.getFullYear() - birthDate.getFullYear();
    const m = today.getMonth() - birthDate.getMonth();
    if (m < 0 || (m === 0 && today.getDate() < birthDate.getDate())) {
        age--;
    }
    return age < 0 ? '' : age;
};
