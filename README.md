# KYC Review Copilot

[![CI](https://github.com/MouddenAchraf/kyc-review-copilot/actions/workflows/ci.yml/badge.svg)](https://github.com/MouddenAchraf/kyc-review-copilot/actions/workflows/ci.yml)
[![CodeQL](https://github.com/MouddenAchraf/kyc-review-copilot/actions/workflows/codeql.yml/badge.svg)](https://github.com/MouddenAchraf/kyc-review-copilot/actions/workflows/codeql.yml)

Assistant IA d'aide à la revue de dossiers KYC (Know Your Customer), construit avec **Java Spring Boot**, **Angular** et l'**API Claude**.

> ⚠️ Projet de démonstration. **Toutes les données sont fictives** : aucune vraie personne, aucune donnée d'un établissement réel.

![Écran de revue d'un dossier](docs/ecran-revue.png)

## Le problème

Un analyste KYC passe beaucoup de temps à relire des pièces d'identité et des justificatifs, à vérifier qu'ils sont cohérents entre eux, puis à rédiger une synthèse. Ce projet automatise la partie répétitive, et **l'analyste garde toujours la décision finale**.

## Ce que fait le MVP

1. **Chargement** d'un dossier : pièce d'identité (image), justificatif de domicile (PDF), formulaire client.
2. **Extraction** des informations par Claude, en JSON structuré.
3. **Contrôles de cohérence** déterministes en Java (nom identique partout, pièce non expirée, justificatif de moins de 3 mois...).
4. **Score de risque** par règles explicites et traçables, expliqué en langage clair par Claude.
5. **Écran de revue** Angular : synthèse, alertes, et décision de l'analyste (valider, demander un complément, escalader).

Prévu ensuite : RAG sur la réglementation LCB-FT (textes publics), filtrage sur une liste de sanctions fictive, journal d'audit, evals de la qualité de l'IA.

## Principe d'architecture

```
Angular  ──►  API Spring Boot (Java 21)  ──►  API Claude
                     │
                     └──►  PostgreSQL (dossiers, et pgvector pour le RAG)
```

L'IA **extrait et explique**. Les **règles et la décision** restent déterministes et auditables.

## Lancer le projet

Prérequis : Java 21 et Node.js 22 ou plus.

```bash
# Terminal 1 : le back (http://localhost:8080)
cd backend
./mvnw spring-boot:run

# Terminal 2 : le front (http://localhost:4200)
cd frontend
npm install
npm start
```

Ouvre http://localhost:4200 et choisis un dossier.

**Sans clé API** (pour une démo hors ligne ou pour travailler sur le front), lance le back en mode démo : les documents ne sont pas lus par l'IA mais remplacés par la vérité terrain, et l'écran l'affiche clairement.

```bash
KYC_EXTRACTION_MODE=demo ./mvnw spring-boot:run
```

## L'extraction avec Claude

Le back envoie la pièce d'identité (image) ou le justificatif (PDF) à Claude, qui répond directement dans un format JSON imposé (*structured outputs*) : pas de texte libre à analyser, pas de champ inventé.

```bash
# La clé API se met dans une variable d'environnement, jamais dans le code
export ANTHROPIC_API_KEY=sk-ant-...

cd backend
./mvnw spring-boot:run

# Dans un autre terminal
curl -F fichier=@../dataset/dossiers/D018/piece-identite.png http://localhost:8080/api/extraction/piece-identite
curl -F fichier=@../dataset/dossiers/D018/justificatif-domicile.pdf http://localhost:8080/api/extraction/justificatif
```

### Mesurer la précision

```bash
cd backend
./mvnw compile exec:java -Dexec.mainClass=dev.kyccopilot.extraction.EvaluationExtractionCli
```

Lance l'extraction sur les 20 dossiers (environ 40 appels à l'API), compare chaque champ à la vérité terrain et écrit un rapport dans `evaluations/`.

## Contrôles et score de risque

Une fois les documents lus par Claude, **ce sont des règles Java qui décident** (`backend/.../controle`) :

| Contrôle | Gravité |
|---|---|
| Pièce d'identité expirée | Majeure |
| Nom ou prénom différent entre la pièce et le formulaire | Critique |
| Titulaire du justificatif différent du client | Critique |
| Adresse du justificatif différente de l'adresse déclarée | Majeure |
| Justificatif de plus de 3 mois | Majeure |
| Date de naissance incohérente | Critique |
| Revenus peu plausibles pour la profession | Critique |
| Information illisible sur un document | Majeure |

Chaque alerte cite les valeurs comparées (« preuve »). Le score additionne des facteurs explicites (alertes, statut PPE, origine des fonds) et propose **valider**, **demander un complément** ou **escalader**. La nationalité n'entre volontairement pas dans le score. La décision finale reste à l'analyste.

Sur les dossiers générés (20, puis 2 × 200), avec une extraction parfaite, les contrôles retrouvent **exactement** les anomalies attendues : aucune ratée, aucun faux positif (`ControlesSurDatasetTest`).

```bash
curl http://localhost:8080/api/dossiers                    # liste des dossiers de démo
curl -X POST http://localhost:8080/api/dossiers/D018/analyse  # extraction + contrôles + score
```

## Les données

Le dossier [`dataset/`](dataset/) contient 20 dossiers clients fictifs générés par le code (`backend/src/main/java/dev/kyccopilot/dataset`). Certains contiennent volontairement une anomalie, et `verite-terrain.json` donne la bonne réponse pour chacun : c'est ce qui permettra de **mesurer** la qualité de l'assistant, au lieu de juste le croire.

## Feuille de route

- [x] Étape 0 : squelette (back Spring Boot, front Angular)
- [x] Étape 1 : générateur de dossiers fictifs (avec anomalies volontaires) et modèle de données
- [x] Étape 2 : extraction avec Claude, et évaluation de sa précision
- [x] Étape 3 : contrôles de cohérence et scoring
- [x] Étape 4 : écran de revue Angular
- [ ] Étape 4 bis : synthèse rédigée par Claude pour l'analyste
- [ ] Étape 5 : RAG réglementaire LCB-FT
- [ ] Étape 6 : evals, documentation et démo

## Licence

Aucune licence pour l'instant : le code est visible, mais tous droits sont réservés à l'auteur.
