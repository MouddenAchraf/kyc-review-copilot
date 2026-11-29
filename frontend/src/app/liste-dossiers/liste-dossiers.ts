import { Component, inject } from '@angular/core';
import { toSignal } from '@angular/core/rxjs-interop';
import { RouterLink } from '@angular/router';
import { catchError, of } from 'rxjs';

import { DossiersService } from '../dossiers.service';

@Component({
  selector: 'app-liste-dossiers',
  imports: [RouterLink],
  template: `
    <section class="carte">
      <h2>Dossiers à revoir</h2>
      @if (dossiers(); as liste) {
        @if (liste.length === 0) {
          <p>Aucun dossier. Le back est-il lancé ?</p>
        } @else {
          <p class="aide">
            Ouvrir un dossier lance son analyse : lecture des documents, contrôles de cohérence et score.
          </p>
          <ul class="grille">
            @for (id of liste; track id) {
              <li>
                <a [routerLink]="['/dossiers', id]">{{ id }}</a>
              </li>
            }
          </ul>
        }
      } @else {
        <p>Chargement…</p>
      }
    </section>
  `,
  styles: `
    .aide { color: var(--texte-doux); margin-top: 0; }
    .grille {
      list-style: none;
      padding: 0;
      margin: 0;
      display: grid;
      grid-template-columns: repeat(auto-fill, minmax(110px, 1fr));
      gap: 0.5rem;
    }
    .grille a {
      display: block;
      text-align: center;
      padding: 0.75rem;
      border: 1px solid var(--bordure);
      border-radius: var(--rayon);
      text-decoration: none;
      font-weight: 600;
    }
    .grille a:hover { border-color: var(--accent); background: #f0f5fb; }
  `,
})
export class ListeDossiers {
  private readonly service = inject(DossiersService);
  protected readonly dossiers = toSignal(this.service.lister().pipe(catchError(() => of([] as string[]))));
}
