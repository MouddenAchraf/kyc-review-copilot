import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { provideRouter } from '@angular/router';

import { App } from './app';

describe('App', () => {
  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [App],
      providers: [provideHttpClient(), provideHttpClientTesting(), provideRouter([])],
    }).compileComponents();
  });

  it('affiche clairement le mode démo', async () => {
    const fixture = TestBed.createComponent(App);
    TestBed.inject(HttpTestingController)
      .expectOne('/api/dossiers/mode-extraction')
      .flush({ mode: 'demo', description: 'vérité terrain (sans IA)' });
    fixture.detectChanges();
    await fixture.whenStable();
    const texte = (fixture.nativeElement as HTMLElement).textContent;
    expect(texte).toContain('KYC Review Copilot');
    expect(texte).toContain('Mode démo (sans IA)');
    expect(texte).toContain('données sont fictives');
  });
});
