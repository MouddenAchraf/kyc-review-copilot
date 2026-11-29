import { Routes } from '@angular/router';

import { ListeDossiers } from './liste-dossiers/liste-dossiers';
import { RevueDossier } from './revue-dossier/revue-dossier';

export const routes: Routes = [
  { path: '', component: ListeDossiers, title: 'Dossiers · KYC Review Copilot' },
  { path: 'dossiers/:id', component: RevueDossier, title: 'Revue de dossier · KYC Review Copilot' },
  { path: '**', redirectTo: '' },
];
