# KYC Review Copilot

[![CI](https://github.com/MouddenAchraf/kyc-review-copilot/actions/workflows/ci.yml/badge.svg)](https://github.com/MouddenAchraf/kyc-review-copilot/actions/workflows/ci.yml)
[![CodeQL](https://github.com/MouddenAchraf/kyc-review-copilot/actions/workflows/codeql.yml/badge.svg)](https://github.com/MouddenAchraf/kyc-review-copilot/actions/workflows/codeql.yml)

Assistant IA d'aide à la revue de dossiers KYC (Know Your Customer), construit avec **Java Spring Boot**, **Angular** et l'**API Claude**.

> ⚠️ Projet de démonstration. **Toutes les données sont fictives** : aucune vraie personne, aucune donnée d'un établissement réel.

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

La page d'accueil affiche « Back connecté : ok » quand les deux parties communiquent.

## Les données

Le dossier [`dataset/`](dataset/) contient 20 dossiers clients fictifs générés par le code (`backend/src/main/java/dev/kyccopilot/dataset`). Certains contiennent volontairement une anomalie, et `verite-terrain.json` donne la bonne réponse pour chacun : c'est ce qui permettra de **mesurer** la qualité de l'assistant, au lieu de juste le croire.

## Feuille de route

- [x] Étape 0 : squelette (back Spring Boot, front Angular)
- [x] Étape 1 : générateur de dossiers fictifs (avec anomalies volontaires) et modèle de données
- [ ] Étape 2 : extraction avec Claude
- [ ] Étape 3 : contrôles de cohérence et scoring
- [ ] Étape 4 : synthèse et écran de revue
- [ ] Étape 5 : RAG réglementaire LCB-FT
- [ ] Étape 6 : evals, documentation et démo

## Licence

Aucune licence pour l'instant : le code est visible, mais tous droits sont réservés à l'auteur.
