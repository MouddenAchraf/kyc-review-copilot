package dev.kyccopilot.dataset;

/**
 * Les anomalies qu'on glisse exprès dans certains dossiers.
 * Plus tard, on vérifiera que l'assistant les retrouve.
 */
public enum Anomalie {
    /** La pièce d'identité est expirée à la date de revue. */
    PIECE_EXPIREE,
    /** Le titulaire du justificatif n'est pas le client. */
    NOM_DIFFERENT_SUR_JUSTIFICATIF,
    /** L'adresse du justificatif ne correspond pas à celle déclarée. */
    ADRESSE_DIFFERENTE,
    /** Le justificatif a plus de 3 mois. */
    JUSTIFICATIF_TROP_ANCIEN,
    /** La date de naissance de la pièce diffère de celle du formulaire. */
    DATE_NAISSANCE_INCOHERENTE,
    /** Revenus déclarés très élevés pour la profession, origine des fonds floue. */
    REVENUS_INCOHERENTS
}
