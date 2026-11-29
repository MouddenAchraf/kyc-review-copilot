import { Component, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { toSignal } from '@angular/core/rxjs-interop';
import { catchError, of } from 'rxjs';

interface Ping {
  status: string;
  app: string;
}

@Component({
  selector: 'app-root',
  styleUrl: './app.scss',
  templateUrl: './app.html',
})
export class App {
  private readonly http = inject(HttpClient);

  /** Appelle le back au démarrage : "ok" si les deux parlent bien ensemble. */
  protected readonly backend = toSignal(
    this.http.get<Ping>('/api/ping').pipe(catchError(() => of(null))),
    { initialValue: undefined },
  );
}
