package dev.kyccopilot.dossier;

import java.time.LocalDate;

/** Une facture (électricité, internet...) qui prouve l'adresse du client. */
public record JustificatifDomicile(
        String emetteur,
        String titulaire,
        Adresse adresse,
        LocalDate dateEmission,
        String montantTtc) {
}
