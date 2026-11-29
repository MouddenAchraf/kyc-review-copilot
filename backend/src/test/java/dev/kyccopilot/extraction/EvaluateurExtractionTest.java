package dev.kyccopilot.extraction;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

import dev.kyccopilot.dossier.TypePiece;

class EvaluateurExtractionTest {

    private final PieceIdentiteExtraite attendue = new PieceIdentiteExtraite(TypePiece.PASSEPORT, "AB12CD34E",
            "MARTIN", "Léa", "1990-04-12", "Française", "2020-01-01", "2030-01-01");

    @Test
    void extractionParfaite() {
        var evaluateur = new EvaluateurExtraction();
        evaluateur.comparer("D001", attendue, attendue);
        assertThat(evaluateur.tauxGlobal()).isEqualTo(1.0);
        assertThat(evaluateur.ecarts()).isEmpty();
    }

    @Test
    void lesMajusculesEtLesEspacesEnTropNeComptentPas() {
        var obtenue = new PieceIdentiteExtraite(TypePiece.PASSEPORT, "AB12CD34E", "Martin ", "  LÉA", "1990-04-12",
                "française", "2020-01-01", "2030-01-01");
        var evaluateur = new EvaluateurExtraction();
        evaluateur.comparer("D001", attendue, obtenue);
        assertThat(evaluateur.tauxGlobal()).isEqualTo(1.0);
    }

    @Test
    void unChampFauxEstCompteEtListe() {
        var obtenue = new PieceIdentiteExtraite(TypePiece.PASSEPORT, "AB12CD34E", "MARTIN", "Léa", "1990-04-21",
                "Française", "2020-01-01", "2030-01-01");
        var evaluateur = new EvaluateurExtraction();
        evaluateur.comparer("D001", attendue, obtenue);

        assertThat(evaluateur.tauxGlobal()).isEqualTo(7.0 / 8);
        assertThat(evaluateur.ecarts()).singleElement()
                .satisfies(e -> assertThat(e.champ()).isEqualTo("piece.dateNaissance"));
        assertThat(evaluateur.rapportMarkdown("Test")).contains("87,5 %").contains("1990-04-21");
    }

    @Test
    void lesEspacesInsecablesDesMontantsSontIgnores() {
        var attendu = new JustificatifExtrait("EDF", "Léa MARTIN", "1 rue A", "75011", "Paris", "2026-11-01", "94,28 €");
        var obtenu = new JustificatifExtrait("EDF", "Léa MARTIN", "1 rue A", "75011", "Paris", "2026-11-01", "94,28 €");
        var evaluateur = new EvaluateurExtraction();
        evaluateur.comparer("D001", attendu, obtenu);
        assertThat(evaluateur.tauxGlobal()).isEqualTo(1.0);
    }
}
