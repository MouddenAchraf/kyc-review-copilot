import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';

import { AnalyseDossier, Decision, ModeExtraction, Recommandation } from './modeles';

@Injectable({ providedIn: 'root' })
export class DossiersService {
  private readonly http = inject(HttpClient);
  private readonly api = '/api/dossiers';

  lister(): Observable<string[]> {
    return this.http.get<string[]>(this.api);
  }

  modeExtraction(): Observable<ModeExtraction> {
    return this.http.get<ModeExtraction>(`${this.api}/mode-extraction`);
  }

  /** Lance l'analyse : lecture des documents par l'IA, puis contrôles et score. */
  analyser(id: string): Observable<AnalyseDossier> {
    return this.http.post<AnalyseDossier>(`${this.api}/${id}/analyse`, null);
  }

  decisions(id: string): Observable<Decision[]> {
    return this.http.get<Decision[]>(`${this.api}/${id}/decisions`);
  }

  decider(
    id: string,
    decision: Recommandation,
    commentaire: string,
    recommandationOutil: Recommandation,
  ): Observable<Decision> {
    return this.http.post<Decision>(`${this.api}/${id}/decision`, {
      decision,
      commentaire,
      recommandationOutil,
    });
  }

  urlPieceIdentite(id: string): string {
    return `${this.api}/${id}/documents/piece-identite`;
  }

  urlJustificatif(id: string): string {
    return `${this.api}/${id}/documents/justificatif-domicile`;
  }
}
