import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { provideRouter } from '@angular/router';

import { AnalyseDossier } from '../modeles';
import { RevueDossier } from './revue-dossier';

const ANALYSE: AnalyseDossier = {
  dossierId: 'D014',
  dateRevue: '2026-12-01',
  formulaire: {
    nom: 'PETIT',
    prenom: 'Paul',
    dateNaissance: '1985-02-03',
    nationalite: 'Française',
    adresse: { rue: '73 Rue du Chat-qui-Pêche', codePostal: '69003', ville: 'Lyon', pays: 'France' },
    profession: 'Comptable',
    revenusAnnuelsEuros: 45000,
    origineDesFonds: 'Salaires',
    personnePolitiquementExposee: false,
  },
  pieceIdentite: {
    type: 'PASSEPORT',
    numero: 'X1',
    nom: 'PETIT',
    prenom: 'Paul',
    dateNaissance: '1985-02-03',
    nationalite: 'Française',
    dateDelivrance: '2020-01-01',
    dateExpiration: '2030-01-01',
  },
  justificatifDomicile: {
    emetteur: 'EDF',
    titulaire: 'Emma MERCIER',
    rue: '73 Rue du Chat-qui-Pêche',
    codePostal: '69003',
    ville: 'Lyon',
    dateEmission: '2026-11-27',
    montantTtc: '50,00 €',
  },
  alertes: [
    {
      code: 'NOM_DIFFERENT_SUR_JUSTIFICATIF',
      gravite: 'CRITIQUE',
      message: "Le titulaire du justificatif n'est pas le client.",
      preuve: 'Justificatif : Emma MERCIER / Client : Paul PETIT',
    },
  ],
  score: {
    points: 40,
    niveau: 'MOYEN',
    recommandation: 'ESCALADER',
    facteurs: [{ libelle: "Alerte : Le titulaire du justificatif n'est pas le client.", points: 40 }],
  },
};

describe('RevueDossier', () => {
  let http: HttpTestingController;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [RevueDossier],
      providers: [provideHttpClient(), provideHttpClientTesting(), provideRouter([])],
    }).compileComponents();
    http = TestBed.inject(HttpTestingController);
  });

  async function ouvrir() {
    const fixture = TestBed.createComponent(RevueDossier);
    fixture.componentRef.setInput('id', 'D014');
    fixture.detectChanges();
    http.expectOne('/api/dossiers/D014/analyse').flush(ANALYSE);
    http.expectOne('/api/dossiers/D014/decisions').flush([]);
    fixture.detectChanges();
    await fixture.whenStable();
    return fixture;
  }

  it("affiche l'alerte, sa preuve et la recommandation", async () => {
    const texte = ((await ouvrir()).nativeElement as HTMLElement).textContent;
    expect(texte).toContain("Le titulaire du justificatif n'est pas le client.");
    expect(texte).toContain('Emma MERCIER / Client : Paul PETIT');
    expect(texte).toContain('Escalader');
    expect(texte).toContain('Risque moyen');
  });

  it("exige un commentaire si l'analyste ne suit pas la recommandation", async () => {
    const fixture = await ouvrir();
    const el = fixture.nativeElement as HTMLElement;
    const boutonValider = Array.from(el.querySelectorAll<HTMLButtonElement>('button[role=radio]')).find(
      (b) => b.textContent?.trim() === 'Valider',
    )!;
    boutonValider.click();
    fixture.detectChanges();

    const enregistrer = Array.from(el.querySelectorAll<HTMLButtonElement>('button.principal'))[0];
    expect(el.textContent).toContain('obligatoire');
    expect(enregistrer.disabled).toBe(true);
  });

  it('enregistre la décision et l’ajoute à l’historique', async () => {
    const fixture = await ouvrir();
    const el = fixture.nativeElement as HTMLElement;
    Array.from(el.querySelectorAll<HTMLButtonElement>('button[role=radio]'))
      .find((b) => b.textContent?.trim() === 'Escalader')!
      .click();
    fixture.detectChanges();
    el.querySelector<HTMLButtonElement>('button.principal')!.click();

    const requete = http.expectOne('/api/dossiers/D014/decision');
    expect(requete.request.body).toEqual({
      decision: 'ESCALADER',
      commentaire: '',
      recommandationOutil: 'ESCALADER',
    });
    requete.flush({
      dossierId: 'D014',
      decision: 'ESCALADER',
      commentaire: '',
      recommandationOutil: 'ESCALADER',
      horodatage: '2026-11-29T21:00:00Z',
    });
    fixture.detectChanges();
    await fixture.whenStable();
    expect(el.textContent).toContain('Historique');
  });
});
