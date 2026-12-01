import { AfterViewInit, Component, OnInit, TemplateRef, ViewChild, computed, inject, signal } from '@angular/core';
import { DatePipe } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { MatTableDataSource, MatTableModule } from '@angular/material/table';
import { MatSort, MatSortModule } from '@angular/material/sort';
import { MatPaginator, MatPaginatorModule } from '@angular/material/paginator';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatButtonModule } from '@angular/material/button';
import { MatButtonToggleModule } from '@angular/material/button-toggle';
import { MatIconModule } from '@angular/material/icon';
import { MatMenuModule } from '@angular/material/menu';
import { MatTooltipModule } from '@angular/material/tooltip';
import { MatDialog, MatDialogModule, MatDialogRef } from '@angular/material/dialog';
import { MatSnackBar, MatSnackBarModule } from '@angular/material/snack-bar';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { MatDividerModule } from '@angular/material/divider';
import { KycApiService, apiErrorMessage } from '../services/kyc-api.service';
import { maskId, statusOf, toDate, downloadCsv } from '../shared/kyc-display-and-csv-helpers';

type StatusFilter = 'ALL' | 'PENDING' | 'VERIFIED' | 'REJECTED';

@Component({
  selector: 'app-all-records',
  imports: [
    DatePipe, FormsModule, RouterLink,
    MatTableModule, MatSortModule, MatPaginatorModule,
    MatFormFieldModule, MatInputModule, MatButtonModule, MatButtonToggleModule,
    MatIconModule, MatMenuModule, MatTooltipModule, MatDialogModule,
    MatSnackBarModule, MatProgressSpinnerModule, MatDividerModule
  ],
  templateUrl: './all-records.html',
  styleUrl: './all-records.css',
})
export class AllRecords implements OnInit, AfterViewInit {
  private kycService = inject(KycApiService);
  private dialog = inject(MatDialog);
  private snackBar = inject(MatSnackBar);
  private router = inject(Router);

  @ViewChild(MatSort) sort!: MatSort;
  @ViewChild(MatPaginator) paginator!: MatPaginator;
  @ViewChild('viewDialog') viewDialog!: TemplateRef<any>;
  @ViewChild('statusDialog') statusDialog!: TemplateRef<any>;
  @ViewChild('deleteDialog') deleteDialog!: TemplateRef<any>;

  displayedColumns = ['idNumber', 'name', 'idName', 'city', 'updatedAt', 'status', 'actions'];
  dataSource = new MatTableDataSource<any>([]);

  loading = signal(true);
  loadError = signal('');
  busy = signal(false);
  all = signal<any[]>([]);
  searchText = signal('');
  statusFilter = signal<StatusFilter>('ALL');
  visibleCount = signal(0);

  counts = computed(() => {
    const list = this.all();
    return {
      ALL: list.length,
      PENDING: list.filter(r => statusOf(r) === 'PENDING').length,
      VERIFIED: list.filter(r => statusOf(r) === 'VERIFIED').length,
      REJECTED: list.filter(r => statusOf(r) === 'REJECTED').length,
    };
  });

  // state used by the dialogs
  selected: any = null;
  pendingAction: 'VERIFIED' | 'REJECTED' = 'VERIFIED';
  remarks = '';

  maskId = maskId;
  statusOf = statusOf;
  toDate = toDate;

  ngOnInit() {
    this.dataSource.filterPredicate = (row, filter) => {
      const { text, status } = JSON.parse(filter);
      if (status !== 'ALL' && statusOf(row) !== status) return false;
      if (!text) return true;
      const hay = [row.idNumber, row.firstName, row.middleName, row.lastName, row.idName, row.city, row.state, row.mobileNumber]
        .filter(Boolean).join(' ').toLowerCase();
      return hay.includes(text);
    };
    this.dataSource.sortingDataAccessor = (row, col) => {
      switch (col) {
        case 'name': return this.fullName(row).toLowerCase();
        case 'status': return statusOf(row);
        case 'updatedAt': return toDate(row.updatedAt)?.getTime() ?? 0;
        default: return (row[col] ?? '').toString().toLowerCase();
      }
    };
    this.load();
  }

  ngAfterViewInit() {
    this.dataSource.sort = this.sort;
    this.dataSource.paginator = this.paginator;
  }

