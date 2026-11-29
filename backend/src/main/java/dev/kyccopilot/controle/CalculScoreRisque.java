package dev.kyccopilot.controle;

import java.util.ArrayList;
import java.util.List;

import dev.kyccopilot.dossier.FormulaireClient;

/**
 * Score de risque par règles explicites.
 *
 * <p>Choix assumé : la nationalité n'entre pas dans le score. On ne note que des faits liés au
 * dossier (incohérences, statut PPE, origine des fonds), jamais l'origine de la personne.
 */
public class CalculScoreRisque {

    static final int SEUIL_MOYEN = 25;
    static final int SEUIL_ELEVE = 60;
    static final int REVENUS_ELEVES = 150_000;

    public ScoreRisque calculer(FormulaireClient formulaire, List<Alerte> alertes) {
        List<ScoreRisque.Facteur> facteurs = new ArrayList<>();

        for (Alerte a : alertes) {
            int points = switch (a.gravite()) {
                case CRITIQUE -> 40;
                case MAJEURE -> 20;
                case INFO -> 5;
            };
            facteurs.add(new ScoreRisque.Facteur("Alerte : " + a.message(), points));
        }
        if (formulaire.personnePolitiquementExposee()) {
            facteurs.add(new ScoreRisque.Facteur("Personne politiquement exposée (vigilance renforcée)", 40));
        }
        if (formulaire.revenusAnnuelsEuros() >= REVENUS_ELEVES) {
            facteurs.add(new ScoreRisque.Facteur("Revenus annuels élevés (≥ " + REVENUS_ELEVES + " €)", 10));
        }
        if (formulaire.origineDesFonds() == null || Texte.normaliser(formulaire.origineDesFonds()).contains("NON PRECISE")) {
            facteurs.add(new ScoreRisque.Facteur("Origine des fonds non précisée", 15));
        }

        int total = facteurs.stream().mapToInt(ScoreRisque.Facteur::points).sum();
        NiveauRisque niveau = total >= SEUIL_ELEVE ? NiveauRisque.ELEVE
                : total >= SEUIL_MOYEN ? NiveauRisque.MOYEN
                : NiveauRisque.FAIBLE;
        return new ScoreRisque(total, niveau, recommander(formulaire, alertes), facteurs);
    }

    /**
     * Une pièce à refaire -> on demande un complément au client.
     * Un doute sur l'identité, les fonds ou une PPE -> un analyste senior doit trancher.
     */
    private Recommandation recommander(FormulaireClient formulaire, List<Alerte> alertes) {
        boolean critique = alertes.stream().anyMatch(a -> a.gravite() == Gravite.CRITIQUE);
        if (critique || formulaire.personnePolitiquementExposee()) {
            return Recommandation.ESCALADER;
        }
        if (alertes.stream().anyMatch(a -> a.gravite() == Gravite.MAJEURE)) {
            return Recommandation.DEMANDER_UN_COMPLEMENT;
        }
        return Recommandation.VALIDER;
    }
}
