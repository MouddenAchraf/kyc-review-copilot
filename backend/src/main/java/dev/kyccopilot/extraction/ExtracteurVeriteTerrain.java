package dev.kyccopilot.extraction;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HashMap;
import java.util.HexFormat;
import java.util.List;
import java.util.Map;

import dev.kyccopilot.dataset.VeriteTerrain;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.json.JsonMapper;

/**
 * Mode démo hors ligne : au lieu d'appeler Claude, renvoie la vérité terrain du jeu de données.
 * Il reconnaît chaque document par son empreinte SHA-256.
 *
 * <p>Utile pour développer le front, ou faire une démo sans connexion ni clé API.
 * Ce n'est PAS de l'IA : l'écran l'indique clairement.
 */
public class ExtracteurVeriteTerrain implements ExtracteurDocuments {

    private final Map<String, PieceIdentiteExtraite> pieces = new HashMap<>();
    private final Map<String, JustificatifExtrait> justificatifs = new HashMap<>();

    public ExtracteurVeriteTerrain(Path dataset) {
        try {
            List<VeriteTerrain> verites = JsonMapper.builder().build().readValue(
                    dataset.resolve("verite-terrain.json").toFile(), new TypeReference<List<VeriteTerrain>>() {
                    });
            for (VeriteTerrain v : verites) {
                Path rep = dataset.resolve("dossiers").resolve(v.dossierId());
                pieces.put(empreinte(Files.readAllBytes(rep.resolve("piece-identite.png"))),
                        PieceIdentiteExtraite.attendue(v.pieceIdentite()));
                justificatifs.put(empreinte(Files.readAllBytes(rep.resolve("justificatif-domicile.pdf"))),
                        JustificatifExtrait.attendu(v.justificatifDomicile()));
            }
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    @Override
    public PieceIdentiteExtraite lirePieceIdentite(byte[] imagePng) {
        var piece = pieces.get(empreinte(imagePng));
        if (piece == null) {
            throw new ExtractionImpossibleException("Mode démo : document inconnu du jeu de données.");
        }
        return piece;
    }

    @Override
    public JustificatifExtrait lireJustificatif(byte[] pdf) {
        var justificatif = justificatifs.get(empreinte(pdf));
        if (justificatif == null) {
            throw new ExtractionImpossibleException("Mode démo : document inconnu du jeu de données.");
        }
        return justificatif;
    }

    private static String empreinte(byte[] contenu) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(contenu));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}
