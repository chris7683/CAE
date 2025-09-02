import { Component, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { HttpClient, HttpClientModule } from '@angular/common/http';
import { FormsModule } from '@angular/forms';

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [CommonModule, HttpClientModule, FormsModule],
  template: `
  <div class="container" style="max-width: 900px; margin: 24px auto;">
    <h2>Admin Dashboard</h2>
    <form (ngSubmit)="saveIncome()" #f="ngForm" style="display:flex; gap:12px; align-items:end; flex-wrap:wrap;">
      <div>
        <label>National ID</label>
        <input name="nationalId" [(ngModel)]="nationalId" required pattern="^\\d{14}$" />
      </div>
      <div>
        <label>Monthly Income</label>
        <input type="number" name="monthlyIncome" [(ngModel)]="monthlyIncome" min="0" step="0.01" required />
      </div>
      <button type="submit" [disabled]="f.invalid || saving()">{{ saving() ? 'Saving...' : 'Save' }}</button>
    </form>
    <div *ngIf="saveResult()" style="margin-top:8px; color: green;">Saved.</div>

    <hr />

    <h2>User Dashboard</h2>
    <form (ngSubmit)="getQuote()" #q="ngForm" style="display:flex; gap:12px; align-items:end; flex-wrap:wrap;">
      <div>
        <label>Enter National ID</label>
        <input name="qid" [(ngModel)]="queryId" required pattern="^\\d{14}$" />
      </div>
      <button type="submit" [disabled]="q.invalid || loading()">{{ loading() ? 'Checking...' : 'Check Max Loan' }}</button>
    </form>
    <div *ngIf="error()" style="color:#b00020; margin-top:8px;">{{ error() }}</div>

    <div *ngIf="quote()" style="margin-top:12px; border:1px solid #ddd; padding:12px; border-radius:8px;">
      <div><strong>Monthly Income:</strong> {{ quote()!.monthlyIncome | number:'1.2-2' }}</div>
      <div><strong>IO Score:</strong> {{ quote()!.ioScore | number:'1.2-2' }}</div>
      <div><strong>Max Loan:</strong> {{ quote()!.maxLoan | number:'1.2-2' }}</div>
    </div>
  </div>
  `
})
export class AppComponent {
  baseUrl = 'http://localhost:8080';
  nationalId = '';
  monthlyIncome: number | null = null;
  queryId = '';

  saving = signal(false);
  saveResult = signal(false);
  loading = signal(false);
  quote = signal<{ nationalId: string; monthlyIncome: number; ioScore: number; maxLoan: number } | null>(null);
  error = signal<string | null>(null);

  constructor(private http: HttpClient) {}

  saveIncome() {
    if (this.saving()) return;
    this.saving.set(true);
    this.saveResult.set(false);
    this.http.post(`${this.baseUrl}/api/admin/incomes`, {
      nationalId: this.nationalId,
      monthlyIncome: this.monthlyIncome
    }).subscribe({
      next: _ => { this.saveResult.set(true); this.saving.set(false); },
      error: _ => { this.error.set('Failed to save'); this.saving.set(false); }
    });
  }

  getQuote() {
    if (this.loading()) return;
    this.loading.set(true);
    this.error.set(null);
    this.quote.set(null);
    this.http.get<{ nationalId: string; monthlyIncome: number; ioScore: number; maxLoan: number }>(`${this.baseUrl}/api/loan/quote/${this.queryId}`)
      .subscribe({
        next: res => { this.quote.set(res); this.loading.set(false); },
        error: err => { this.error.set(err?.error?.message || 'Not found'); this.loading.set(false); }
      });
  }
}


