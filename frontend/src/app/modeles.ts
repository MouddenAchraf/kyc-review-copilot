/** Types renvoyés par l'API Spring Boot (mêmes noms que les records Java). */

export type Gravite = 'INFO' | 'MAJEURE' | 'CRITIQUE';
export type NiveauRisque = 'FAIBLE' | 'MOYEN' | 'ELEVE';
export type Recommandation = 'VALIDER' | 'DEMANDER_UN_COMPLEMENT' | 'ESCALADER';

export interface Adresse {
  rue: string;
  codePostal: string;
  ville: string;
  pays: string;
}

export interface FormulaireClient {
  nom: string;
  prenom: string;
  dateNaissance: string;
  nationalite: string;
  adresse: Adresse;
  profession: string;
  revenusAnnuelsEuros: number;
  origineDesFonds: string;
  personnePolitiquementExposee: boolean;
}

export interface PieceIdentiteExtraite {
  type: 'CARTE_IDENTITE' | 'PASSEPORT' | null;
  numero: string;
  nom: string;
  prenom: string;
  dateNaissance: string;
  nationalite: string;
  dateDelivrance: string;
  dateExpiration: string;
}

export interface JustificatifExtrait {
  emetteur: string;
  titulaire: string;
  rue: string;
  codePostal: string;
  ville: string;
  dateEmission: string;
  montantTtc: string;
}

export interface Alerte {
  code: string;
  gravite: Gravite;
  message: string;
  preuve: string;
}

export interface ScoreRisque {
  points: number;
  niveau: NiveauRisque;
  recommandation: Recommandation;
  facteurs: { libelle: string; points: number }[];
}

export interface AnalyseDossier {
  dossierId: string;
  dateRevue: string;
  formulaire: FormulaireClient;
  pieceIdentite: PieceIdentiteExtraite;
  justificatifDomicile: JustificatifExtrait;
  alertes: Alerte[];
  score: ScoreRisque;
}

export interface Decision {
  dossierId: string;
  decision: Recommandation;
  commentaire: string;
  recommandationOutil: Recommandation;
  horodatage: string;
}

export interface ModeExtraction {
  mode: 'claude' | 'demo';
  description: string;
}

export const LIBELLES: Record<string, string> = {
  FAIBLE: 'Risque faible',
  MOYEN: 'Risque moyen',
  ELEVE: 'Risque élevé',
  VALIDER: 'Valider',
  DEMANDER_UN_COMPLEMENT: 'Demander un complément',
  ESCALADER: 'Escalader',
  INFO: 'Info',
  MAJEURE: 'Majeure',
  CRITIQUE: 'Critique',
};
