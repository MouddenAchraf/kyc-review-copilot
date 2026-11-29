package dev.kyccopilot.analyse;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import java.util.regex.Pattern;
import java.util.stream.Stream;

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

    public ServiceAnalyse(ExtracteurDocuments extracteur,
            @Value("${kyc.dataset.chemin}") Path dataset,
            @Value("${kyc.date-revue}") LocalDate dateRevue) {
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

    public AnalyseDossier analyser(String dossierId) {
        if (!ID_VALIDE.matcher(dossierId).matches() || !Files.isDirectory(dossiers.resolve(dossierId))) {
            throw new DossierInconnuException(dossierId);
        }
        Path rep = dossiers.resolve(dossierId);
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
}
