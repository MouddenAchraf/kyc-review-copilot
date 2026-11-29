package dev.kyccopilot.controle;

/** Les contrôles réalisés. Les codes reprennent volontairement les anomalies du jeu de données. */
public enum CodeAlerte {
    PIECE_EXPIREE(Gravite.MAJEURE),
    NOM_DIFFERENT_SUR_PIECE(Gravite.CRITIQUE),
    NOM_DIFFERENT_SUR_JUSTIFICATIF(Gravite.CRITIQUE),
    ADRESSE_DIFFERENTE(Gravite.MAJEURE),
    JUSTIFICATIF_TROP_ANCIEN(Gravite.MAJEURE),
    DATE_NAISSANCE_INCOHERENTE(Gravite.CRITIQUE),
    REVENUS_INCOHERENTS(Gravite.CRITIQUE),
    CHAMP_ILLISIBLE(Gravite.MAJEURE);

    public final Gravite gravite;

    CodeAlerte(Gravite gravite) {
        this.gravite = gravite;
    }
}
