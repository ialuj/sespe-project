import { Routes } from '@angular/router';
import { SqlGeneratorComponent } from './features/sql-generator/sql-generator.component';

export const routes: Routes = [
  { path: '', component: SqlGeneratorComponent },
  { path: '**', redirectTo: '' },
];
