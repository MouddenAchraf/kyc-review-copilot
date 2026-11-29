package dev.kyccopilot.dataset;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import javax.imageio.ImageIO;

import dev.kyccopilot.dataset.GenerateurDataset.DossierGenere;
import tools.jackson.databind.SerializationFeature;
import tools.jackson.databind.json.JsonMapper;

/**
 * Écrit le lot sur le disque :
 * <pre>
 * dataset/
 *   dossiers/D001/formulaire.json          ce que le client a déclaré
 *   dossiers/D001/piece-identite.png       l'image que l'IA devra lire
 *   dossiers/D001/justificatif-domicile.pdf
 *   verite-terrain.json                    les bonnes réponses (jamais montrées à l'IA)
 * </pre>
 */
public class EcrivainDataset {

    private final JsonMapper json = JsonMapper.builder().enable(SerializationFeature.INDENT_OUTPUT).build();
    private final RenduPieceIdentite renduPiece = new RenduPieceIdentite();
    private final RenduJustificatifDomicile renduJustificatif = new RenduJustificatifDomicile();

    public void ecrire(List<DossierGenere> lot, Path racine) throws IOException {
        Path dossiers = racine.resolve("dossiers");
        for (DossierGenere g : lot) {
            Path rep = Files.createDirectories(dossiers.resolve(g.dossier().id()));
            json.writeValue(rep.resolve("formulaire.json").toFile(), g.dossier().formulaire());
            ImageIO.write(renduPiece.dessiner(g.dossier().pieceIdentite()), "png", rep.resolve("piece-identite.png").toFile());
            try (OutputStream out = Files.newOutputStream(rep.resolve("justificatif-domicile.pdf"))) {
                renduJustificatif.ecrire(g.dossier().justificatifDomicile(), out);
            }
        }
        json.writeValue(racine.resolve("verite-terrain.json").toFile(), lot.stream().map(DossierGenere::verite).toList());
    }
}
