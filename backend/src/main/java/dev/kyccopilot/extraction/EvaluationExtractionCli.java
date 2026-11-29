package dev.kyccopilot.extraction;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

import com.anthropic.models.beta.messages.BetaOutputConfig;

import dev.kyccopilot.dataset.VeriteTerrain;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.json.JsonMapper;

/**
 * Lance l'extraction sur tout le jeu de données et la note par rapport à la vérité terrain.
 *
 * <pre>
 * export ANTHROPIC_API_KEY=...
 * cd backend
 * ./mvnw compile exec:java -Dexec.mainClass=dev.kyccopilot.extraction.EvaluationExtractionCli
 * </pre>
 *
 * Écrit le rapport dans {@code evaluations/extraction-<date>.md}.
 * Attention : chaque lancement appelle l'API Claude 2 fois par dossier (environ 40 appels).
 */
public final class EvaluationExtractionCli {

    private EvaluationExtractionCli() {
    }

    public static void main(String[] args) throws Exception {
        Path dataset = Path.of(args.length > 0 ? args[0] : "../dataset");
        String modele = args.length > 1 ? args[1] : "claude-opus-5-5";
        String effort = args.length > 2 ? args[2] : "low";

        var extracteur = new ExtracteurClaude(ConfigurationClaude.clientParesseux(), modele,
                BetaOutputConfig.Effort.of(effort));
        var evaluateur = evaluer(extracteur, dataset);

        String titre = "Évaluation de l'extraction (" + modele + ", effort " + effort + ")";
        Path rapport = Path.of("../evaluations").resolve("extraction-"
                + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd-HHmm")) + ".md");
        Files.createDirectories(rapport.getParent());
        Files.writeString(rapport, evaluateur.rapportMarkdown(titre));

        System.out.printf("Précision globale : %.1f %% (%d écarts). Rapport : %s%n",
                evaluateur.tauxGlobal() * 100, evaluateur.ecarts().size(), rapport.toAbsolutePath().normalize());
    }

    /** Séparé du main pour pouvoir le tester avec un faux extracteur. */
    static EvaluateurExtraction evaluer(ExtracteurDocuments extracteur, Path dataset) throws Exception {
        List<VeriteTerrain> verites = JsonMapper.builder().build()
                .readValue(dataset.resolve("verite-terrain.json").toFile(), new TypeReference<List<VeriteTerrain>>() {
                });

        var evaluateur = new EvaluateurExtraction();
        for (VeriteTerrain v : verites) {
            Path rep = dataset.resolve("dossiers").resolve(v.dossierId());
            System.out.println("Dossier " + v.dossierId() + "...");
            try {
                var piece = extracteur.lirePieceIdentite(Files.readAllBytes(rep.resolve("piece-identite.png")));
                evaluateur.comparer(v.dossierId(), PieceIdentiteExtraite.attendue(v.pieceIdentite()), piece);
            } catch (ExtractionImpossibleException e) {
                evaluateur.echec(v.dossierId(), "pièce d'identité", e.getMessage());
                evaluateur.comparer(v.dossierId(), PieceIdentiteExtraite.attendue(v.pieceIdentite()),
                        new PieceIdentiteExtraite(null, "", "", "", "", "", "", ""));
            }
            try {
                var justificatif = extracteur.lireJustificatif(Files.readAllBytes(rep.resolve("justificatif-domicile.pdf")));
                evaluateur.comparer(v.dossierId(), JustificatifExtrait.attendu(v.justificatifDomicile()), justificatif);
            } catch (ExtractionImpossibleException e) {
                evaluateur.echec(v.dossierId(), "justificatif", e.getMessage());
                evaluateur.comparer(v.dossierId(), JustificatifExtrait.attendu(v.justificatifDomicile()),
                        new JustificatifExtrait("", "", "", "", "", "", ""));
            }
        }
        return evaluateur;
    }
}
