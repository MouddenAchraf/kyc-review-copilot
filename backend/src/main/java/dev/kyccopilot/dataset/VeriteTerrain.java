package dev.kyccopilot.dataset;

import java.util.List;

import dev.kyccopilot.dossier.JustificatifDomicile;
import dev.kyccopilot.dossier.PieceIdentite;

/**
 * La "bonne réponse" pour un dossier.
 * <ul>
 *   <li>{@code anomalies} : ce que les contrôles doivent détecter ;</li>
 *   <li>{@code pieceIdentite} et {@code justificatifDomicile} : ce que l'IA doit
 *       extraire des documents, champ par champ.</li>
 * </ul>
 * Ce fichier n'est jamais montré à l'IA : il sert uniquement à la noter.
 */
public record VeriteTerrain(
        String dossierId,
        List<Anomalie> anomalies,
        PieceIdentite pieceIdentite,
        JustificatifDomicile justificatifDomicile) {

    public boolean estSain() {
        return anomalies.isEmpty();
    }
}
