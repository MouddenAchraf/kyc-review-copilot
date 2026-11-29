package dev.kyccopilot.controle;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.Test;

import dev.kyccopilot.dossier.Adresse;
import dev.kyccopilot.dossier.FormulaireClient;

class CalculScoreRisqueTest {

    private final CalculScoreRisque calcul = new CalculScoreRisque();

    private static FormulaireClient formulaire(int revenus, String origine, boolean ppe) {
        return new FormulaireClient("MARTIN", "Léa", LocalDate.of(1990, 4, 12), "Française",
                new Adresse("1 Rue A", "75011", "Paris", "France"), "Infirmier", revenus, origine, ppe);
    }

    private static Alerte alerte(CodeAlerte code) {
        return Alerte.de(code, "test " + code, "preuve");
    }

    @Test
    void dossierSainRisqueFaibleAValider() {
        var score = calcul.calculer(formulaire(35_000, "Salaires", false), List.of());
        assertThat(score.niveau()).isEqualTo(NiveauRisque.FAIBLE);
        assertThat(score.recommandation()).isEqualTo(Recommandation.VALIDER);
        assertThat(score.points()).isZero();
    }

    @Test
    void pieceExpireeOnDemandeUnComplement() {
        var score = calcul.calculer(formulaire(35_000, "Salaires", false), List.of(alerte(CodeAlerte.PIECE_EXPIREE)));
        assertThat(score.niveau()).isEqualTo(NiveauRisque.FAIBLE);
        assertThat(score.recommandation()).isEqualTo(Recommandation.DEMANDER_UN_COMPLEMENT);
    }

    @Test
    void ppeToujoursEscaladeeMemeSansAlerte() {
        var score = calcul.calculer(formulaire(35_000, "Salaires", true), List.of());
        assertThat(score.niveau()).isEqualTo(NiveauRisque.MOYEN);
        assertThat(score.recommandation()).isEqualTo(Recommandation.ESCALADER);
        assertThat(score.facteurs()).extracting(ScoreRisque.Facteur::libelle)
                .anyMatch(l -> l.contains("politiquement exposée"));
    }

    @Test
    void revenusIncoherentsEtFondsNonPrecisesRisqueEleve() {
        var score = calcul.calculer(formulaire(400_000, "Autre (non précisé)", false),
                List.of(alerte(CodeAlerte.REVENUS_INCOHERENTS)));
        assertThat(score.points()).isEqualTo(40 + 10 + 15);
        assertThat(score.niveau()).isEqualTo(NiveauRisque.ELEVE);
        assertThat(score.recommandation()).isEqualTo(Recommandation.ESCALADER);
    }
}
