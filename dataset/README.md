# Jeu de dossiers KYC fictifs

**Tout est fictif** : les personnes, les adresses, les sociétés émettrices et les documents. Les pièces d'identité portent la mention SPECIMEN et n'imitent aucun document officiel.

## Contenu

| Fichier | Rôle |
|---|---|
| `dossiers/Dxxx/formulaire.json` | Ce que le client déclare à l'ouverture du compte |
| `dossiers/Dxxx/piece-identite.png` | La pièce d'identité que l'IA devra lire |
| `dossiers/Dxxx/justificatif-domicile.pdf` | La facture qui prouve l'adresse |
| `verite-terrain.json` | Les bonnes réponses : anomalies glissées exprès et valeurs exactes des documents. **Jamais montré à l'IA**, il sert à la noter. |

20 dossiers, dont 6 avec une anomalie (une de chaque type) :
pièce expirée, nom différent sur le justificatif, adresse différente, justificatif de plus de 3 mois, date de naissance incohérente, revenus incohérents avec la profession.

Date de revue de référence : **1er décembre 2026**.

## Régénérer

```bash
cd backend
./mvnw compile exec:java                               # 20 dossiers, graine 42
./mvnw compile exec:java -Dexec.args="../dataset 50 7" # 50 dossiers, graine 7
```

Même graine = mêmes dossiers, à l'octet près pour les données.
