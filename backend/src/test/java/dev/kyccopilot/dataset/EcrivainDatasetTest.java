package dev.kyccopilot.dataset;

import static org.assertj.core.api.Assertions.assertThat;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;

import javax.imageio.ImageIO;

import org.apache.pdfbox.Loader;
import org.apache.pdfbox.text.PDFTextStripper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class EcrivainDatasetTest {

    @TempDir
    Path sortie;

    @Test
    void ecritLesTroisFichiersParDossierEtLaVeriteTerrain() throws Exception {
        System.setProperty("java.awt.headless", "true");
        var lot = new GenerateurDataset().generer(3, 42, LocalDate.of(2026, 12, 1));

        new EcrivainDataset().ecrire(lot, sortie);

        Path d001 = sortie.resolve("dossiers/D001");
        assertThat(d001.resolve("formulaire.json")).exists();
        assertThat(ImageIO.read(d001.resolve("piece-identite.png").toFile()).getWidth()).isEqualTo(1012);
        try (var pdf = Loader.loadPDF(d001.resolve("justificatif-domicile.pdf").toFile())) {
            String texte = new PDFTextStripper().getText(pdf);
            assertThat(texte).contains(lot.getFirst().dossier().justificatifDomicile().titulaire());
        }
        assertThat(Files.readString(sortie.resolve("verite-terrain.json"))).contains("\"dossierId\" : \"D003\"");
    }
}
