import { i18n } from '../i18n';
import {
    formatBP,
    formatCvdRisk,
    formatDateToSlash,
    formatDrink,
    formatRecordDate,
    formatSmoke,
    getDmRiskLabel,
    getVal,
    shouldRefer,
} from './formatters';
import { stripCaseIdPrefix } from './patient';

const t = (key: string): string => i18n.global.t(key);

const SHARED_CSS = `
    body {
        font-family: "PingFang TC", "Microsoft JhengHei", system-ui, -apple-system, sans-serif;
        color: #1e293b;
        margin: 20px;
        font-size: 11px;
        line-height: 1.4;
    }
    .header { text-align: center; margin-bottom: 20px; padding-bottom: 10px; }
    .header h1 { margin: 0; font-size: 22px; font-weight: 800; letter-spacing: 1px; }
    .header p  { margin: 6px 0 0 0; color: #64748b; font-size: 13px; font-weight: 500; }
    .patient-info {
        display: flex; justify-content: space-between;
        margin-bottom: 15px; padding: 10px 18px;
        border-radius: 8px;
    }
    .info-item { font-weight: 700; color: #334155; font-size: 12px; }
    .info-item span { font-weight: 500; margin-left: 4px; }
    table { width: 100%; border-collapse: collapse; margin-top: 10px; }
    th, td { border: 1px solid #cbd5e1; padding: 8px 6px; text-align: center; word-break: break-all; }
    th { background-color: #f1f5f9; color: #1e293b; font-weight: 700; font-size: 10.5px; }
    tr:nth-child(even) { background-color: #f8fafc; }
    tr:hover { background-color: #f1f5f9; }
    .footer { margin-top: 30px; padding-top: 10px; border-top: 1px solid #e2e8f0; text-align: right; color: #94a3b8; font-size: 10px; font-style: italic; }
    @media print { body { margin: 0; } @page { size: A4 landscape; margin: 0.8cm; } }
`;

const printNow = (html: string): void => {
    const win = window.open('', '_blank');
    if (!win) {
        alert(t('no_print_window'));
        return;
    }
    win.document.write(html);
    win.document.close();
    win.focus();
    setTimeout(() => {
        win.print();
        win.close();
    }, 500);
};

const printDate = (): string => {
    const now = new Date();
    return `${now.toLocaleDateString('zh-TW')} ${now.toLocaleTimeString('zh-TW', { hour: '2-digit', minute: '2-digit' })}`;
};

export const generateHealthScreeningPdf = (
    records: Record<string, unknown>[],
    caseId: string,
    modeLabel: string,
): void => {
    if (records.length === 0) {
        alert(t('no_records_to_export'));
        return;
    }

    const rawId = stripCaseIdPrefix(caseId);

    const rowsHtml = records
        .map(
            (row) => `
        <tr>
            <td style="font-weight:700;">${getVal(row, 'report_no', 'REPORT_NO')}</td>
            <td>${formatRecordDate(row)}</td>
            <td>${formatSmoke(row) || '-'}</td>
            <td>${formatDrink(row) || '-'}</td>
            <td>${getVal(row, 'height', 'HEIGHT') || '-'}</td>
            <td>${getVal(row, 'weight', 'WEIGHT') || '-'}</td>
            <td>${getVal(row, 'bmi', 'BMI') || '-'}</td>
            <td>${getVal(row, 'waist_circum', 'WAIST_CIRCUM') || '-'}</td>
            <td>${getVal(row, 'pulse', 'PULSE') || '-'}</td>
            <td>${formatBP(row) || '-'}</td>
            <td>${getVal(row, 'rbs', 'RBS') || '-'}</td>
            <td>${getVal(row, 'fbs', 'FBS') || '-'}</td>
            <td>${getVal(row, 'cholesterol', 'CHOLESTEROL') || '-'}</td>
            <td>${getVal(row, 'visceral_fat', 'VISCERAL_FAT') || '-'}</td>
            <td>${getVal(row, 'body_fat', 'BODY_FAT') || '-'}</td>
            <td>${formatCvdRisk(row)}</td>
            <td>${getDmRiskLabel(row)}</td>
            <td style="${shouldRefer(row) ? 'background-color:#fef08a;font-weight:700;color:#854d0e;' : ''}">
                ${shouldRefer(row) ? 'Y' : '-'}
            </td>
        </tr>
    `,
        )
        .join('');

    printNow(`<!DOCTYPE html><html><head><meta charset="utf-8">
<title>個案健康篩檢歷程報告 - C${rawId}</title>
<style>
    ${SHARED_CSS}
    .header { border-bottom: 3px double #3b82f6; }
    .header h1 { color: #1e3a8a; }
    .patient-info { background: #f8fafc; border: 1px solid #e2e8f0; }
    .info-item span { color: #2563eb; }
</style></head><body>
<div class="header">
    <h1>非傳染性慢性疾病管理系統</h1>
    <p>健康篩檢歷程報告 (${modeLabel})</p>
</div>
<div class="patient-info">
    <div class="info-item">個案編號 (Case ID):<span>C${rawId}</span></div>
    <div class="info-item">列印日期 (Print Date):<span>${printDate()}</span></div>
</div>
<table><thead><tr>
    <th style="width:11%;">報告編號</th><th style="width:8%;">紀錄日期</th>
    <th style="width:4%;">吸菸</th><th style="width:4%;">飲酒</th>
    <th style="width:5%;">身高(cm)</th><th style="width:5%;">體重(kg)</th>
    <th style="width:4%;">BMI</th><th style="width:5%;">腰圍(cm)</th>
    <th style="width:5%;">脈搏(bpm)</th><th style="width:7%;">血壓(mmHg)</th>
    <th style="width:6%;">RBS(mg/dL)</th><th style="width:6%;">FBS(mg/dL)</th>
    <th style="width:5%;">膽固醇</th><th style="width:5%;">內臟脂肪</th>
    <th style="width:5%;">體脂肪(%)</th><th style="width:5%;">CVD風險</th>
    <th style="width:10%;">糖尿病風險</th><th style="width:5%;">轉介</th>
</tr></thead><tbody>${rowsHtml}</tbody></table>
<div class="footer">系統版權所有 © 非傳染性慢性疾病管理系統</div>
</body></html>`);
};

