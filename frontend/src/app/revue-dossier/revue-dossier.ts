import { Component, computed, inject, input, signal } from '@angular/core';
import { HttpErrorResponse } from '@angular/common/http';
import { DatePipe } from '@angular/common';
import { RouterLink } from '@angular/router';

import { DossiersService } from '../dossiers.service';
import { AnalyseDossier, Decision, LIBELLES, Recommandation } from '../modeles';

@Component({
  selector: 'app-revue-dossier',
  imports: [RouterLink, DatePipe],
  templateUrl: './revue-dossier.html',
  styleUrl: './revue-dossier.scss',
})
export class RevueDossier {
  private readonly service = inject(DossiersService);

  /** Lié automatiquement au paramètre :id de la route (withComponentInputBinding). */
  readonly id = input.required<string>();

  protected readonly libelles = LIBELLES;
  protected readonly choix: Recommandation[] = ['VALIDER', 'DEMANDER_UN_COMPLEMENT', 'ESCALADER'];

  protected readonly analyse = signal<AnalyseDossier | null>(null);
  protected readonly erreur = signal<string | null>(null);
  protected readonly chargement = signal(false);

  protected readonly decisionChoisie = signal<Recommandation | null>(null);
  protected readonly commentaire = signal('');
  protected readonly historique = signal<Decision[]>([]);
  protected readonly enregistrement = signal(false);

  protected readonly urlPiece = computed(() => this.service.urlPieceIdentite(this.id()));
  protected readonly urlJustificatif = computed(() => this.service.urlJustificatif(this.id()));

  /** L'analyste s'écarte de la recommandation : on lui demande de justifier. */
  protected readonly commentaireObligatoire = computed(() => {
    const a = this.analyse();
    const d = this.decisionChoisie();
    return !!a && !!d && d !== a.score.recommandation;
  });

  protected readonly peutEnregistrer = computed(
    () =>
      !!this.decisionChoisie() &&
      !this.enregistrement() &&
      (!this.commentaireObligatoire() || this.commentaire().trim().length > 0),
  );

  ngOnInit(): void {
    this.lancerAnalyse();
    this.service.decisions(this.id()).subscribe((h) => this.historique.set(h));
  }

  protected lancerAnalyse(): void {
    this.chargement.set(true);
    this.erreur.set(null);
    this.service.analyser(this.id()).subscribe({
      next: (a) => {
        this.analyse.set(a);
        this.chargement.set(false);
      },
      error: (e: HttpErrorResponse) => {
        this.erreur.set(e.error?.detail ?? "L'analyse a échoué. Le back est-il lancé ?");
        this.chargement.set(false);
      },
    });
  }

  protected enregistrer(): void {
    const a = this.analyse();
    const d = this.decisionChoisie();
    if (!a || !d) return;
    this.enregistrement.set(true);
    this.service.decider(this.id(), d, this.commentaire(), a.score.recommandation).subscribe({
      next: (decision) => {
        this.historique.update((h) => [...h, decision]);
        this.decisionChoisie.set(null);
        this.commentaire.set('');
        this.enregistrement.set(false);
      },
      error: () => this.enregistrement.set(false),
    });
  }

  protected identique(a: string | undefined, b: string | undefined): boolean {
    const n = (s: string | undefined) =>
      (s ?? '')
        .normalize('NFD')
        .replace(/\p{M}/gu, '')
        .toUpperCase()
        .replace(/[^A-Z0-9]+/g, ' ')
        .trim();
    return n(a) === n(b);
  }
}
