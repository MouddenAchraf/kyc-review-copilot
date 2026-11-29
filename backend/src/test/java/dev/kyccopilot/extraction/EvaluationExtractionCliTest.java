package dev.kyccopilot.extraction;

import static org.assertj.core.api.Assertions.assertThat;

import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayDeque;
import java.util.Deque;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import dev.kyccopilot.dataset.EcrivainDataset;
import dev.kyccopilot.dataset.GenerateurDataset;

class EvaluationExtractionCliTest {

    @TempDir
    Path dataset;

    @Test
    void noteUnExtracteurQuiSeTrompeSurUnChampEtEchoueSurUnDocument() throws Exception {
        System.setProperty("java.awt.headless", "true");
        var lot = new GenerateurDataset().generer(2, 42, LocalDate.of(2026, 12, 1));
        new EcrivainDataset().ecrire(lot, dataset);

        // Faux extracteur : renvoie les bonnes réponses, sauf un nom faux pour D001
        // et un échec sur le justificatif de D002.
        Deque<PieceIdentiteExtraite> pieces = new ArrayDeque<>();
        Deque<JustificatifExtrait> justificatifs = new ArrayDeque<>();
        lot.forEach(g -> {
            pieces.add(PieceIdentiteExtraite.attendue(g.dossier().pieceIdentite()));
            justificatifs.add(JustificatifExtrait.attendu(g.dossier().justificatifDomicile()));
        });
        var extracteur = new ExtracteurDocuments() {
            int appelsJustificatif = 0;

            @Override
            public PieceIdentiteExtraite lirePieceIdentite(byte[] imagePng) {
                var p = pieces.poll();
                return appelsJustificatif == 0
                        ? new PieceIdentiteExtraite(p.type(), p.numero(), "MAUVAIS NOM", p.prenom(), p.dateNaissance(),
                                p.nationalite(), p.dateDelivrance(), p.dateExpiration())
                        : p;
            }

            @Override
            public JustificatifExtrait lireJustificatif(byte[] pdf) {
                appelsJustificatif++;
                var j = justificatifs.poll();
                if (appelsJustificatif == 2) {
                    throw new ExtractionImpossibleException("refus simulé");
                }
                return j;
            }
        };

        var evaluateur = EvaluationExtractionCli.evaluer(extracteur, dataset);

        // 2 dossiers x (8 + 7) champs = 30 ; 1 nom faux + 7 champs du justificatif en échec = 8 faux
        assertThat(evaluateur.tauxGlobal()).isEqualTo(22.0 / 30);
        assertThat(evaluateur.rapportMarkdown("Test")).contains("MAUVAIS NOM").contains("refus simulé");
    }
}
