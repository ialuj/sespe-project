export interface GenerateRequest {
  question: string;
  max_attempts?: number;
}

export interface GenerateResponse {
  ok: boolean;
  intent: string;
  sql: string;
  explanation: string;
  warnings: string[];
  errors: string[];
  tablesUsed: string[]; // ← camelCase
  attempts: number;
  ambiguityQuestion: string; // ← camelCase
}

export interface TableInfo {
  name: string;
  description: string;
  columns: number;
}

export interface SchemaInfo {
  dialect: string;
  schemaPrefix: string; // Spring Boot usa camelCase no JSON
  totalTables: number;
  tables: TableInfo[];
}