const formatWoundsForPdf = (row: Record<string, unknown>): string => {
    const wounds = row.WOUNDS as WoundRecord[] | undefined;
    if (!wounds || wounds.length === 0) return '-';
    return wounds
        .map((w) => {
            const imgHtml = w.IMG
                ? `<img src="/images/${w.IMG}" style="width:40px;height:30px;object-fit:cover;border-radius:2px;border:1px solid #cbd5e1;vertical-align:middle;margin-right:4px;" />`
                : '';
            return `<div style="display:inline-flex;align-items:center;gap:4px;margin-right:12px;margin-bottom:4px;border:1px solid #f0fdfa;padding:2px 4px;border-radius:4px;background-color:#fafafa;">
            ${imgHtml}
            <span style="font-family:monospace;font-size:10px;font-weight:bold;color:#0f766e;">#${w.SORT}:</span>
            <span style="font-family:monospace;font-size:10px;color:#334155;">${w.L}×${w.W}×${w.D} cm</span>
        </div>`;
        })
        .join('');
};

export const generateHomeVisitPdf = (
    records: Record<string, unknown>[],
    caseId: string,
    modeLabel: string,
): void => {
    if (records.length === 0) {
        alert(t('no_records_to_export'));
        return;
    }

    const rawId = stripCaseIdPrefix(caseId);

    const rowsHtml = records
        .map(
            (row) => `
        <tr>
            <td style="font-weight:700;color:#0f766e;">${getVal(row, 'REPORT_NO')}</td>
            <td>${formatDateToSlash(getVal(row, 'RECORD_DATE'))}</td>
            <td>${formatBP(row) || '-'}</td>
            <td>${getVal(row, 'FBS') || '-'}</td>
            <td>${getVal(row, 'RBS') || '-'}</td>
            <td>${getVal(row, 'SPO2') ? getVal(row, 'SPO2') + '%' : '-'}</td>
            <td>${getVal(row, 'TEMPERATURE') ? getVal(row, 'TEMPERATURE') + '°C' : '-'}</td>
            <td>${getVal(row, 'PULSE') || '-'}</td>
            <td>${getVal(row, 'RESPIRATION') || '-'}</td>
            <td style="text-align:left;padding-left:8px;">${formatWoundsForPdf(row)}</td>
            <td style="text-align:left;padding-left:8px;color:#475569;">${getVal(row, 'REMARK') || '-'}</td>
        </tr>
    `,
        )
        .join('');

    printNow(`<!DOCTYPE html><html><head><meta charset="utf-8">
<title>個案居家訪視歷程報告 - C${rawId}</title>
<style>
    ${SHARED_CSS}
    .header { border-bottom: 3px double #0d9488; }
    .header h1 { color: #0f766e; }
    .patient-info { background: #f0fdfa; border: 1px solid #ccfbf1; }
    .info-item span { color: #0f766e; }
</style></head><body>
<div class="header">
    <h1>非傳染性慢性疾病管理系統</h1>
    <p>居家訪視歷程報告 (${modeLabel})</p>
</div>
<div class="patient-info">
    <div class="info-item">個案編號 (Case ID):<span>C${rawId}</span></div>
    <div class="info-item">列印日期 (Print Date):<span>${printDate()}</span></div>
</div>
<table><thead><tr>
    <th style="width:10%;">報告編號</th><th style="width:8%;">紀錄日期</th>
    <th style="width:8%;">血壓 (mmHg)</th><th style="width:7%;">飯前血糖 (mg/dL)</th>
    <th style="width:7%;">飯後血糖 (mg/dL)</th><th style="width:6%;">血氧 (%)</th>
    <th style="width:6%;">體溫 (°C)</th><th style="width:6%;">脈搏 (bpm)</th>
    <th style="width:6%;">呼吸 (次/分)</th><th style="width:24%;">傷口照護與尺寸 (L×W×D)</th>
    <th style="width:12%;">備註</th>
</tr></thead><tbody>${rowsHtml}</tbody></table>
<div class="footer">系統版權所有 © 非傳染性慢性疾病管理系統</div>
</body></html>`);
};
