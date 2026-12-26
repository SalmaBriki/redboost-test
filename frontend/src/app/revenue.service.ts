import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';

import { Report } from './models';

@Injectable({ providedIn: 'root' })
export class RevenueService {
  private readonly http = inject(HttpClient);

  // Backend Spring Boot lancé en local (CORS autorise http://localhost:4200).
  private readonly apiUrl = 'http://localhost:8080/api/entrepreneurs';

  getReport(): Observable<Report> {
    return this.http.get<Report>(this.apiUrl);
  }
}
