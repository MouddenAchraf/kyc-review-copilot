package dev.kyccopilot.controle;

/**
 * Une incohérence trouvée par un contrôle.
 * {@code preuve} cite les valeurs comparées : l'analyste doit pouvoir vérifier en un coup d'œil.
 */
public record Alerte(CodeAlerte code, Gravite gravite, String message, String preuve) {

    static Alerte de(CodeAlerte code, String message, String preuve) {
        return new Alerte(code, code.gravite, message, preuve);
    }
}
