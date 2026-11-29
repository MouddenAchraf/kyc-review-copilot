package dev.kyccopilot.analyse;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import java.util.regex.Pattern;
import java.util.stream.Stream;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import dev.kyccopilot.controle.CalculScoreRisque;
import dev.kyccopilot.controle.ControlesCoherence;
import dev.kyccopilot.dossier.FormulaireClient;
import dev.kyccopilot.extraction.ExtracteurDocuments;
import tools.jackson.databind.json.JsonMapper;

/**
 * Le pipeline complet sur un dossier de démonstration :
 * lecture des documents par l'IA, puis contrôles et score par des règles Java.
 */
@Service
public class ServiceAnalyse {

    /** Identifiants acceptés : protège contre les chemins du type "../../etc". */
    private static final Pattern ID_VALIDE = Pattern.compile("D\\d{3}");

    private final ExtracteurDocuments extracteur;
    private final ControlesCoherence controles = new ControlesCoherence();
    private final CalculScoreRisque calculScore = new CalculScoreRisque();
    private final JsonMapper json = JsonMapper.builder().build();
    private final Path dossiers;
    private final LocalDate dateRevue;

    // Le chemin arrive en String : Spring convertirait un Path comme une "ressource",
    // et refuse alors les chemins relatifs comme ../dataset.
    @Autowired
    public ServiceAnalyse(ExtracteurDocuments extracteur,
            @Value("${kyc.dataset.chemin}") String dataset,
            @Value("${kyc.date-revue}") LocalDate dateRevue) {
        this(extracteur, Path.of(dataset), dateRevue);
    }

    public ServiceAnalyse(ExtracteurDocuments extracteur, Path dataset, LocalDate dateRevue) {
        this.extracteur = extracteur;
        this.dossiers = dataset.resolve("dossiers");
        this.dateRevue = dateRevue;
    }

    public List<String> listerDossiers() {
        try (Stream<Path> reps = Files.list(dossiers)) {
            return reps.map(p -> p.getFileName().toString())
                    .filter(id -> ID_VALIDE.matcher(id).matches())
                    .sorted()
                    .toList();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    /** Les seuls fichiers qu'on accepte de renvoyer : jamais un nom venant de la requête. */
    public enum Document {
        PIECE_IDENTITE("piece-identite.png"),
        JUSTIFICATIF_DOMICILE("justificatif-domicile.pdf");

        private final String fichier;

        Document(String fichier) {
            this.fichier = fichier;
        }
    }

    /** Renvoie le contenu d'un document du dossier (pour l'afficher à côté des données extraites). */
    public byte[] document(String dossierId, Document document) {
        try {
            return Files.readAllBytes(repertoire(dossierId).resolve(document.fichier));
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    public AnalyseDossier analyser(String dossierId) {
        Path rep = repertoire(dossierId);
        try {
            var formulaire = json.readValue(rep.resolve("formulaire.json").toFile(), FormulaireClient.class);
            var piece = extracteur.lirePieceIdentite(Files.readAllBytes(rep.resolve("piece-identite.png")));
            var justificatif = extracteur.lireJustificatif(Files.readAllBytes(rep.resolve("justificatif-domicile.pdf")));

            var alertes = controles.controler(formulaire, piece, justificatif, dateRevue);
            var score = calculScore.calculer(formulaire, alertes);
            return new AnalyseDossier(dossierId, dateRevue, formulaire, piece, justificatif, alertes, score);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    /**
     * Deux protections contre la traversée de chemin ("../../etc") :
     * le format de l'identifiant, puis la vérification que le chemin final reste
     * bien dans le répertoire des dossiers.
     */
    private Path repertoire(String dossierId) {
        if (dossierId == null || !ID_VALIDE.matcher(dossierId).matches()) {
            throw new DossierInconnuException(dossierId);
        }
        Path base = dossiers.toAbsolutePath().normalize();
        Path rep = base.resolve(dossierId).normalize();
        if (!rep.startsWith(base) || !Files.isDirectory(rep)) {
            throw new DossierInconnuException(dossierId);
        }
        return rep;
    }
}
