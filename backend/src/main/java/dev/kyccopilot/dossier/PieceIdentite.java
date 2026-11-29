package dev.kyccopilot.dossier;

import java.time.LocalDate;

/** Ce qui est écrit sur la pièce d'identité. */
public record PieceIdentite(
        TypePiece type,
        String numero,
        String nom,
        String prenom,
        LocalDate dateNaissance,
        String nationalite,
        LocalDate dateDelivrance,
        LocalDate dateExpiration) {
}
