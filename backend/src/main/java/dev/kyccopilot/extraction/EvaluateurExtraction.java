package dev.kyccopilot.extraction;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;

/**
 * Compare ce que l'IA a extrait avec la vérité terrain, champ par champ.
 * C'est ce qui permet de dire "l'extraction est juste à 97 %" au lieu de "ça a l'air de marcher".
 */
public class EvaluateurExtraction {

    /** Un champ mal lu : dans quel dossier, quel champ, ce qu'on attendait, ce qu'on a eu. */
    public record Ecart(String dossierId, String champ, String attendu, String obtenu) {
    }

    private final Map<String, int[]> scoreParChamp = new LinkedHashMap<>(); // champ -> [justes, total]
    private final List<Ecart> ecarts = new ArrayList<>();

    public void comparer(String dossierId, PieceIdentiteExtraite attendu, PieceIdentiteExtraite obtenu) {
        champ(dossierId, "piece.type", attendu.type(), obtenu.type());
        champ(dossierId, "piece.numero", attendu.numero(), obtenu.numero());
        champ(dossierId, "piece.nom", attendu.nom(), obtenu.nom());
        champ(dossierId, "piece.prenom", attendu.prenom(), obtenu.prenom());
        champ(dossierId, "piece.dateNaissance", attendu.dateNaissance(), obtenu.dateNaissance());
        champ(dossierId, "piece.nationalite", attendu.nationalite(), obtenu.nationalite());
        champ(dossierId, "piece.dateDelivrance", attendu.dateDelivrance(), obtenu.dateDelivrance());
        champ(dossierId, "piece.dateExpiration", attendu.dateExpiration(), obtenu.dateExpiration());
    }

    public void comparer(String dossierId, JustificatifExtrait attendu, JustificatifExtrait obtenu) {
        champ(dossierId, "justificatif.emetteur", attendu.emetteur(), obtenu.emetteur());
        champ(dossierId, "justificatif.titulaire", attendu.titulaire(), obtenu.titulaire());
        champ(dossierId, "justificatif.rue", attendu.rue(), obtenu.rue());
        champ(dossierId, "justificatif.codePostal", attendu.codePostal(), obtenu.codePostal());
        champ(dossierId, "justificatif.ville", attendu.ville(), obtenu.ville());
        champ(dossierId, "justificatif.dateEmission", attendu.dateEmission(), obtenu.dateEmission());
        champ(dossierId, "justificatif.montantTtc", attendu.montantTtc(), obtenu.montantTtc());
    }

    /** Le document n'a pas pu être lu du tout (l'appelant compte ensuite ses champs comme faux). */
    public void echec(String dossierId, String document, String raison) {
        ecarts.add(new Ecart(dossierId, document, "(document lu)", "ÉCHEC : " + raison));
    }

    public double tauxGlobal() {
        int justes = 0;
        int total = 0;
        for (int[] s : scoreParChamp.values()) {
            justes += s[0];
            total += s[1];
        }
        return total == 0 ? 0 : (double) justes / total;
    }

    public Map<String, int[]> scoreParChamp() {
        return scoreParChamp;
    }

    public List<Ecart> ecarts() {
        return ecarts;
    }

    /** Rapport Markdown, lisible directement sur GitHub. */
    public String rapportMarkdown(String titre) {
        var sb = new StringBuilder("# ").append(titre).append("\n\n");
        sb.append(String.format(Locale.FRANCE, "**Précision globale : %.1f %%**%n%n", tauxGlobal() * 100));
        sb.append("| Champ | Justes | Total |\n|---|---:|---:|\n");
        scoreParChamp.forEach((champ, s) -> sb.append("| ").append(champ).append(" | ").append(s[0])
                .append(" | ").append(s[1]).append(" |\n"));
        sb.append("\n## Écarts\n\n");
        if (ecarts.isEmpty()) {
            sb.append("Aucun écart.\n");
        } else {
            sb.append("| Dossier | Champ | Attendu | Obtenu |\n|---|---|---|---|\n");
            ecarts.forEach(e -> sb.append("| ").append(e.dossierId()).append(" | ").append(e.champ()).append(" | ")
                    .append(e.attendu()).append(" | ").append(e.obtenu()).append(" |\n"));
        }
        return sb.toString();
    }

    private void champ(String dossierId, String nom, Object attendu, Object obtenu) {
        int[] s = scoreParChamp.computeIfAbsent(nom, k -> new int[2]);
        s[1]++;
        if (normaliser(attendu).equals(normaliser(obtenu))) {
            s[0]++;
        } else {
            ecarts.add(new Ecart(dossierId, nom, String.valueOf(attendu), String.valueOf(obtenu)));
        }
    }

    /**
     * On ne pénalise pas les différences sans importance : majuscules, espaces en trop,
     * espaces insécables dans les montants. Les accents, eux, comptent.
     */
    static String normaliser(Object valeur) {
        String s = Objects.toString(valeur, "");
        s = Normalizer.normalize(s, Normalizer.Form.NFC).replace(' ', ' ').replace(' ', ' ');
        return s.trim().replaceAll("\\s+", " ").toUpperCase(Locale.FRANCE);
    }
}
