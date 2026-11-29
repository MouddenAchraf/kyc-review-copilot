package dev.kyccopilot.extraction;

import com.fasterxml.jackson.annotation.JsonPropertyDescription;

import dev.kyccopilot.dossier.PieceIdentite;
import dev.kyccopilot.dossier.TypePiece;

/**
 * Ce que Claude lit sur la pièce d'identité.
 * Le SDK transforme ce record en schéma JSON : Claude est obligé de répondre dans ce format.
 * Les dates restent des textes (AAAA-MM-JJ) : si un champ est illisible, on préfère un texte vide
 * à une date inventée.
 */
public record PieceIdentiteExtraite(
        @JsonPropertyDescription("Type de document") TypePiece type,
        @JsonPropertyDescription("Numéro du document, tel qu'écrit") String numero,
        @JsonPropertyDescription("Nom de famille, tel qu'écrit") String nom,
        @JsonPropertyDescription("Prénom(s), tels qu'écrits") String prenom,
        @JsonPropertyDescription("Date de naissance au format AAAA-MM-JJ, ou chaîne vide si illisible") String dateNaissance,
        @JsonPropertyDescription("Nationalité, telle qu'écrite") String nationalite,
        @JsonPropertyDescription("Date de délivrance au format AAAA-MM-JJ, ou chaîne vide") String dateDelivrance,
        @JsonPropertyDescription("Date d'expiration au format AAAA-MM-JJ, ou chaîne vide") String dateExpiration) {

    /** Ce qu'on attend, d'après la vérité terrain. Sert à noter l'extraction. */
    public static PieceIdentiteExtraite attendue(PieceIdentite p) {
        return new PieceIdentiteExtraite(p.type(), p.numero(), p.nom(), p.prenom(),
                p.dateNaissance().toString(), p.nationalite(),
                p.dateDelivrance().toString(), p.dateExpiration().toString());
    }
}
