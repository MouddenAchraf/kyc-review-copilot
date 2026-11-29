package dev.kyccopilot.controle;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import dev.kyccopilot.dataset.GenerateurDataset;
import dev.kyccopilot.extraction.JustificatifExtrait;
import dev.kyccopilot.extraction.PieceIdentiteExtraite;

/**
 * Le test le plus important de l'étape : avec une extraction parfaite, les contrôles doivent
 * retrouver EXACTEMENT les anomalies glissées dans chaque dossier. Ni plus (faux positifs),
 * ni moins (anomalies ratées).
 */
class ControlesSurDatasetTest {

    private static final LocalDate DATE_REVUE = LocalDate.of(2026, 12, 1);
    private final ControlesCoherence controles = new ControlesCoherence();

    @ParameterizedTest(name = "graine {0}, {1} dossiers")
    @CsvSource({"42, 20", "7, 200", "2026, 200"})
    void lesControlesRetrouventExactementLesAnomalies(long graine, int nombre) {
        var lot = new GenerateurDataset().generer(nombre, graine, DATE_REVUE);

        assertThat(lot).allSatisfy(g -> {
            var alertes = controles.controler(g.dossier().formulaire(),
                    PieceIdentiteExtraite.attendue(g.dossier().pieceIdentite()),
                    JustificatifExtrait.attendu(g.dossier().justificatifDomicile()),
                    DATE_REVUE);
            var codes = alertes.stream().map(a -> a.code().name()).sorted().toList();
            var attendus = g.verite().anomalies().stream().map(Enum::name).sorted().toList();
            assertThat(codes).as("dossier %s, alertes %s", g.dossier().id(), alertes).isEqualTo(attendus);
        });
    }
}
