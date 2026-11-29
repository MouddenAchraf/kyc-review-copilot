package dev.kyccopilot.dossier;

/** Un dossier complet : le formulaire et les deux pièces justificatives. */
public record DossierKyc(
        String id,
        FormulaireClient formulaire,
        PieceIdentite pieceIdentite,
        JustificatifDomicile justificatifDomicile) {
}
