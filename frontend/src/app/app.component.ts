import { Component, inject, signal } from '@angular/core';

import { EntrepreneurResult, Report } from './models';
import { RevenueService } from './revenue.service';

type Tone = 'up' | 'down' | 'warn' | 'na';

@Component({
  selector: 'app-root',
  standalone: true,
  templateUrl: './app.component.html',
  styleUrl: './app.component.css',
})
export class AppComponent {
  private readonly api = inject(RevenueService);

  readonly report = signal<Report | null>(null);
  readonly loading = signal(true);
  readonly error = signal<string | null>(null);

  private readonly amountFormat = new Intl.NumberFormat('fr-FR', { maximumFractionDigits: 0 });
  private readonly percentFormat = new Intl.NumberFormat('fr-FR', {
    minimumFractionDigits: 2,
    maximumFractionDigits: 2,
    signDisplay: 'exceptZero',
  });

  constructor() {
    this.api.getReport().subscribe({
      next: (report) => {
        this.report.set(report);
        this.loading.set(false);
      },
      error: () => {
        this.error.set("Impossible de joindre l'API (http://localhost:8080). Le backend est-il lancé ?");
        this.loading.set(false);
      },
    });
  }

  amount(value: number | null): string {
    return value === null ? '–' : this.amountFormat.format(value);
  }

  percent(value: number | null): string {
    return value === null ? '—' : `${this.percentFormat.format(value)} %`;
  }

  /** Texte du badge d'évolution (jamais uniquement de la couleur : le signe et le texte portent le sens). */
  badge(e: EntrepreneurResult): string {
    switch (e.status) {
      case 'COMPUTED':
        return this.percent(e.evolutionPercent);
      case 'START_ZERO':
        return 'n/d (départ 0)';
      default:
        return 'n/d';
    }
  }

  tone(e: EntrepreneurResult): Tone {
    if (e.status !== 'COMPUTED' || e.evolutionPercent === null) {
      return 'na';
    }
    if (e.atypical) {
      return 'warn';
    }
    return e.evolutionPercent >= 0 ? 'up' : 'down';
  }

  groupTone(value: number | null): Tone {
    if (value === null) {
      return 'na';
    }
    return value >= 0 ? 'up' : 'down';
  }
}
