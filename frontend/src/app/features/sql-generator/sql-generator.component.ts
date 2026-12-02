import { Component, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { SespeApiService } from '../../core/services/sespe-api.service';
import {
  GenerateResponse,
  SchemaInfo,
} from '../../shared/models/generation-result.model';

@Component({
  selector: 'app-sql-generator',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './sql-generator.component.html',
  styleUrl: './sql-generator.component.scss',
})
export class SqlGeneratorComponent {
  private api = inject(SespeApiService);

  question = '';
  loading = signal(false);
  result = signal<GenerateResponse | null>(null);
  schema = signal<SchemaInfo | null>(null);
  copied = signal(false);
  error = signal<string | null>(null);

  exampleQuestions: string[] = [
    'Lista os 10 pagamentos de maior valor.',
    'Quantos utilizadores ativos existem por unidade orgânica?',
    'Atualiza o estado do pagamento 500 para CONCLUIDO.',
    'Cria uma view com os pagamentos concluídos do mês atual.',
    'Mostra as taxas por serviço com o preço acima da média.',
  ];

  constructor() {
    this.api.getSchema().subscribe({
      next: (s) => this.schema.set(s),
      error: () =>
        this.error.set(
          'Falha ao carregar schema. Verifica se o backend está a correr.'
        ),
    });
  }

  generate(): void {
    if (!this.question.trim() || this.loading()) return;
    this.loading.set(true);
    this.result.set(null);
    this.error.set(null);
    this.copied.set(false);

    this.api.generate({ question: this.question.trim() }).subscribe({
      next: (r) => {
        this.result.set(r);
        this.loading.set(false);
      },
      error: (e) => {
        this.error.set(
          e.error?.detail || e.error?.message || 'Erro ao gerar SQL.'
        );
        this.loading.set(false);
      },
    });
  }

  useExample(q: string): void {
    this.question = q;
    this.generate();
  }

  copySql(): void {
    const r = this.result();
    if (!r?.sql) return;
    navigator.clipboard.writeText(r.sql).then(() => {
      this.copied.set(true);
      setTimeout(() => this.copied.set(false), 2000);
    });
  }

  clear(): void {
    this.question = '';
    this.result.set(null);
    this.error.set(null);
  }

  onKeydown(event: KeyboardEvent): void {
    if (event.key === 'Enter' && (event.ctrlKey || event.metaKey)) {
      event.preventDefault();
      this.generate();
    }
  }
}
