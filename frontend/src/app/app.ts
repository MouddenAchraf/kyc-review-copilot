import { Component, inject } from '@angular/core';
import { toSignal } from '@angular/core/rxjs-interop';
import { RouterLink, RouterOutlet } from '@angular/router';
import { catchError, of } from 'rxjs';

import { DossiersService } from './dossiers.service';

@Component({
  selector: 'app-root',
  imports: [RouterOutlet, RouterLink],
  templateUrl: './app.html',
  styleUrl: './app.scss',
})
export class App {
  private readonly service = inject(DossiersService);

  /** Indique si les documents sont lus par Claude ou par le mode démo (sans IA). */
  protected readonly mode = toSignal(this.service.modeExtraction().pipe(catchError(() => of(null))));
}
