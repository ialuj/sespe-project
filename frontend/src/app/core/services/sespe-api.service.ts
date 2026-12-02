import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import {
  GenerateRequest,
  GenerateResponse,
  SchemaInfo,
} from '../../shared/models/generation-result.model';

@Injectable({ providedIn: 'root' })
export class SespeApiService {
  private http = inject(HttpClient);
  private baseUrl = '/api'; // relativo — funciona em dev (proxy) e prod (mesma origem)

  generate(req: GenerateRequest): Observable<GenerateResponse> {
    return this.http.post<GenerateResponse>(`${this.baseUrl}/generate`, req);
  }

  getSchema(): Observable<SchemaInfo> {
    return this.http.get<SchemaInfo>(`${this.baseUrl}/schema`);
  }

  health(): Observable<{ status: string }> {
    return this.http.get<{ status: string }>(`${this.baseUrl}/health`);
  }
}
