package dev.kyccopilot.controle;

import java.text.Normalizer;
import java.util.Arrays;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;

/** Outils de comparaison de textes, tolérants aux différences de forme (accents, majuscules, tirets). */
final class Texte {

    private Texte() {
    }

    /** "Léa-Marie  Dupont" -> "LEA MARIE DUPONT" */
    static String normaliser(String valeur) {
        if (valeur == null) {
            return "";
        }
        String sansAccents = Normalizer.normalize(valeur, Normalizer.Form.NFD).replaceAll("\\p{M}", "");
        return sansAccents.toUpperCase(Locale.ROOT)
                .replaceAll("[^A-Z0-9 ]", " ")
                .replaceAll("\\s+", " ")
                .trim();
    }

    static boolean memeTexte(String a, String b) {
        return normaliser(a).equals(normaliser(b));
    }

    /** Vrai si tous les mots de {@code attendus} apparaissent dans {@code texte}, dans n'importe quel ordre. */
    static boolean contientTousLesMots(String texte, String... attendus) {
        Set<String> mots = Set.of(normaliser(texte).split(" "));
        return Arrays.stream(attendus)
                .flatMap(a -> Arrays.stream(normaliser(a).split(" ")))
                .filter(m -> !m.isBlank())
                .collect(Collectors.toSet())
                .stream()
                .allMatch(mots::contains);
    }

    static boolean estVide(String valeur) {
        return valeur == null || valeur.isBlank();
    }
}
