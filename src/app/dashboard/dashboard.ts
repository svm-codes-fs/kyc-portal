import { Component, OnInit, TemplateRef, ViewChild, computed, inject, signal } from '@angular/core';
import { DatePipe } from '@angular/common';
import { RouterLink } from '@angular/router';
import { MatCardModule } from '@angular/material/card';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatRippleModule } from '@angular/material/core';
import { MatDividerModule } from '@angular/material/divider';
import { MatDialog, MatDialogModule } from '@angular/material/dialog';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { KycApiService, KycStats } from '../services/kyc-api.service';
import { statusOf, toDate, maskId } from '../shared/kyc-display-and-csv-helpers';

@Component({
  selector: 'app-dashboard',
  imports: [RouterLink, DatePipe, MatCardModule, MatButtonModule, MatIconModule, MatRippleModule, MatDividerModule, MatDialogModule, MatProgressSpinnerModule],
  templateUrl: './dashboard.html',
  styleUrl: './dashboard.css',
})
export class Dashboard implements OnInit {
  @ViewChild('checklistDialog') checklistDialog!: TemplateRef<any>;

  // ---- live dashboard data ----
  private kycService = inject(KycApiService);
  stats = signal<KycStats | null>(null);
  recent = signal<any[]>([]);
  statsLoading = signal(true);
  statsError = signal(false);

  statusOf = statusOf;
  toDate = toDate;
  maskId = maskId;

  pct = computed(() => {
    const s = this.stats();
    const t = s?.total || 0;
    const p = (n: number) => (t ? Math.round((n / t) * 100) : 0);
    return { verified: p(s?.verified ?? 0), pending: p(s?.pending ?? 0), rejected: p(s?.rejected ?? 0) };
  });

  /** CSS conic-gradient for the donut chart */
  donut = computed(() => {
    const s = this.stats();
    if (!s || !s.total) return 'conic-gradient(#E5E7EB 0 100%)';
    const v = (s.verified / s.total) * 100;
    const p = v + (s.pending / s.total) * 100;
    return `conic-gradient(#107C10 0 ${v}%, #D07A00 ${v}% ${p}%, #D13438 ${p}% 100%)`;
  });

  constructor(private dialog: MatDialog) {}

  ngOnInit() {
    this.loadDashboard();
  }

  loadDashboard() {
    this.statsLoading.set(true);
    this.statsError.set(false);
    this.kycService.getStats().subscribe({
      next: (s) => { this.stats.set(s); this.statsLoading.set(false); },
      error: () => { this.statsError.set(true); this.statsLoading.set(false); }
    });
    this.kycService.getAllKyc().subscribe({
      next: (rows) => {
        const sorted = [...(rows ?? [])].sort((a, b) =>
          (toDate(b.updatedAt)?.getTime() ?? 0) - (toDate(a.updatedAt)?.getTime() ?? 0));
        this.recent.set(sorted.slice(0, 5));
      },
      error: () => this.recent.set([])
    });
  }

  fullName(r: any) {
    return [r.firstName, r.lastName].filter(Boolean).join(' ');
  }

  openChecklist() {
    this.dialog.open(this.checklistDialog, {
      width: '600px',
      autoFocus: false,
      panelClass: 'enterprise-dialog'
    });
  }
}
