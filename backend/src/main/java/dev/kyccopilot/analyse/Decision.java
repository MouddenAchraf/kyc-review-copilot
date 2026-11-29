package dev.kyccopilot.analyse;

import java.time.Instant;

import dev.kyccopilot.controle.Recommandation;

/** La décision de l'analyste, qui peut suivre ou non la recommandation de l'outil. */
public record Decision(String dossierId, Recommandation decision, String commentaire,
        Recommandation recommandationOutil, Instant horodatage) {
}
