import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';

@Injectable({
  providedIn: 'root',
})
export class KycApiService {
  // Same address as the page: on your laptop proxy.conf.json forwards /api to localhost:8080,
  // on Vercel the rewrite in vercel.json forwards it to the Render backend.
  private apiUrl = '/api/kyc';

  constructor(private http: HttpClient) {}

  createKyc(data: any) {
    return this.http.post(`${this.apiUrl}/create`, data);
  }
  searchKyc(data: any) {
    return this.http.post(
      `${this.apiUrl}/search`,
      data
    );
  }
  updateKyc(idNumber: string, data: any) {
    return this.http.put(
      `${this.apiUrl}/update/${idNumber}`,
      data
    );
  }
  getKycById(idNumber: string) {

    return this.http.get(
      `${this.apiUrl}/search/${idNumber}`
    );

  }

  // ---------- New APIs ----------

  getAllKyc() {
    return this.http.get<any[]>(`${this.apiUrl}/kyc`);
  }

  getStats() {
    return this.http.get<KycStats>(`${this.apiUrl}/stats`);
  }

  updateStatus(idNumber: string, status: string, remarks?: string) {
    return this.http.put(`${this.apiUrl}/status/${idNumber}`, { status, remarks });
  }

  deleteKyc(idNumber: string) {
    return this.http.delete(`${this.apiUrl}/delete/${idNumber}`);
  }
}

export interface KycStats {
  total: number;
  pending: number;
  verified: number;
  rejected: number;
}

/** Turns an error from the backend into one readable sentence. */
export function apiErrorMessage(err: any, fallback: string): string {
  if (err?.status === 0) {
    return 'Cannot reach the server. Is the Spring Boot backend running? (A sleeping free server can take up to a minute to wake up.)';
  }
  const body = err?.error;
  if (body?.fieldErrors && Object.keys(body.fieldErrors).length) {
    return Object.values(body.fieldErrors).join(' • ');
  }
  if (body?.message) {
    return body.message;
  }
  return fallback;
}
