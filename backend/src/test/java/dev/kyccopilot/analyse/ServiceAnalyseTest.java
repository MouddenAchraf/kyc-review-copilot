package dev.kyccopilot.analyse;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.nio.file.Path;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import dev.kyccopilot.controle.CodeAlerte;
import dev.kyccopilot.controle.Recommandation;
import dev.kyccopilot.dataset.Anomalie;
import dev.kyccopilot.dataset.EcrivainDataset;
import dev.kyccopilot.dataset.GenerateurDataset;
import dev.kyccopilot.dataset.GenerateurDataset.DossierGenere;
import dev.kyccopilot.extraction.ExtracteurDocuments;
import dev.kyccopilot.extraction.JustificatifExtrait;
import dev.kyccopilot.extraction.PieceIdentiteExtraite;

class ServiceAnalyseTest {

    private static final LocalDate REVUE = LocalDate.of(2026, 12, 1);

    @TempDir
    Path dataset;

    private ServiceAnalyse service;
    private final Map<String, DossierGenere> parId = new HashMap<>();

    @BeforeEach
    void preparer() throws Exception {
        System.setProperty("java.awt.headless", "true");
        var lot = new GenerateurDataset().generer(20, 42, REVUE);
        new EcrivainDataset().ecrire(lot, dataset);
        lot.forEach(g -> parId.put(g.dossier().id(), g));

        // Faux extracteur "parfait" : il reconnaît le dossier grâce à la taille exacte du fichier.
        Map<Integer, DossierGenere> parTaillePng = new HashMap<>();
        Map<Integer, DossierGenere> parTaillePdf = new HashMap<>();
        for (var g : lot) {
            Path rep = dataset.resolve("dossiers").resolve(g.dossier().id());
            parTaillePng.put((int) java.nio.file.Files.size(rep.resolve("piece-identite.png")), g);
            parTaillePdf.put((int) java.nio.file.Files.size(rep.resolve("justificatif-domicile.pdf")), g);
        }
        ExtracteurDocuments parfait = new ExtracteurDocuments() {
            @Override
            public PieceIdentiteExtraite lirePieceIdentite(byte[] png) {
                return PieceIdentiteExtraite.attendue(parTaillePng.get(png.length).dossier().pieceIdentite());
            }

            @Override
            public JustificatifExtrait lireJustificatif(byte[] pdf) {
                return JustificatifExtrait.attendu(parTaillePdf.get(pdf.length).dossier().justificatifDomicile());
            }
        };
        service = new ServiceAnalyse(parfait, dataset, REVUE);
    }

    @Test
    void listeLesVingtDossiers() {
        assertThat(service.listerDossiers()).hasSize(20).startsWith("D001", "D002");
    }

    @Test
    void analyseUnDossierAvecPieceExpiree() {
        String id = parId.values().stream()
                .filter(g -> g.verite().anomalies().contains(Anomalie.PIECE_EXPIREE))
                .findFirst().orElseThrow().dossier().id();

        var analyse = service.analyser(id);

        assertThat(analyse.alertes()).extracting(a -> a.code()).containsExactly(CodeAlerte.PIECE_EXPIREE);
        assertThat(analyse.score().recommandation()).isEqualTo(Recommandation.DEMANDER_UN_COMPLEMENT);
    }

    @Test
    void refuseLesIdentifiantsDangereux() {
        assertThatThrownBy(() -> service.analyser("../../etc")).isInstanceOf(DossierInconnuException.class);
        assertThatThrownBy(() -> service.analyser("D999")).isInstanceOf(DossierInconnuException.class);
    }
}
