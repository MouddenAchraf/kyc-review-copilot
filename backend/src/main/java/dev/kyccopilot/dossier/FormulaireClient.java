package dev.kyccopilot.dossier;

import java.time.LocalDate;

/** Ce que le client déclare lui-même à l'ouverture du compte. */
public record FormulaireClient(
        String nom,
        String prenom,
        LocalDate dateNaissance,
        String nationalite,
        Adresse adresse,
        String profession,
        int revenusAnnuelsEuros,
        String origineDesFonds,
        boolean personnePolitiquementExposee) {
}