  load() {
    this.loading.set(true);
    this.loadError.set('');
    this.kycService.getAllKyc().subscribe({
      next: (rows) => {
        this.all.set(rows ?? []);
        this.dataSource.data = rows ?? [];
        this.applyFilter();
        this.loading.set(false);
      },
      error: (err) => {
        this.loading.set(false);
        this.loadError.set(apiErrorMessage(err, 'Could not load KYC records.'));
      }
    });
  }

  applyFilter() {
    this.dataSource.filter = JSON.stringify({
      text: this.searchText().trim().toLowerCase(),
      status: this.statusFilter()
    });
    this.paginator?.firstPage();
    this.visibleCount.set(this.dataSource.filteredData.length);
  }

  setSearch(value: string) { this.searchText.set(value); this.applyFilter(); }
  setStatus(value: StatusFilter) { this.statusFilter.set(value); this.applyFilter(); }

  fullName(r: any) {
    return [r.firstName, r.middleName, r.lastName].filter(Boolean).join(' ');
  }

  initials(r: any) {
    return ((r.firstName?.[0] ?? '') + (r.lastName?.[0] ?? '')).toUpperCase() || '?';
  }

  // ---------- actions ----------

  view(row: any) {
    this.selected = row;
    this.dialog.open(this.viewDialog, { width: '640px', autoFocus: false, panelClass: 'enterprise-dialog' });
  }

  edit(row: any) {
    this.router.navigate(['/update'], { queryParams: { id: row.idNumber } });
  }

  askStatus(row: any, action: 'VERIFIED' | 'REJECTED') {
    this.selected = row;
    this.pendingAction = action;
    this.remarks = '';
    this.dialog.open(this.statusDialog, { width: '480px', autoFocus: false, panelClass: 'enterprise-dialog' });
  }

  confirmStatus(ref: MatDialogRef<any>) {
    if (this.pendingAction === 'REJECTED' && !this.remarks.trim()) {
      this.toast('Please enter a reason for rejection.', true);
      return;
    }
    this.busy.set(true);
    this.kycService.updateStatus(this.selected.idNumber, this.pendingAction, this.remarks.trim() || undefined).subscribe({
      next: (updated: any) => {
        this.busy.set(false);
        ref.close();
        this.replaceRow(updated);
        this.toast(this.pendingAction === 'VERIFIED'
          ? `KYC of ${this.fullName(updated)} verified successfully`
          : `KYC of ${this.fullName(updated)} rejected`);
      },
      error: (err) => {
        this.busy.set(false);
        this.toast(apiErrorMessage(err, 'Could not change the status.'), true);
      }
    });
  }

  askDelete(row: any) {
    this.selected = row;
    this.dialog.open(this.deleteDialog, { width: '440px', autoFocus: false, panelClass: 'enterprise-dialog' });
  }

  confirmDelete(ref: MatDialogRef<any>) {
    this.busy.set(true);
    const id = this.selected.idNumber;
    this.kycService.deleteKyc(id).subscribe({
      next: () => {
        this.busy.set(false);
        ref.close();
        const rows = this.all().filter(r => r.idNumber !== id);
        this.all.set(rows);
        this.dataSource.data = rows;
        this.applyFilter();
        this.toast(`KYC record ${id} deleted`);
      },
      error: (err) => {
        this.busy.set(false);
        this.toast(apiErrorMessage(err, 'Could not delete the record.'), true);
      }
    });
  }

  exportCsv() {
    const rows = this.dataSource.filteredData;
    if (!rows.length) {
      this.toast('Nothing to export.', true);
      return;
    }
    downloadCsv(rows, `kyc-records-${new Date().toISOString().slice(0, 10)}.csv`);
    this.toast(`Exported ${rows.length} record(s) to CSV`);
  }

  private replaceRow(updated: any) {
    const rows = this.all().map(r => r.idNumber === updated.idNumber ? updated : r);
    this.all.set(rows);
    this.dataSource.data = rows;
    this.applyFilter();
  }

  private toast(message: string, error = false) {
    this.snackBar.open(message, 'Close', {
      duration: 3500,
      panelClass: error ? 'kyc-error-snackbar' : 'kyc-success-snackbar'
    });
  }
}
