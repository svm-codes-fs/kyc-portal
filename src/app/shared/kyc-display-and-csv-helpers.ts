// Small helper functions shared by the dashboard and the All Records page.

/** Old records saved before the status feature have no status -> treat them as PENDING. */
export function statusOf(r: any): 'PENDING' | 'VERIFIED' | 'REJECTED' {
  const s = (r?.status || 'PENDING').toUpperCase();
  return s === 'VERIFIED' || s === 'REJECTED' ? s : 'PENDING';
}

/** Hides most of an ID number on screen, e.g. 482913570246 -> ••••••••0246 */
export function maskId(id: string | null | undefined): string {
  if (!id) return '';
  if (id.length <= 4) return id;
  return '•'.repeat(Math.min(id.length - 4, 8)) + id.slice(-4);
}

/** The backend may send dates as "2026-12-01T10:15:30" or as [2026,12,1,10,15,30]. */
export function toDate(v: any): Date | null {
  if (!v) return null;
  if (Array.isArray(v)) {
    const [y, mo, d, h = 0, mi = 0, s = 0] = v;
    return new Date(y, mo - 1, d, h, mi, s);
  }
  const d = new Date(v);
  return isNaN(d.getTime()) ? null : d;
}

const CSV_COLUMNS: [string, (r: any) => any][] = [
  ['ID Number', r => r.idNumber],
  ['Client Type', r => r.clientType],
  ['ID Type', r => r.idType],
  ['ID Name', r => r.idName],
  ['Prefix', r => r.prefix],
  ['First Name', r => r.firstName],
  ['Middle Name', r => r.middleName],
  ['Last Name', r => r.lastName],
  ['Gender', r => r.gender],
  ['Date of Birth', r => Array.isArray(r.dateOfBirth) ? r.dateOfBirth.join('-') : r.dateOfBirth],
  ['Mobile', r => r.mobileNumber],
  ['Email', r => r.emailAddress],
  ['Address', r => r.addressLine1],
  ['City', r => r.city],
  ['State', r => r.state],
  ['Country', r => r.country],
  ['Pin Code', r => r.pinCode],
  ['Status', r => statusOf(r)],
  ['Remarks', r => r.remarks],
  ['Last Updated', r => toDate(r.updatedAt)?.toLocaleString() ?? ''],
];

/** Builds a CSV file from the records and makes the browser download it. */
export function downloadCsv(rows: any[], fileName: string) {
  const esc = (v: any) => {
    const s = v == null ? '' : String(v);
    return /[",\n\r]/.test(s) ? '"' + s.replace(/"/g, '""') + '"' : s;
  };
  const lines = [CSV_COLUMNS.map(c => esc(c[0])).join(',')];
  for (const r of rows) {
    lines.push(CSV_COLUMNS.map(c => esc(c[1](r))).join(','));
  }
  // "﻿" lets Excel open the file with the right encoding
  const blob = new Blob(['﻿' + lines.join('\r\n')], { type: 'text/csv;charset=utf-8' });
  const url = URL.createObjectURL(blob);
  const a = document.createElement('a');
  a.href = url;
  a.download = fileName;
  a.click();
  URL.revokeObjectURL(url);
}
