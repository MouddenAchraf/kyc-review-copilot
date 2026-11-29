package dev.kyccopilot.controle;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;

import org.junit.jupiter.api.Test;

import dev.kyccopilot.dossier.Adresse;
import dev.kyccopilot.dossier.FormulaireClient;
import dev.kyccopilot.dossier.TypePiece;
import dev.kyccopilot.extraction.JustificatifExtrait;
import dev.kyccopilot.extraction.PieceIdentiteExtraite;

class ControlesCoherenceTest {

    private static final LocalDate REVUE = LocalDate.of(2026, 12, 1);
    private final ControlesCoherence controles = new ControlesCoherence();

    private final FormulaireClient formulaire = new FormulaireClient("MARTIN", "Léa", LocalDate.of(1990, 4, 12),
            "Française", new Adresse("12 Rue de la Paix", "75011", "Paris", "France"), "Infirmier", 35_000,
            "Salaires", false);
    private final PieceIdentiteExtraite piece = new PieceIdentiteExtraite(TypePiece.CARTE_IDENTITE, "X1", "MARTIN",
            "Léa", "1990-04-12", "Française", "2020-01-01", "2030-01-01");
    private final JustificatifExtrait justificatif = new JustificatifExtrait("EDF", "Léa MARTIN", "12 Rue de la Paix",
            "75011", "Paris", "2026-11-01", "50,00 €");

    @Test
    void dossierCoherentSansAlerte() {
        assertThat(controles.controler(formulaire, piece, justificatif, REVUE)).isEmpty();
    }

    @Test
    void toleranceAuxAccentsMajusculesEtOrdreDesMots() {
        var j = new JustificatifExtrait("EDF", "MARTIN lea", "12 rue de la paix", "75011", "PARIS", "2026-11-01", "");
        var p = new PieceIdentiteExtraite(TypePiece.CARTE_IDENTITE, "X1", "Martin", "LEA", "1990-04-12", "", "",
                "2030-01-01");
        assertThat(controles.controler(formulaire, p, j, REVUE)).isEmpty();
    }

    @Test
    void champsIllisiblesSignalesSansFausseAlerte() {
        var p = new PieceIdentiteExtraite(TypePiece.CARTE_IDENTITE, "X1", "MARTIN", "Léa", "", "Française", "",
                "illisible");
        var alertes = controles.controler(formulaire, p, justificatif, REVUE);
        assertThat(alertes).singleElement().satisfies(a -> {
            assertThat(a.code()).isEqualTo(CodeAlerte.CHAMP_ILLISIBLE);
            assertThat(a.preuve()).contains("date de naissance (pièce)", "date d'expiration (pièce)");
        });
    }

    @Test
    void laPreuveCiteLesValeursComparees() {
        var j = new JustificatifExtrait("EDF", "Paul DURAND", "12 Rue de la Paix", "75011", "Paris", "2026-11-01", "");
        var alertes = controles.controler(formulaire, piece, j, REVUE);
        assertThat(alertes).singleElement().satisfies(a -> {
            assertThat(a.code()).isEqualTo(CodeAlerte.NOM_DIFFERENT_SUR_JUSTIFICATIF);
            assertThat(a.preuve()).contains("Paul DURAND", "Léa MARTIN");
        });
    }
}
