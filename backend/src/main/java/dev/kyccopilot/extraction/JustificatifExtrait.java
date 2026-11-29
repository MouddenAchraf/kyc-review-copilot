package dev.kyccopilot.extraction;

import com.fasterxml.jackson.annotation.JsonPropertyDescription;

import dev.kyccopilot.dossier.JustificatifDomicile;

/** Ce que Claude lit sur le justificatif de domicile. */
public record JustificatifExtrait(
        @JsonPropertyDescription("Société qui a émis la facture") String emetteur,
        @JsonPropertyDescription("Nom complet du titulaire du contrat, tel qu'écrit") String titulaire,
        @JsonPropertyDescription("Numéro et nom de la rue") String rue,
        @JsonPropertyDescription("Code postal") String codePostal,
        @JsonPropertyDescription("Ville") String ville,
        @JsonPropertyDescription("Date d'émission au format AAAA-MM-JJ, ou chaîne vide") String dateEmission,
        @JsonPropertyDescription("Montant total TTC, tel qu'écrit") String montantTtc) {

    public static JustificatifExtrait attendu(JustificatifDomicile j) {
        return new JustificatifExtrait(j.emetteur(), j.titulaire(), j.adresse().rue(),
                j.adresse().codePostal(), j.adresse().ville(), j.dateEmission().toString(), j.montantTtc());
    }
}
