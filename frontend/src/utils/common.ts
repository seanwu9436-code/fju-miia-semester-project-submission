/**
 * 醫療資料輸入範圍檢查工具
 */

export const validator = {
    // 身高檢查 (0-250 cm)
    checkHeight: (value: number): boolean => {
        if (value <= 0 || value > 250) {
            alert('Height should be >0 and <=250 cm.');
            return false;
        }
        return true;
    },

    // 體重檢查 (0-400 kg)
    checkWeight: (value: number): boolean => {
        if (value <= 0 || value > 400) {
            alert('Weight should be >0 and <=400 kg.');
            return false;
        }
        return true;
    },

    // 腰圍檢查 (0-250 cm)
    checkWaistCircum: (value: number): boolean => {
        if (value <= 0 || value > 250) {
            alert('Waist circumference should be >0 and <=250 cm.');
            return false;
        }
        return true;
    },

    // 收縮壓 SBP (0-280 mmHg)
    checkSbp: (value: number): boolean => {
        if (value <= 0 || value > 280) {
            alert('SBP should be >0 and <=280 mmHg.');
            return false;
        }
        return true;
    },

    // 舒張壓 DBP (0-180 mmHg)
    checkDbp: (value: number): boolean => {
        if (value <= 0 || value > 180) {
            alert('DBP should be >0 and <=180 mmHg.');
            return false;
        }
        return true;
    },

    // 脈搏 Pulse (0-180 bpm)
    checkPulse: (value: number): boolean => {
        if (value <= 0 || value > 180) {
            alert('Pulse should be >0 and <=180 bpm.');
            return false;
        }
        return true;
    },

    // 空腹血糖 FBS (0-600 mg/dL)
    checkFbs: (value: number): boolean => {
        if (value <= 0 || value > 600) {
            alert('FBS should be >0 and <=600 mg/dL.');
            return false;
        }
        return true;
    },

    // 隨機血糖 RBS (0-600 mg/dL)
    checkRbs: (value: number): boolean => {
        if (value <= 0 || value > 600) {
            alert('RBS should be >0 and <=600 mg/dL.');
            return false;
        }
        return true;
    },

    // 膽固醇 Cholesterol (0-500 mg/dL)
    checkCholesterol: (value: number): boolean => {
        if (value <= 0 || value > 500) {
            alert('Cholesterol should be >0 and <=500 mg/dL.');
            return false;
        }
        return true;
    },

    // 糖化血色素 HbA1c (0-15 %)
    checkHbA1c: (value: number): boolean => {
        if (value <= 0 || value > 15) {
            alert('HbA1c should be >0 and <=15 %.');
            return false;
        }
        return true;
    },
};
