package dev.kyccopilot.controle;

import java.util.List;

/**
 * Le score et, surtout, ses raisons : chaque point est justifié par un facteur lisible.
 */
public record ScoreRisque(int points, NiveauRisque niveau, Recommandation recommandation, List<Facteur> facteurs) {

    public record Facteur(String libelle, int points) {
    }
}
