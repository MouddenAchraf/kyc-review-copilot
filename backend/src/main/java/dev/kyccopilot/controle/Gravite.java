package dev.kyccopilot.controle;

public enum Gravite {
    /** À signaler, sans bloquer le dossier. */
    INFO,
    /** Le dossier ne peut pas être validé en l'état : il manque ou il faut refaire une pièce. */
    MAJEURE,
    /** Doute sur l'identité ou sur l'origine des fonds : un analyste senior doit regarder. */
    CRITIQUE
}
